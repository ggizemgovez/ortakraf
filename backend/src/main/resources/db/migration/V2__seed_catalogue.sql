-- T-00.5 Seed data: Efeler Municipality, 2 branches, 5 categories, 20 items.
-- Employees are created at start-up by DevDataSeeder (their password must be hashed with BCrypt).

insert into municipality (id, name, city) values (1, 'Efeler Belediyesi', 'Aydın');

insert into branch (id, name, address, district, opening_hours, municipality_id) values
    (1, 'Zafer Mahallesi Muhtarlığı', 'Zafer Mah. 1923 Sk. No:4', 'Efeler', 'Tue, Sat 10:00–18:00', 1),
    (2, 'Efeler Kültür Merkezi',      'Cumhuriyet Mah. Adnan Menderes Blv. No:12', 'Efeler', 'Mon–Fri 09:00–19:00', 1);

insert into category (id, name) values
    (1, 'Tools'),
    (2, 'Camping'),
    (3, 'Kitchen'),
    (4, 'Garden'),
    (5, 'Sports & Leisure');

insert into item (name, description, item_condition, deposit_amount, status, branch_id, category_id) values
    -- Branch 1: Zafer Mahallesi Muhtarlığı
    ('Bosch Drill',            'Cordless drill with two batteries and a bit set.', 'GOOD', 400.00, 'AVAILABLE', 1, 1),
    ('Hammer Set',             'Claw hammer and rubber mallet.',                    'GOOD',  50.00, 'AVAILABLE', 1, 1),
    ('Ladder (3 m)',           'Aluminium step ladder, 3 metres.',                  'GOOD', 250.00, 'AVAILABLE', 1, 1),
    ('Stud Finder',            'Electronic wall scanner.',                          'NEW',  100.00, 'AVAILABLE', 1, 1),
    ('Camping Tent (4 people)','Dome tent with rain cover.',                        'GOOD', 600.00, 'AVAILABLE', 1, 2),
    ('Sleeping Bag',           'Three-season sleeping bag.',                        'FAIR', 150.00, 'ON_LOAN',   1, 2),
    ('Camping Stove',          'Gas stove with one burner.',                        'GOOD', 200.00, 'AVAILABLE', 1, 2),
    ('Stand Mixer',            'Kitchen stand mixer, 5 litre bowl.',                'GOOD', 500.00, 'AVAILABLE', 1, 3),
    ('Pasta Machine',          'Manual pasta roller.',                              'NEW',  150.00, 'AVAILABLE', 1, 3),
    ('Lawn Mower',             'Electric lawn mower, 1400 W.',                      'FAIR', 700.00, 'AVAILABLE', 1, 4),
    ('Pruning Shears',         'Bypass pruning shears.',                            'GOOD',  60.00, 'AVAILABLE', 1, 4),
    ('Badminton Set',          'Four rackets, net and shuttlecocks.',               'WORN',  80.00, 'AVAILABLE', 1, 5),
    -- Branch 2: Efeler Kültür Merkezi
    ('Makita Drill',           'Corded hammer drill.',                              'GOOD', 350.00, 'AVAILABLE', 2, 1),
    ('Circular Saw',           'Circular saw with guide rail.',                     'GOOD', 600.00, 'ON_LOAN',   2, 1),
    ('Camping Chairs (2)',     'Two folding chairs.',                               'GOOD', 120.00, 'AVAILABLE', 2, 2),
    ('Picnic Cooler',          'Cool box, 30 litres.',                              'FAIR',  90.00, 'AVAILABLE', 2, 2),
    ('Sewing Machine',         'Singer sewing machine with pedal.',                 'GOOD', 450.00, 'AVAILABLE', 2, 3),
    ('Food Dehydrator',        'Five-tray dehydrator.',                             'NEW',  300.00, 'AVAILABLE', 2, 3),
    ('Garden Hose (25 m)',     'Hose with spray nozzle.',                           'GOOD',  70.00, 'AVAILABLE', 2, 4),
    ('Table Tennis Set',       'Two paddles, net and balls.',                       'GOOD',  60.00, 'RETIRED',   2, 5);

-- Identity columns: continue after the explicit ids used above
alter table municipality alter column id restart with 2;
alter table branch       alter column id restart with 3;
alter table category     alter column id restart with 6;
