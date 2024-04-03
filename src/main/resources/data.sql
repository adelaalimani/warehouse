INSERT INTO _order (order_number, submitted_date, deadline_date, status,
                    reason, user_id)
VALUES
    ('994dd26d-2f45-44ad-b851-36944e33f997', '2024-03-20', '2024-04-05', 'APPROVED' , NULL, 3),
    ('08dd1b5a-2372-4071-8a9d-c44481f4f4cd','2024-03-26', '2024-04-10', 'APPROVED', NULL, 3),
    ('4c15d878-d45f-4e50-b70b-93c1b905e578','2024-03-30', '2024-04-29', 'DECLINED', 'missing from the warehouse', 3);
INSERT INTO inventory_item (id,name, quantity, unit_price, package_volume)
VALUES
    (1,'kemishe', 100, 10.5, 209.0),
    (2,'atlete', 500, 15.0, 2555.0),
    (3, 'cizme', 200, 8.0, 1855.0),
    (4,'bluze',300, 30.0, 3550),
    (5,'pallto', 400, 100.0, 4550.0);
INSERT INTO order_item(requested_quantity, inventory_item_id, order_id)
VALUES (15, 1, '994dd26d-2f45-44ad-b851-36944e33f997'),
       (30, 2, '994dd26d-2f45-44ad-b851-36944e33f997'),
       (45, 4, '994dd26d-2f45-44ad-b851-36944e33f997'),
       (57, 5, '08dd1b5a-2372-4071-8a9d-c44481f4f4cd'),
       (100, 4,'08dd1b5a-2372-4071-8a9d-c44481f4f4cd');
INSERT INTO truck(container_volume, chassis_number, license_plate)
VALUES (5000.0, '638277', '99921'),
       (7800.0, '6382jiJI7', 'IO99921'),
       (8900.0, 'HQ1233', '667JJOP');


