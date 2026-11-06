import { makeEdgeFunction } from '../_shared/supabase-handler.ts';

Deno.serve(makeEdgeFunction('products-lookup'));
