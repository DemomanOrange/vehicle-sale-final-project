INSERT INTO dealer (name, city, phone) VALUES ('Bishkek Auto Center', 'Bishkek', '+996 555 111 222');
INSERT INTO dealer (name, city, phone) VALUES ('Ala-Too Motors', 'Bishkek', '+996 700 333 444');
INSERT INTO dealer (name, city, phone) VALUES ('Osh Drive', 'Osh', '+996 500 555 666');

INSERT INTO feature (name) VALUES ('AWD');
INSERT INTO feature (name) VALUES ('Leather Interior');
INSERT INTO feature (name) VALUES ('Sunroof');
INSERT INTO feature (name) VALUES ('Apple CarPlay');
INSERT INTO feature (name) VALUES ('Heated Seats');

INSERT INTO vehicle (brand, model, production_year, price, status, dealer_id) VALUES ('Toyota', 'Camry', 2020, 18500.0, 'AVAILABLE', 1);
INSERT INTO vehicle (brand, model, production_year, price, status, dealer_id) VALUES ('BMW', 'X5', 2019, 35000.0, 'RESERVED', 2);
INSERT INTO vehicle (brand, model, production_year, price, status, dealer_id) VALUES ('Honda', 'Civic', 2021, 21000.0, 'SOLD', 1);
INSERT INTO vehicle (brand, model, production_year, price, status, dealer_id) VALUES ('Mercedes-Benz', 'E-Class', 2022, 42000.0, 'AVAILABLE', 2);
INSERT INTO vehicle (brand, model, production_year, price, status, dealer_id) VALUES ('Hyundai', 'Tucson', 2023, 27500.0, 'AVAILABLE', 3);

INSERT INTO vehicle_feature (vehicle_id, feature_id) VALUES (1, 2), (1, 4);
INSERT INTO vehicle_feature (vehicle_id, feature_id) VALUES (2, 1), (2, 2), (2, 3);
INSERT INTO vehicle_feature (vehicle_id, feature_id) VALUES (3, 4), (3, 5);
INSERT INTO vehicle_feature (vehicle_id, feature_id) VALUES (4, 1), (4, 2), (4, 3), (4, 4), (4, 5);
INSERT INTO vehicle_feature (vehicle_id, feature_id) VALUES (5, 1), (5, 4), (5, 5);

INSERT INTO customer_order (vehicle_id, customer_name, customer_phone, order_type, status)
VALUES (2, 'Aibek Turgunov', '+996 555 888 999', 'RESERVE', 'PENDING');
