import assert from 'node:assert/strict';
import { test } from 'node:test';
import {
  ApiException,
  errorResponse,
  jsonResponse,
  normalizeMealSummary,
  normalizeProduct,
  normalizeRecipe,
  normalizeRemote,
  remoteUrl,
  serveCatalog,
  ttlFor,
  validateInput,
} from '../../supabase/functions/_shared/catalog.ts';

const target = (path) => new URL(`https://example.test/${path}`);
const req = (path, method = 'GET') => new Request(`https://example.test/${path}`, { method });
const meal = {
  idMeal: '52772', strMeal: '  Teriyaki Chicken  ', strCategory: 'Chicken',
  strArea: 'Japanese', strIngredient1: ' Chicken ', strMeasure1: ' 250 g ',
  strIngredient2: 'Salt', strMeasure2: 'to taste', strIngredient3: '',
};
const providerResponse = (body, status = 200) => new Response(JSON.stringify(body), {
  status, headers: { 'Content-Type': 'application/json' },
});
function fixtureDeps(options = {}) {
  const calls = { fetch: 0, write: 0, limit: 0 };
  const deps = {
    fetcher: async () => {
      calls.fetch++;
      return providerResponse({ meals: [meal] });
    },
    readCache: async () => null,
    writeCache: async () => { calls.write++; },
    allowRequest: async () => { calls.limit++; return true; },
    now: () => 1000,
    userAgent: 'FreshCook/0.3 (contact: test@example.test)',
    mealDbKey: '1',
    ...options,
  };
  return { deps, calls };
}
const body = async (response) => response.json();

