insert into
    models (model_name, model_type, model_base_price)
values
    ('Х', 'NONE', 1000.00),
    ('1Х', 'GLASS', 1000.00),
    ('Ф2А', 'NONE', 2000.00),
    ('Ф8', 'GLASS', 2000.00),
    ('17ХО', 'MIRROR', 3000.00);

insert into
    colors(color_name)
values
    ('Бетон светлый'),
    ('Мокко'),
    ('Санторини белый');

insert into
    glasses(glass_name, glass_model_type)
values
    ('Сатин', 'GLASS'),
    ('Нет', 'NONE'),
    ('Графит', 'GLASS'),
    ('Зеркало', 'MIRROR');

insert into
    model_color_surcharge (model_id, color_id, color_surcharge_value)
select
    m.model_id,
    c.color_id,
    case
        c.color_name
        when 'Санторини белый' then 100.00
        else 0.00
    end
from
    models m
    cross join colors c;

insert into model_glass_surcharge (model_id, glass_id, glass_surcharge_value)
values 
    ((select model_id from models where model_name = 'Х'), (select glass_id from glasses where glass_name = 'Нет'), 0.00),
    ((select model_id from models where model_name = 'Ф2А'), (select glass_id from glasses where glass_name = 'Нет'), 0.00),
    ((select model_id from models where model_name = '1Х'), (select glass_id from glasses where glass_name = 'Сатин'), 0.00),
    ((select model_id from models where model_name = '1Х'), (select glass_id from glasses where glass_name = 'Графит'), 100.00),
    ((select model_id from models where model_name = 'Ф8'), (select glass_id from glasses where glass_name = 'Сатин'), 0.00),
    ((select model_id from models where model_name = 'Ф8'), (select glass_id from glasses where glass_name = 'Графит'), 0.00),
    ((select model_id from models where model_name = '17ХО'), (select glass_id from glasses where glass_name = 'Зеркало'), 0.00);