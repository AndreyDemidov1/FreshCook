import assert from 'node:assert/strict';
import { test } from 'node:test';
import { readFileSync } from 'node:fs';
import { Script } from 'node:vm';

const readJSON = (filename) => JSON.parse(readFileSync(filename, 'utf8'));
const collection = readJSON('backend/postman/FreshCook_Backend_Regression.postman_collection.json');
const environment = readJSON('backend/postman/FreshCook_Test_Environment.postman_environment.example.json');
const requests = collection.item.flatMap((folder) => folder.item);
const op = (entry) => entry.request.url.replace('{{baseUrl}}', '').split('?')[0];
const edge = ['products-lookup', 'recipes-search', 'recipe-details', 'recipes-by-ingredient', 'recipe-categories'];
const rest = ['profiles', 'user_settings', 'product_categories', 'recipe_categories', 'products', 'storage_zones', 'stock_batches', 'recipes', 'ingredients', 'recipe_ingredients', 'product_ingredients', 'meal_plan_selections', 'shopping_items'];

test('Postman v2.1 collection has six ordered folders and 43 requests', () => {
  assert.match(collection.info.schema, /v2\.1\.0/);
  assert.equal(collection.item.length, 6);
  assert.equal(requests.length, 43);
});
test('Every API path has an explicit negative scenario', () => {
  for (const name of edge) assert.ok(requests.some((r) => op(r) === `/functions/v1/${name}` && /Неверный|Недопустимый/.test(r.name)), name);
  for (const name of rest) assert.ok(requests.some((r) => op(r) === `/rest/v1/${name}` && r.name.includes('неизвестное поле')), name);
});
test('Every request has a syntactically valid JavaScript test script', () => {
  for (const r of requests) {
    const scripts = r.event?.filter((e) => e.listen === 'test').flatMap((e) => e.script.exec) ?? [];
    assert.ok(scripts.length, `Missing tests: ${r.name}`);
    assert.doesNotThrow(() => new Script(scripts.join('\n')), `Invalid Postman JS: ${r.name}`);
  }
});
test('All requests use runtime environment baseUrl and publishableKey', () => {
  for (const r of requests) {
    assert.ok(r.request.url.startsWith('{{baseUrl}}/'), `Unexpected static URL: ${r.name}`);
    assert.ok(r.request.header.some((h) => h.key.toLowerCase() === 'apikey' && h.value === '{{publishableKey}}'), r.name);
  }
});
test('Environment template stores exactly six non-secret initial variables', () => {
  const keys = environment.values.map((entry) => entry.key);
  assert.deepEqual(keys, ['baseUrl', 'publishableKey', 'emailA', 'passwordA', 'emailB', 'passwordB']);
  for (const v of environment.values) {
    if (v.key === 'baseUrl') continue;
    assert.equal(v.value, '', `Unexpectedly stored credential: ${v.key}`);
  }
});
test('Test collection contains no literal credentials or real user tokens', () => {
  const serialized = JSON.stringify(collection);
  assert.doesNotMatch(serialized, /sb_secret_|sb_publishable_[A-Za-z0-9]{15,}|eyJhbGciOi[A-Za-z0-9._-]{40,}/);
  assert.doesNotMatch(serialized, /@yandex\.ru/);
});
