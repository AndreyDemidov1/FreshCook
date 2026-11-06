-- Checks that should succeed after applying the migration in the SQL Editor.
do $$
declare n integer;
begin
  select count(*) into n from information_schema.tables
  where table_schema = 'public' and table_type='BASE TABLE'
  and table_name in (
    'profiles','user_settings','product_categories','recipe_categories',
    'products','storage_zones','stock_batches','recipes','ingredients',
    'recipe_ingredients','product_ingredients','meal_plan_selections',
    'shopping_items','catalog_query_cache');
  if n <> 14 then raise exception 'Expected 14 FreshCook tables; found %', n; end if;
  select count(*) into n from pg_class c join pg_namespace s on c.relnamespace=s.oid
  where s.nspname='public' and c.relname in (
    'profiles','user_settings','product_categories','recipe_categories',
    'products','storage_zones','stock_batches','recipes','ingredients',
    'recipe_ingredients','product_ingredients','meal_plan_selections',
    'shopping_items','catalog_query_cache') and c.relrowsecurity;
  if n <> 14 then raise exception 'RLS must be enabled on all 14 tables; found %', n; end if;
  select count(*) into n from public.product_categories where owner_id is null;
  if n < 5 then raise exception 'System product categories missing'; end if;
  select count(*) into n from public.recipe_categories where owner_id is null;
  if n < 5 then raise exception 'System recipe categories missing'; end if;
  raise notice 'FreshCook schema checks passed: 14 tables, RLS enabled, seeded categories';
end $$;
