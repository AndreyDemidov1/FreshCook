import { createSupabaseContext } from 'npm:@supabase/server@1';

const headers = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Methods': 'DELETE, OPTIONS',
  'Access-Control-Allow-Headers': 'authorization, apikey, content-type, x-client-info',
  'Cache-Control': 'no-store',
};

Deno.serve(async (request: Request): Promise<Response> => {
  if (request.method === 'OPTIONS') return new Response(null, { status: 204, headers });
  if (request.method !== 'DELETE') return Response.json({ error: 'METHOD_NOT_ALLOWED' }, { status: 405, headers });
  try {
    // Authenticate the *user* JWT first. A publishable key alone is not sufficient.
    const { data: context, error } = await createSupabaseContext(request, { auth: 'user' });
    const userId = context?.userClaims?.id;
    if (error || !userId) return Response.json({ error: 'UNAUTHORIZED' }, { status: 401, headers });

    // Only the authenticated user's ID is accepted. No user ID from request parameters.
    const result = await context.supabaseAdmin.auth.admin.deleteUser(userId);
    if (result.error) {
      console.error('delete-account: Supabase Admin API failed');
      return Response.json({ error: 'DELETE_FAILED' }, { status: 500, headers });
    }
    return new Response(null, { status: 204, headers });
  } catch (_error) {
    console.error('delete-account: internal error');
    return Response.json({ error: 'INTERNAL_ERROR' }, { status: 500, headers });
  }
});
