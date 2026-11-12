import { makeEdgeFunction } from '../_shared/supabase-handler.ts';

Deno.serve(makeEdgeFunction('recipes-by-ingredient'));