// Validation and normalization test units (no network or database required).
test('GTIN: accepts 8 digits', () => assert.equal(validateInput('products-lookup', target('?gtin=12345678')), '12345678'));
test('GTIN: accepts 14 digits', () => assert.equal(validateInput('products-lookup', target('?gtin=12345678901234')), '12345678901234'));
test('GTIN: rejects letters', () => assert.throws(() => validateInput('products-lookup', target('?gtin=abc')), ApiException));
test('GTIN: rejects 15 digits', () => assert.throws(() => validateInput('products-lookup', target('?gtin=123456789012345')), /Invalid or missing/));
test('Recipe ID: accepts numeric ID', () => assert.equal(validateInput('recipe-details', target('?id=52772')), '52772'));
test('Recipe ID: rejects nonnumeric ID', () => assert.throws(() => validateInput('recipe-details', target('?id=abc')), ApiException));
test('Recipe search: trims whitespace', () => assert.equal(validateInput('recipes-search', target('?query=%20chicken%20')), 'chicken'));
test('Recipe search: rejects whitespace-only query', () => assert.throws(() => validateInput('recipes-search', target('?query=%20%20')), ApiException));
test('Recipe search: rejects query >100 symbols', () => assert.throws(() => validateInput('recipes-search', target(`?query=${'a'.repeat(101)}`)), ApiException));
test('Ingredient: accepts words and underscore', () => assert.equal(validateInput('recipes-by-ingredient', target('?ingredient=chicken_breast')), 'chicken_breast'));
test('Ingredient: rejects unsupported special characters', () => assert.throws(() => validateInput('recipes-by-ingredient', target('?ingredient=%3Cscript%3E')), ApiException));
test('Recipe categories: does not require a parameter', () => assert.equal(validateInput('recipe-categories', target('')), ''));
test('Recipe: retains original measures without invented conversion', () => {
  const normalized = normalizeRecipe(meal);
  assert.equal(normalized.ingredients.length, 2);
  assert.deepEqual(normalized.ingredients[0], { name: 'Chicken', measureText: '250 g', quantity: null, unit: null });
  assert.deepEqual(normalized.ingredients[1], { name: 'Salt', measureText: 'to taste', quantity: null, unit: null });
});
test('Recipe: absent optional fields are null', () => {
  const normalized = normalizeRecipe({ idMeal: 1, strMeal: 'Food' });
  assert.equal(normalized.instructions, null);
  assert.equal(normalized.category, null);
});
test('Recipe summary: preserves id/name/optional category', () => {
  assert.deepEqual(normalizeMealSummary({ idMeal: '42', strMeal: 'Soup' }), {
    id: '42', name: 'Soup', category: null, area: null, imageUrl: null, source: 'themealdb',
  });
});
test('Product: normalizes valid Open Food Facts data', () => {
  const result = normalizeProduct({ product: { product_name: 'Nutella', brands: 'Ferrero', categories_tags: ['en:spreads', 77] } }, '3017620422003');
  assert.equal(result.barcode, '3017620422003');
  assert.equal(result.name, 'Nutella');
  assert.deepEqual(result.categories, ['en:spreads']);
});
test('Product: missing product returns 404 NOT_FOUND', () => {
  assert.throws(() => normalizeProduct({}, '12345678'), (e) => e.status === 404 && e.code === 'NOT_FOUND');
});
test('Remote: empty recipe search gives items: []', () => assert.deepEqual(normalizeRemote('recipes-search', { meals: null }, 'x'), { items: [] }));
test('Remote: invalid meals array returns 502', () => {
  assert.throws(() => normalizeRemote('recipes-search', { meals: 'bad' }, 'x'), (e) => e.status === 502);
});
test('Remote: missing recipe details returns 404', () => {
  assert.throws(() => normalizeRemote('recipe-details', { meals: null }, '42'), (e) => e.status === 404);
});
test('Remote: invalid categories returns 502', () => {
  assert.throws(() => normalizeRemote('recipe-categories', { categories: 'bad' }, ''), (e) => e.status === 502);
});
test('Remote: valid categories normalize description', () => {
  const output = normalizeRemote('recipe-categories', { categories: [{ strCategory: 'Seafood', strCategoryDescription: 'Fish' }] }, '');
  assert.equal(output.items[0].name, 'Seafood');
  assert.equal(output.items[0].description, 'Fish');
});
test('URLs: Open Food Facts is HTTPS and GTIN is encoded', () => assert.match(remoteUrl('products-lookup', '12345678', '1'), /^https:\/\/world\.openfoodfacts\.org\/api\/v3\/product\/12345678\?/));
test('URLs: TheMealDB API key is injected from configuration', () => assert.match(remoteUrl('recipes-search', 'chicken', '999'), /\/v1\/999\/search\.php\?s=chicken$/));
test('URLs: ingredient string is URL-encoded', () => assert.match(remoteUrl('recipes-by-ingredient', 'chicken breast', '1'), /chicken%20breast$/));
test('TTL: short search cache is one hour', () => assert.equal(ttlFor('recipes-search'), 3600));
test('TTL: categories cache is 24 hours', () => assert.equal(ttlFor('recipe-categories'), 86400));
test('HTTP: JSON helper sets application/json', async () => {
  const res = jsonResponse({ ready: true }, 201);
  assert.equal(res.status, 201);
  assert.match(res.headers.get('Content-Type'), /application\/json/);
  assert.deepEqual(await body(res), { ready: true });
});
test('HTTP: typed error preserves safe code/status/requestId', async () => {
  const res = errorResponse(new ApiException(429, 'RATE_LIMITED', 'Slow down'), 'req-test');
  assert.equal(res.status, 429);
  assert.deepEqual(await body(res), { error: { code: 'RATE_LIMITED', message: 'Slow down', requestId: 'req-test' } });
});
test('HTTP: unknown error hides internal details', async () => {
  const res = errorResponse(new Error('secret credentials'), 'req-test');
  assert.equal(res.status, 500);
  assert.doesNotMatch(JSON.stringify(await body(res)), /secret credentials/);
});

