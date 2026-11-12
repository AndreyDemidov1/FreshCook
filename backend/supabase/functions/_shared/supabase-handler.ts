/** Authenticated catalog endpoint. No service key is sent to the client. */
import { createSupabaseContext } from 'npm:@supabase/server@1';
import {
  errorResponse,
  jsonResponse,
  responseHeaders,
  serveCatalog,
  type Operation,
} from './catalog.ts';

export function makeEdgeFunction(operation: Operation) {
  return async (request: Request): Promise<Response> => {
    // OPTIONS is answered before authentication so browser preflight works.
    if (request.method === 'OPTIONS') {
      return new Response(null, { status: 204, headers: responseHeaders });
    }

    const requestId = crypto.randomUUID();
    try {
      // Even with verify_jwt = false at the gateway, this checks the user JWT.
      // The gateway's public key is NOT considered user authentication.
      const { data: context, error: authError } = await createSupabaseContext(
        request,
        { auth: 'user' },
      );
      if (authError || !context?.userClaims?.id) {
        return jsonResponse({
          error: {
            code: 'UNAUTHORIZED',
            message: 'A valid user session is required',
            requestId,
          },
        }, 401);
      }

      const admin = context.supabaseAdmin;
      return serveCatalog(operation, request, context.userClaims.id, {
        fetcher: fetch,
        now: Date.now,
        userAgent: Deno.env.get('OFF_USER_AGENT') ?? '',
        mealDbKey: Deno.env.get('THEMEALDB_API_KEY') ?? '',
        readCache: async (source, key) => {
          const { data, error } = await admin.from('catalog_query_cache')
            .select('response_json,expires_at')
            .eq('source', source)
            .eq('query_key', key)
            .maybeSingle();
          if (error) throw error;
          if (!data || Date.parse(data.expires_at) <= Date.now()) return null;
          return data.response_json;
        },
        writeCache: async (source, key, value, ttlSeconds) => {
          const timestamp = Date.now();
          const { error } = await admin.from('catalog_query_cache').upsert({
            source,
            query_key: key,
            response_json: value,
            fetched_at: new Date(timestamp).toISOString(),
            expires_at: new Date(timestamp + ttlSeconds * 1000).toISOString(),
          }, { onConflict: 'source,query_key' });
          if (error) throw error;
        },
        allowRequest: async (userId) => {
          const { data, error } = await admin.rpc('check_catalog_rate_limit', {
            p_user_id: userId,
          });
          if (error) throw error;
          return data === true;
        },
      });
    } catch (error) {
      console.error(JSON.stringify({
        event: 'catalog_handler_error',
        operation,
        requestId,
      }));
      return errorResponse(error, requestId);
    }
  };
}
