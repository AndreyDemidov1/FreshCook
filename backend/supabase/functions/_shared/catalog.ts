/** FreshCook catalog logic. Pure request handling with injected I/O for deterministic tests. */
export type Operation =
  | 'products-lookup' | 'recipes-search' | 'recipe-details'
  | 'recipes-by-ingredient' | 'recipe-categories';

export type CatalogDeps = {
  fetcher: (url: string, init: RequestInit) => Promise<Response>;
  readCache: (source: string, key: string) => Promise<unknown | null>;
  writeCache: (source: string, key: string, value: unknown, ttlSeconds: number) => Promise<void>;
  allowRequest: (userId: string) => boolean | Promise<boolean>;
  now: () => number;
  userAgent: string;
  mealDbKey: string;
};

export class ApiException extends Error {
  status: number;
  code: string;
  constructor(status: number, code: string, message: string) {
    super(message);
    this.status = status;
    this.code = code;
  }
}

export const responseHeaders = {
  'Content-Type': 'application/json; charset=utf-8',
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Methods': 'GET, OPTIONS',
  'Access-Control-Allow-Headers': 'authorization, apikey, content-type, x-client-info',
  'Cache-Control': 'no-store',
};

export function jsonResponse(payload: unknown, status = 200): Response {
  return new Response(JSON.stringify(payload), { status, headers: responseHeaders });
}

export function errorResponse(error: unknown, requestId: string): Response {
  let status = 500;
  let code = 'INTERNAL_ERROR';
  let message = 'An unexpected server error occurred';
  if (error instanceof ApiException) {
    status = error.status;
    code = error.code;
    message = error.message;
  }
  return jsonResponse({ error: { code, message, requestId } }, status);
}

function field(url: URL, name: string, regex: RegExp, maxLength = 100): string {
  const raw = url.searchParams.get(name);
  const value = raw?.trim() ?? '';
  if (!value || value.length > maxLength || !regex.test(value)) {
    throw new ApiException(400, 'VALIDATION_ERROR', `Invalid or missing parameter: ${name}`);
  }
  return value;
}

export function validateInput(operation: Operation, url: URL): string {
  switch (operation) {
    case 'products-lookup': return field(url, 'gtin', /^[0-9]{8,14}$/, 14);
    case 'recipe-details': return field(url, 'id', /^[0-9]{1,20}$/, 20);
    case 'recipes-search': return field(url, 'query', /^[\s\S]{1,100}$/, 100);
    case 'recipes-by-ingredient': return field(url, 'ingredient', /^[\p{L}\p{N}\s_-]{1,80}$/u, 80);
    case 'recipe-categories': return '';
  }
}

function firstNonEmpty(...items: unknown[]): string | null {
  for (const item of items) {
    if (typeof item === 'string' && item.trim()) return item.trim();
  }
  return null;
}

/** No fabricated quantity conversion from human-written TheMealDB measures. */
export function normalizeRecipe(raw: Record<string, unknown>) {
  const ingredients = [];
  for (let i = 1; i <= 20; i++) {
    const ingredient = firstNonEmpty(raw[`strIngredient${i}`]);
    if (!ingredient) continue;
    ingredients.push({
      name: ingredient,
      measureText: firstNonEmpty(raw[`strMeasure${i}`]) ?? '',
      quantity: null,
      unit: null,
    });
  }
  return {
    id: String(raw.idMeal ?? ''),
    name: firstNonEmpty(raw.strMeal) ?? '',
    category: firstNonEmpty(raw.strCategory),
    area: firstNonEmpty(raw.strArea),
    instructions: firstNonEmpty(raw.strInstructions),
    imageUrl: firstNonEmpty(raw.strMealThumb),
    ingredients,
    source: 'themealdb',
  };
}

export function normalizeMealSummary(raw: Record<string, unknown>) {
  return {
    id: String(raw.idMeal ?? ''),
    name: firstNonEmpty(raw.strMeal) ?? '',
    category: firstNonEmpty(raw.strCategory),
    area: firstNonEmpty(raw.strArea),
    imageUrl: firstNonEmpty(raw.strMealThumb),
    source: 'themealdb',
  };
}

export function normalizeProduct(data: Record<string, unknown>, barcode: string) {
  const raw = data.product;
  if (!raw || typeof raw !== 'object' || Array.isArray(raw)) {
    throw new ApiException(404, 'NOT_FOUND', 'Product was not found');
  }
  const product = raw as Record<string, unknown>;
  return {
    barcode,
    name: firstNonEmpty(product.product_name_ru, product.product_name, product.product_name_en),
    brand: firstNonEmpty(product.brands),
    categories: Array.isArray(product.categories_tags)
      ? product.categories_tags.filter((x) => typeof x === 'string')
      : [],
    imageUrl: firstNonEmpty(product.image_front_url, product.image_url),
    source: 'openfoodfacts',
  };
}

