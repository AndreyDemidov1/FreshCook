-- Visible built-in categories on first login (owner_id is NULL).
insert into public.product_categories(name,icon_name) values
 ('Молочные продукты','milk'), ('Овощи','carrot'), ('Фрукты','apple'),
 ('Мясо и птица','beef'), ('Рыба','fish'), ('Крупы','wheat'),
 ('Выпечка','sandwich'), ('Напитки','cup-soda'), ('Другое','package')
on conflict do nothing;

insert into public.recipe_categories(name,external_name) values
 ('Завтраки','Breakfast'), ('Десерты','Dessert'), ('Супы',null),
 ('Основные блюда',null), ('Морепродукты','Seafood'),
 ('Гарниры','Side'), ('Выпечка',null), ('Другое',null)
on conflict do nothing;

insert into public.ingredients(name,normalized_name,default_unit) values
 ('Молоко','молоко','ml'),('Мука','мука','g'),('Яйцо','яйцо','pcs'),
 ('Соль','соль','g'),('Сахар','сахар','g'),('Картофель','картофель','g')
on conflict do nothing;
