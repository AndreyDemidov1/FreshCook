-- FreshCook: 14 application tables; Supabase Auth owns auth.users.
-- Run in an empty Supabase project via: supabase db reset / supabase db push.
create extension if not exists pgcrypto;

create table public.profiles (
  id uuid primary key default gen_random_uuid(),
  auth_user_id uuid not null unique references auth.users(id) on delete cascade,
  display_name text not null default '',
  avatar_url text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint profile_display_name_length check (char_length(display_name) <= 100)
);

create table public.user_settings (
  id uuid primary key default gen_random_uuid(),
  profile_id uuid not null unique references public.profiles(id) on delete cascade,
  theme text not null default 'system' check (theme in ('system','light','dark')),
  expiration_warning_days integer not null default 3 check (expiration_warning_days between 1 and 30),
  notifications_enabled boolean not null default true,
  updated_at timestamptz not null default now()
);

create table public.product_categories (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid references public.profiles(id) on delete cascade,
  name text not null check (length(btrim(name)) between 1 and 80),
  icon_name text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create unique index product_category_system_name_unique on public.product_categories(lower(name)) where owner_id is null;
create unique index product_category_user_name_unique on public.product_categories(owner_id,lower(name)) where owner_id is not null;

create table public.recipe_categories (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid references public.profiles(id) on delete cascade,
  name text not null check (length(btrim(name)) between 1 and 80),
  external_name text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint external_recipe_category_is_system check (external_name is null or owner_id is null)
);
create unique index recipe_category_system_name_unique on public.recipe_categories(lower(name)) where owner_id is null;
create unique index recipe_category_user_name_unique on public.recipe_categories(owner_id,lower(name)) where owner_id is not null;

create table public.products (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid references public.profiles(id) on delete cascade,
  category_id uuid references public.product_categories(id) on delete set null,
  name text not null check (length(btrim(name)) between 1 and 200),
  barcode text check (barcode is null or barcode ~ '^[0-9]{8,14}$'),
  brand text,
  default_unit text not null default 'pcs',
  image_url text,
  source text not null default 'custom' check (source in ('custom','openfoodfacts')),
  external_id text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint product_source_owner_rule check (
    (source = 'custom' and owner_id is not null) or
    (source = 'openfoodfacts' and owner_id is null and external_id is not null)
  )
);
create unique index products_external_source_unique on public.products(source,external_id) where owner_id is null;
create index products_owner_idx on public.products(owner_id);

create table public.storage_zones (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles(id) on delete cascade,
  name text not null check (length(btrim(name)) between 1 and 80),
  zone_type text not null default 'other' check (zone_type in ('fridge','freezer','pantry','other')),
  updated_at timestamptz not null default now()
);
create unique index storage_zones_user_name_unique on public.storage_zones(owner_id,lower(name));

create table public.stock_batches (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles(id) on delete cascade,
  product_id uuid not null references public.products(id) on delete restrict,
  storage_zone_id uuid references public.storage_zones(id) on delete set null,
  quantity numeric(12,3) not null check (quantity > 0),
  unit text not null default 'pcs',
  expiration_date date,
  added_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index stock_batches_owner_expiration_idx on public.stock_batches(owner_id,expiration_date);

create table public.recipes (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid references public.profiles(id) on delete cascade,
  category_id uuid references public.recipe_categories(id) on delete set null,
  name text not null check (length(btrim(name)) between 1 and 200),
  instructions text,
  servings integer not null default 1 check (servings between 1 and 100),
  image_url text,
  source text not null default 'custom' check (source in ('custom','themealdb')),
  external_id text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint recipe_source_owner_rule check (
    (source = 'custom' and owner_id is not null) or
    (source = 'themealdb' and owner_id is null and external_id is not null)
  )
);
create unique index recipes_external_source_unique on public.recipes(source,external_id) where owner_id is null;
create index recipes_owner_idx on public.recipes(owner_id);

create table public.ingredients (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid references public.profiles(id) on delete cascade,
  name text not null check (length(btrim(name)) between 1 and 120),
  normalized_name text not null check (length(btrim(normalized_name)) between 1 and 120),
  default_unit text,
  updated_at timestamptz not null default now()
);
create unique index ingredient_global_name_unique on public.ingredients(lower(normalized_name)) where owner_id is null;
create unique index ingredient_private_name_unique on public.ingredients(owner_id,lower(normalized_name)) where owner_id is not null;

create table public.recipe_ingredients (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid references public.profiles(id) on delete cascade,
  recipe_id uuid not null references public.recipes(id) on delete cascade,
  ingredient_id uuid not null references public.ingredients(id) on delete restrict,
  position integer not null check (position between 1 and 100),
  quantity numeric(12,3) check (quantity is null or quantity > 0),
  unit text,
  measure_text text,
  unique(recipe_id,position)
);
create index recipe_ingredients_ingredient_idx on public.recipe_ingredients(ingredient_id);

create table public.product_ingredients (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles(id) on delete cascade,
  product_id uuid not null references public.products(id) on delete cascade,
  ingredient_id uuid not null references public.ingredients(id) on delete cascade,
  is_confirmed boolean not null default false,
  unique(owner_id,product_id,ingredient_id)
);

create table public.meal_plan_selections (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles(id) on delete cascade,
  recipe_id uuid not null references public.recipes(id) on delete cascade,
  planned_date date not null,
  meal_type text not null check (meal_type in ('breakfast','lunch','dinner','snack')),
  servings integer not null default 1 check (servings between 1 and 100),
  updated_at timestamptz not null default now()
);
create index meal_plan_owner_date_idx on public.meal_plan_selections(owner_id,planned_date);

create table public.shopping_items (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles(id) on delete cascade,
  product_id uuid references public.products(id) on delete set null,
  ingredient_id uuid references public.ingredients(id) on delete set null,
  source_recipe_id uuid references public.recipes(id) on delete set null,
  name text not null check (length(btrim(name)) between 1 and 200),
  quantity numeric(12,3) check (quantity is null or quantity > 0),
  unit text,
  is_purchased boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index shopping_items_owner_idx on public.shopping_items(owner_id);

create table public.catalog_query_cache (
  id uuid primary key default gen_random_uuid(),
  source text not null check (source in ('openfoodfacts','themealdb')),
  query_key text not null,
  response_json jsonb not null,
  fetched_at timestamptz not null default now(),
  expires_at timestamptz not null,
  unique (source,query_key)
);
create index catalog_cache_expiration_idx on public.catalog_query_cache(expires_at);

-- Utility functions; user-visible data remains protected by RLS.
create or replace function public.current_profile_id()
returns uuid language sql stable security definer set search_path = '' as $$
  select id from public.profiles where auth_user_id = (select auth.uid()) limit 1
$$;
revoke all on function public.current_profile_id() from public, anon;
grant execute on function public.current_profile_id() to authenticated, service_role;

-- These functions avoid cross-user references to otherwise hidden rows.
create or replace function public.can_use_product(p_id uuid)
returns boolean language sql stable security definer set search_path = '' as $$
  select exists(select 1 from public.products p where p.id=p_id and (p.owner_id is null or p.owner_id=public.current_profile_id()))
$$;
create or replace function public.can_use_ingredient(p_id uuid)
returns boolean language sql stable security definer set search_path = '' as $$
  select exists(select 1 from public.ingredients i where i.id=p_id and (i.owner_id is null or i.owner_id=public.current_profile_id()))
$$;
create or replace function public.can_use_recipe(p_id uuid)
returns boolean language sql stable security definer set search_path = '' as $$
  select exists(select 1 from public.recipes r where r.id=p_id and (r.owner_id is null or r.owner_id=public.current_profile_id()))
$$;
create or replace function public.owns_recipe(p_id uuid)
returns boolean language sql stable security definer set search_path = '' as $$
  select exists(select 1 from public.recipes r where r.id=p_id and r.owner_id=public.current_profile_id())
$$;
create or replace function public.can_use_product_category(p_id uuid)
returns boolean language sql stable security definer set search_path = '' as $$
  select exists(select 1 from public.product_categories c where c.id=p_id and (c.owner_id is null or c.owner_id=public.current_profile_id()))
$$;
create or replace function public.can_use_recipe_category(p_id uuid)
returns boolean language sql stable security definer set search_path = '' as $$
  select exists(select 1 from public.recipe_categories c where c.id=p_id and (c.owner_id is null or c.owner_id=public.current_profile_id()))
$$;
create or replace function public.owns_storage_zone(p_id uuid)
returns boolean language sql stable security definer set search_path = '' as $$
  select exists(select 1 from public.storage_zones z where z.id=p_id and z.owner_id=public.current_profile_id())
$$;
do $$ declare fn text; begin
  foreach fn in array array['can_use_product','can_use_ingredient','can_use_recipe','owns_recipe','can_use_product_category','can_use_recipe_category','owns_storage_zone'] loop
    execute format('revoke all on function public.%I(uuid) from public, anon',fn);
    execute format('grant execute on function public.%I(uuid) to authenticated, service_role',fn);
  end loop;
end $$;

create or replace function public.touch_updated_at()
returns trigger language plpgsql set search_path = '' as $$
begin new.updated_at = now(); return new; end $$;
do $$ declare tbl text; begin
  foreach tbl in array array['profiles','user_settings','product_categories','recipe_categories','products','storage_zones','stock_batches','recipes','ingredients','meal_plan_selections','shopping_items'] loop
    execute format('create trigger touch_%I before update on public.%I for each row execute function public.touch_updated_at()',tbl,tbl);
  end loop;
end $$;

create or replace function public.guard_profile_identity()
returns trigger language plpgsql set search_path = '' as $$
begin
  if new.id is distinct from old.id or new.auth_user_id is distinct from old.auth_user_id then
    raise exception 'Profile identity cannot be changed';
  end if;
  return new;
end $$;
create trigger profiles_guard_identity before update on public.profiles for each row execute function public.guard_profile_identity();

-- Create profile and settings for both confirmed and still-unconfirmed signups.
create or replace function public.handle_new_auth_user()
returns trigger language plpgsql security definer set search_path = '' as $$
declare p_id uuid;
begin
  insert into public.profiles(auth_user_id,display_name)
    values(new.id, left(coalesce(new.raw_user_meta_data->>'display_name',''),100))
    returning id into p_id;
  insert into public.user_settings(profile_id) values(p_id);
  return new;
end $$;
create trigger on_auth_user_created after insert on auth.users for each row execute function public.handle_new_auth_user();

-- RLS policies. The anon role never sees application data.
do $$ declare tbl text; begin
  foreach tbl in array array['profiles','user_settings','product_categories','recipe_categories','products','storage_zones','stock_batches','recipes','ingredients','recipe_ingredients','product_ingredients','meal_plan_selections','shopping_items','catalog_query_cache'] loop
    execute format('alter table public.%I enable row level security',tbl);
    execute format('revoke all on table public.%I from anon',tbl);
  end loop;
end $$;
-- Shared cache: only service-role server code; no SELECT/INSERT policies for users.
revoke all on public.catalog_query_cache from authenticated;

create policy profiles_select on public.profiles for select to authenticated using (auth_user_id = (select auth.uid()));
create policy profiles_update on public.profiles for update to authenticated using (auth_user_id = (select auth.uid())) with check (auth_user_id = (select auth.uid()));

create policy user_settings_select on public.user_settings for select to authenticated using (profile_id = (select public.current_profile_id()));
create policy user_settings_update on public.user_settings for update to authenticated using (profile_id = (select public.current_profile_id())) with check (profile_id = (select public.current_profile_id()));

create policy pc_select on public.product_categories for select to authenticated using (owner_id is null or owner_id = (select public.current_profile_id()));
create policy pc_insert on public.product_categories for insert to authenticated with check (owner_id = (select public.current_profile_id()));
create policy pc_update on public.product_categories for update to authenticated using (owner_id = (select public.current_profile_id())) with check (owner_id = (select public.current_profile_id()));
create policy pc_delete on public.product_categories for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy rc_select on public.recipe_categories for select to authenticated using (owner_id is null or owner_id = (select public.current_profile_id()));
create policy rc_insert on public.recipe_categories for insert to authenticated with check (owner_id = (select public.current_profile_id()));
create policy rc_update on public.recipe_categories for update to authenticated using (owner_id = (select public.current_profile_id())) with check (owner_id = (select public.current_profile_id()));
create policy rc_delete on public.recipe_categories for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy products_select on public.products for select to authenticated using (owner_id is null or owner_id = (select public.current_profile_id()));
create policy products_insert on public.products for insert to authenticated with check (
  owner_id = (select public.current_profile_id()) and source='custom' and
  (category_id is null or public.can_use_product_category(category_id))
);
create policy products_update on public.products for update to authenticated using (owner_id = (select public.current_profile_id())) with check (
  owner_id = (select public.current_profile_id()) and source='custom' and
  (category_id is null or public.can_use_product_category(category_id))
);
create policy products_delete on public.products for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy zones_select on public.storage_zones for select to authenticated using (owner_id = (select public.current_profile_id()));
create policy zones_insert on public.storage_zones for insert to authenticated with check (owner_id = (select public.current_profile_id()));
create policy zones_update on public.storage_zones for update to authenticated using (owner_id = (select public.current_profile_id())) with check (owner_id = (select public.current_profile_id()));
create policy zones_delete on public.storage_zones for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy batches_select on public.stock_batches for select to authenticated using (owner_id = (select public.current_profile_id()));
create policy batches_insert on public.stock_batches for insert to authenticated with check (
  owner_id = (select public.current_profile_id()) and public.can_use_product(product_id) and
  (storage_zone_id is null or public.owns_storage_zone(storage_zone_id))
);
create policy batches_update on public.stock_batches for update to authenticated using (owner_id = (select public.current_profile_id())) with check (
  owner_id = (select public.current_profile_id()) and public.can_use_product(product_id) and
  (storage_zone_id is null or public.owns_storage_zone(storage_zone_id))
);
create policy batches_delete on public.stock_batches for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy recipes_select on public.recipes for select to authenticated using (owner_id is null or owner_id = (select public.current_profile_id()));
create policy recipes_insert on public.recipes for insert to authenticated with check (
  owner_id = (select public.current_profile_id()) and source='custom' and
  (category_id is null or public.can_use_recipe_category(category_id))
);
create policy recipes_update on public.recipes for update to authenticated using (owner_id = (select public.current_profile_id())) with check (
  owner_id = (select public.current_profile_id()) and source='custom' and
  (category_id is null or public.can_use_recipe_category(category_id))
);
create policy recipes_delete on public.recipes for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy ingredients_select on public.ingredients for select to authenticated using (owner_id is null or owner_id = (select public.current_profile_id()));
create policy ingredients_insert on public.ingredients for insert to authenticated with check (owner_id = (select public.current_profile_id()));
create policy ingredients_update on public.ingredients for update to authenticated using (owner_id = (select public.current_profile_id())) with check (owner_id = (select public.current_profile_id()));
create policy ingredients_delete on public.ingredients for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy ri_select on public.recipe_ingredients for select to authenticated using (
  (owner_id is null and public.can_use_recipe(recipe_id)) or owner_id = (select public.current_profile_id())
);
create policy ri_insert on public.recipe_ingredients for insert to authenticated with check (
  owner_id = (select public.current_profile_id()) and public.owns_recipe(recipe_id) and public.can_use_ingredient(ingredient_id)
);
create policy ri_update on public.recipe_ingredients for update to authenticated using (owner_id = (select public.current_profile_id())) with check (
  owner_id = (select public.current_profile_id()) and public.owns_recipe(recipe_id) and public.can_use_ingredient(ingredient_id)
);
create policy ri_delete on public.recipe_ingredients for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy pi_select on public.product_ingredients for select to authenticated using (owner_id = (select public.current_profile_id()));
create policy pi_insert on public.product_ingredients for insert to authenticated with check (
  owner_id = (select public.current_profile_id()) and public.can_use_product(product_id) and public.can_use_ingredient(ingredient_id)
);
create policy pi_update on public.product_ingredients for update to authenticated using (owner_id = (select public.current_profile_id())) with check (
  owner_id = (select public.current_profile_id()) and public.can_use_product(product_id) and public.can_use_ingredient(ingredient_id)
);
create policy pi_delete on public.product_ingredients for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy mp_select on public.meal_plan_selections for select to authenticated using (owner_id = (select public.current_profile_id()));
create policy mp_insert on public.meal_plan_selections for insert to authenticated with check (owner_id = (select public.current_profile_id()) and public.can_use_recipe(recipe_id));
create policy mp_update on public.meal_plan_selections for update to authenticated using (owner_id = (select public.current_profile_id())) with check (owner_id = (select public.current_profile_id()) and public.can_use_recipe(recipe_id));
create policy mp_delete on public.meal_plan_selections for delete to authenticated using (owner_id = (select public.current_profile_id()));

create policy si_select on public.shopping_items for select to authenticated using (owner_id = (select public.current_profile_id()));
create policy si_insert on public.shopping_items for insert to authenticated with check (
  owner_id = (select public.current_profile_id()) and
  (product_id is null or public.can_use_product(product_id)) and
  (ingredient_id is null or public.can_use_ingredient(ingredient_id)) and
  (source_recipe_id is null or public.can_use_recipe(source_recipe_id))
);
create policy si_update on public.shopping_items for update to authenticated using (owner_id = (select public.current_profile_id())) with check (
  owner_id = (select public.current_profile_id()) and
  (product_id is null or public.can_use_product(product_id)) and
  (ingredient_id is null or public.can_use_ingredient(ingredient_id)) and
  (source_recipe_id is null or public.can_use_recipe(source_recipe_id))
);
create policy si_delete on public.shopping_items for delete to authenticated using (owner_id = (select public.current_profile_id()));

-- Lock privileged fields from direct client tampering; uses per-role table grants.
do $$ declare tbl text; begin
  foreach tbl in array array['profiles','user_settings','product_categories','recipe_categories','products','storage_zones','stock_batches','recipes','ingredients','recipe_ingredients','product_ingredients','meal_plan_selections','shopping_items'] loop
    execute format('revoke all on public.%I from authenticated',tbl);
    execute format('grant select, update, delete on public.%I to authenticated',tbl);
  end loop;
end $$;
-- Insert allowed only on mutable user-owned tables (profile / settings via auth trigger).
do $$ declare tbl text; begin
  foreach tbl in array array['product_categories','recipe_categories','products','storage_zones','stock_batches','recipes','ingredients','recipe_ingredients','product_ingredients','meal_plan_selections','shopping_items'] loop
    execute format('grant insert on public.%I to authenticated',tbl);
  end loop;
end $$;

-- Avoid writes to provider-owned/system data via RLS, and avoid allowing callers
-- to alter links to other users through ownership validation.

-- Operational-only distributed rate limiter. It is NOT part of the 14 domain tables.
-- Internal schema is not exposed by Supabase PostgREST.
create schema if not exists internal;
revoke all on schema internal from public, anon, authenticated;
create table internal.catalog_rate_windows (
  user_id uuid not null references auth.users(id) on delete cascade,
  window_started_at timestamptz not null,
  request_count integer not null default 1,
  primary key (user_id,window_started_at)
);
revoke all on internal.catalog_rate_windows from public, anon, authenticated;

-- Atomic upsert ensures the limit is shared among all Edge Function workers.
create or replace function public.check_catalog_rate_limit(p_user_id uuid)
returns boolean language plpgsql security definer set search_path = '' as $$
declare requests integer;
begin
  if p_user_id is null then return false; end if;
  insert into internal.catalog_rate_windows(user_id,window_started_at,request_count)
    values(p_user_id, date_trunc('minute',now()), 1)
    on conflict(user_id,window_started_at)
    do update set request_count=internal.catalog_rate_windows.request_count + 1
    returning request_count into requests;
  return requests <= 30;
end $$;
revoke all on function public.check_catalog_rate_limit(uuid) from public, anon, authenticated;
grant execute on function public.check_catalog_rate_limit(uuid) to service_role;