export function normalizeRemote(operation: Operation, data: Record<string, unknown>, input: string): unknown {
  if (operation === 'products-lookup') return normalizeProduct(data, input);
  if (operation === 'recipe-categories') {
    if (!Array.isArray(data.categories)) {
      throw new ApiException(502, 'UPSTREAM_FAILURE', 'Provider returned invalid categories');
    }
    const categories = data.categories;
    return {
      items: categories.filter((x) => x && typeof x === 'object').map((category) => {
        const c = category as Record<string, unknown>;
        return {
          name: firstNonEmpty(c.strCategory) ?? '',
          imageUrl: firstNonEmpty(c.strCategoryThumb),
          description: firstNonEmpty(c.strCategoryDescription),
          source: 'themealdb',
        };
      }),
    };
  }
  if (data.meals !== null && !Array.isArray(data.meals)) {
    throw new ApiException(502, 'UPSTREAM_FAILURE', 'Provider returned invalid recipes');
  }
  const meals: unknown[] = Array.isArray(data.meals) ? data.meals : [];
  if (operation === 'recipe-details') {
    if (!meals[0] || typeof meals[0] !== 'object') {
      throw new ApiException(404, 'NOT_FOUND', 'Recipe was not found');
    }
    return normalizeRecipe(meals[0] as Record<string, unknown>);
  }
  return { items: meals.filter((m) => m && typeof m === 'object').map((m) => normalizeMealSummary(m as Record<string, unknown>)) };
}

export function remoteUrl(operation: Operation, input: string, mealDbKey: string): string {
  const encoded = encodeURIComponent(input);
  if (operation === 'products-lookup') {
    return `https://world.openfoodfacts.org/api/v3/product/${encoded}?fields=code,product_name,product_name_en,product_name_ru,brands,categories_tags,image_front_url,image_url`;
  }
  const base = `https://www.themealdb.com/api/json/v1/${encodeURIComponent(mealDbKey)}/`;
  switch (operation) {
    case 'recipes-search': return `${base}search.php?s=${encoded}`;
    case 'recipe-details': return `${base}lookup.php?i=${encoded}`;
    case 'recipes-by-ingredient': return `${base}filter.php?i=${encoded}`;
    case 'recipe-categories': return `${base}categories.php`;
  }
}

export function ttlFor(operation: Operation): number {
  return operation === 'recipes-search' || operation === 'recipes-by-ingredient' ? 3600 : 86400;
}

export async function serveCatalog(
  operation: Operation, request: Request, userId: string, deps: CatalogDeps,
): Promise<Response> {
  const requestId = crypto.randomUUID();
  const startedAt = deps.now();
  try {
    if (request.method === 'OPTIONS') return new Response(null, { status: 204, headers: responseHeaders });
    if (request.method !== 'GET') throw new ApiException(405, 'METHOD_NOT_ALLOWED', 'Only GET is supported');
    if (!userId) throw new ApiException(401, 'UNAUTHORIZED', 'Sign in to access the catalog');
    const url = new URL(request.url);
    const input = validateInput(operation, url);
    if (!(await deps.allowRequest(userId))) throw new ApiException(429, 'RATE_LIMITED', 'Please try again later');
    if (operation === 'products-lookup' && !(/@|https?:\/\//.test(deps.userAgent))) {
      throw new ApiException(500, 'CONFIGURATION_ERROR', 'Open Food Facts User-Agent is not configured');
    }
    if (operation !== 'products-lookup' && !/^[A-Za-z0-9_-]{1,64}$/.test(deps.mealDbKey)) {
      throw new ApiException(500, 'CONFIGURATION_ERROR', 'TheMealDB API key is not configured');
    }
    const source = operation === 'products-lookup' ? 'openfoodfacts' : 'themealdb';
    const key = `${operation}:${input.toLocaleLowerCase('en-US')}`;
    let cached: unknown | null = null;
    try { cached = await deps.readCache(source, key); }
    catch (error) { console.warn('Catalog cache read failure:', error instanceof Error ? error.message : 'unknown'); }
    if (cached !== null) {
      console.info(JSON.stringify({ event: 'catalog_ok', requestId, operation, cached: true, elapsedMs: deps.now() - startedAt }));
      return jsonResponse(cached);
    }

    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 6500);
    let response: Response;
    try {
      response = await deps.fetcher(remoteUrl(operation, input, deps.mealDbKey), {
        method: 'GET',
        signal: controller.signal,
        headers: { Accept: 'application/json', 'User-Agent': deps.userAgent },
      });
    } catch (error) {
      if (controller.signal.aborted) throw new ApiException(504, 'UPSTREAM_TIMEOUT', 'Catalog provider timed out');
      throw new ApiException(502, 'UPSTREAM_FAILURE', 'Catalog provider is unavailable');
    } finally { clearTimeout(timeout); }
    if (response.status === 404 && operation === 'products-lookup') {
      throw new ApiException(404, 'NOT_FOUND', 'Product was not found');
    }
    if (response.status === 429) throw new ApiException(503, 'UPSTREAM_RATE_LIMIT', 'Catalog provider rate limit reached');
    if (!response.ok) throw new ApiException(502, 'UPSTREAM_FAILURE', 'Catalog provider returned an error');
    let data: unknown;
    try { data = await response.json(); }
    catch { throw new ApiException(502, 'UPSTREAM_FAILURE', 'Catalog provider returned invalid JSON'); }
    if (!data || typeof data !== 'object' || Array.isArray(data)) {
      throw new ApiException(502, 'UPSTREAM_FAILURE', 'Catalog provider returned an invalid object');
    }
    const normalized = normalizeRemote(operation, data as Record<string, unknown>, input);
    try { await deps.writeCache(source, key, normalized, ttlFor(operation)); }
    catch (error) { console.warn('Catalog cache write failure:', error instanceof Error ? error.message : 'unknown'); }
    console.info(JSON.stringify({ event: 'catalog_ok', requestId, operation, cached: false, elapsedMs: deps.now() - startedAt }));
    return jsonResponse(normalized);
  } catch (error) {
    const safeError = error instanceof ApiException ? error.code : 'INTERNAL_ERROR';
    console.error(JSON.stringify({ event: 'catalog_error', requestId, operation, error: safeError }));
    return errorResponse(error, requestId);
  }
}