test('Endpoint: OPTIONS preflight does not call providers', async () => {
  const { deps, calls } = fixtureDeps();
  const res = await serveCatalog('recipe-categories', req('', 'OPTIONS'), '', deps);
  assert.equal(res.status, 204);
  assert.equal(calls.fetch, 0);
});
test('Endpoint: rejects POST with 405', async () => {
  const { deps } = fixtureDeps();
  const res = await serveCatalog('recipe-categories', req('', 'POST'), 'user-1', deps);
  assert.equal(res.status, 405);
  assert.equal((await body(res)).error.code, 'METHOD_NOT_ALLOWED');
});
test('Endpoint: rejects missing user with 401', async () => {
  const { deps } = fixtureDeps();
  const res = await serveCatalog('recipe-categories', req(''), '', deps);
  assert.equal(res.status, 401);
  assert.equal((await body(res)).error.code, 'UNAUTHORIZED');
});
test('Endpoint: rejects invalid input before network', async () => {
  const { deps, calls } = fixtureDeps();
  const res = await serveCatalog('products-lookup', req('?gtin=bad'), 'user-1', deps);
  assert.equal(res.status, 400);
  assert.equal(calls.fetch, 0);
});
test('Endpoint: rate limit returns 429 without provider call', async () => {
  const { deps, calls } = fixtureDeps({ allowRequest: () => false });
  const res = await serveCatalog('recipes-search', req('?query=chicken'), 'user-1', deps);
  assert.equal(res.status, 429);
  assert.equal((await body(res)).error.code, 'RATE_LIMITED');
  assert.equal(calls.fetch, 0);
});
test('Endpoint: cache hit returns cached payload without fetch', async () => {
  const expected = { items: [{ id: '123', name: 'Cached' }] };
  const { deps, calls } = fixtureDeps({ readCache: async () => expected });
  const res = await serveCatalog('recipes-search', req('?query=chicken'), 'user-1', deps);
  assert.equal(res.status, 200);
  assert.deepEqual(await body(res), expected);
  assert.equal(calls.fetch, 0);
  assert.equal(calls.write, 0);
});
test('Endpoint: cache miss fetches, normalizes and writes one item', async () => {
  const { deps, calls } = fixtureDeps();
  const res = await serveCatalog('recipes-search', req('?query=chicken'), 'user-1', deps);
  assert.equal(res.status, 200);
  assert.equal((await body(res)).items[0].id, '52772');
  assert.equal(calls.fetch, 1);
  assert.equal(calls.write, 1);
});
test('Endpoint: rejects missing Open Food Facts User-Agent', async () => {
  const { deps, calls } = fixtureDeps({ userAgent: '' });
  const res = await serveCatalog('products-lookup', req('?gtin=12345678'), 'user-1', deps);
  assert.equal(res.status, 500);
  assert.equal((await body(res)).error.code, 'CONFIGURATION_ERROR');
  assert.equal(calls.fetch, 0);
});
test('Endpoint: rejects missing TheMealDB key', async () => {
  const { deps } = fixtureDeps({ mealDbKey: '' });
  const res = await serveCatalog('recipe-categories', req(''), 'user-1', deps);
  assert.equal(res.status, 500);
  assert.equal((await body(res)).error.code, 'CONFIGURATION_ERROR');
});
test('Endpoint: provider 429 becomes 503 with safe code', async () => {
  const { deps } = fixtureDeps({ fetcher: async () => providerResponse({}, 429) });
  const res = await serveCatalog('recipe-categories', req(''), 'user-1', deps);
  assert.equal(res.status, 503);
  assert.equal((await body(res)).error.code, 'UPSTREAM_RATE_LIMIT');
});
test('Endpoint: provider 500 becomes 502', async () => {
  const { deps } = fixtureDeps({ fetcher: async () => providerResponse({}, 500) });
  const res = await serveCatalog('recipe-categories', req(''), 'user-1', deps);
  assert.equal(res.status, 502);
  assert.equal((await body(res)).error.code, 'UPSTREAM_FAILURE');
});
test('Endpoint: invalid provider JSON becomes 502', async () => {
  const { deps } = fixtureDeps({ fetcher: async () => new Response('{invalid-json') });
  const res = await serveCatalog('recipe-categories', req(''), 'user-1', deps);
  assert.equal(res.status, 502);
});
test('Endpoint: network exception becomes 502', async () => {
  const { deps } = fixtureDeps({ fetcher: async () => { throw new Error('external provider connection failed'); } });
  const res = await serveCatalog('recipe-categories', req(''), 'user-1', deps);
  assert.equal(res.status, 502);
  assert.doesNotMatch(JSON.stringify(await body(res)), /external provider connection failed/);
});
test('Endpoint: cache failure is nonfatal', async () => {
  const { deps, calls } = fixtureDeps({ readCache: async () => { throw new Error('cache unavailable'); } });
  const res = await serveCatalog('recipes-search', req('?query=chicken'), 'user-1', deps);
  assert.equal(res.status, 200);
  assert.equal(calls.fetch, 1);
});
test('Endpoint: cache write failure does not break a successful provider response', async () => {
  const { deps } = fixtureDeps({ writeCache: async () => { throw new Error('cache write failed'); } });
  const res = await serveCatalog('recipes-search', req('?query=chicken'), 'user-1', deps);
  assert.equal(res.status, 200);
});
