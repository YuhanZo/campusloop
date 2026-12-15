-- CampusLoop seed data. All people and listings are fictional (synthetic data only).
-- cl-001 (stock 3) and cl-002 (stock 1) are the fixed items used by AC-18, AC-19, AC-19b and AC-20b.

INSERT INTO CATEGORY (ID, NAME) VALUES
('textbooks',           'Textbooks'),
('dorm-living',         'Dorm Living'),
('electronics',         'Electronics'),
('gaming',              'Gaming'),
('sneakers-streetwear', 'Sneakers & Streetwear'),
('fandom-merch',        'Fandom & Merch'),
('music',               'Music'),
('sports-outdoors',     'Sports & Outdoors');

INSERT INTO SELLER (ID, DISPLAY_NAME, MAJOR, CLASS_YEAR) VALUES
(1, 'Maya R.',   'Mechanical Engineering', 'Junior'),
(2, 'Jordan T.', 'Computer Science',       'Senior'),
(3, 'Priya S.',  'Biology',                'Sophomore'),
(4, 'Ethan L.',  'Music Performance',      'Senior'),
(5, 'Sofia M.',  'Fashion & Retail',       'Junior'),
(6, 'Daniel K.', 'Sport Management',       'Sophomore');

INSERT INTO ITEM (ID, NAME, DESCRIPTION, ITEM_CONDITION, PRICE, AVAILABLE_QUANTITY, IMAGE_URL, CATEGORY_ID, SELLER_ID) VALUES
('cl-001', 'TI-84 Plus Graphing Calculator', 'Three calculators left over from a tutoring program. All tested, with fresh batteries.', 'Good', 45.00, 3, '/images/items/cl-001.webp', 'textbooks', 1),
('cl-002', 'Organic Chemistry Model Kit', 'Complete molecular model kit, used for one semester. All pieces included.', 'Like New', 22.00, 1, '/images/items/cl-002.webp', 'textbooks', 3),
('cl-003', 'Gen-Ed Textbook Bundle', 'A stack of general-education textbooks from first year. Some highlighting; bindings are solid.', 'Fair', 15.00, 1, '/images/items/cl-003.webp', 'textbooks', 5),
('cl-004', 'Mini Fridge, 3.2 cu ft', 'Fits under a lofted bed. Cleaned and defrosted before move-out.', 'Good', 75.00, 1, '/images/items/cl-004.webp', 'dorm-living', 2),
('cl-005', 'LED Strip Lights, 16 ft', 'Color-changing strips with remote. Two unopened spare sets.', 'Like New', 12.00, 2, '/images/items/cl-005.webp', 'dorm-living', 5),
('cl-006', 'Twin XL Pillow-Top Mattress', 'Pillow-top mattress that fits standard dorm bed frames. Kept with a protector cover.', 'Good', 60.00, 0, '/images/items/cl-006.webp', 'dorm-living', 6),
('cl-007', 'Noise-Cancelling Headphones', 'Over-ear, about 30 hours of battery. Small scuff on the headband.', 'Good', 95.00, 1, '/images/items/cl-007.webp', 'electronics', 2),
('cl-008', '27-inch 1440p Monitor', 'Two years old, no dead pixels. Includes stand and HDMI cable.', 'Like New', 140.00, 1, '/images/items/cl-008.webp', 'electronics', 2),
('cl-009', 'Mechanical Keyboard, Brown Switches', 'Tenkeyless layout with white backlight. Keycaps recently cleaned.', 'Good', 38.00, 1, '/images/items/cl-009.webp', 'electronics', 1),
('cl-010', 'Handheld Game Console, OLED', 'Comes with dock, charger and a protective case.', 'Good', 210.00, 1, '/images/items/cl-010.webp', 'gaming', 6),
('cl-011', 'Wireless Game Controller', 'Two spare controllers; both hold a full charge.', 'Like New', 40.00, 2, '/images/items/cl-011.webp', 'gaming', 4),
('cl-012', 'Strategy Board Game', 'Played a handful of times at dorm game nights. All pieces counted.', 'Good', 25.00, 1, '/images/items/cl-012.webp', 'gaming', 3),
('cl-013', 'Retro High-Top Sneakers, Size 10', 'Worn a few times, soles in great shape. Original box included.', 'Good', 60.00, 1, '/images/items/cl-013.webp', 'sneakers-streetwear', 5),
('cl-014', 'Plain White Crewneck, Size L', 'Soft fleece inside, relaxed fit. Washed and folded.', 'Good', 18.00, 1, '/images/items/cl-014.webp', 'sneakers-streetwear', 5),
('cl-015', 'Chibi Figurine', 'Small chibi-style figurine, displayed on a desk shelf and never played with.', 'Like New', 15.00, 1, '/images/items/cl-015.webp', 'fandom-merch', 4),
('cl-016', 'Concert Glow Sticks, Pack of 5', 'Unopened glow sticks left over from a concert trip. Snap to light.', 'New', 5.00, 1, '/images/items/cl-016.webp', 'fandom-merch', 3),
('cl-017', 'Vinyl LP Record', 'An indie city-pop LP that plays cleanly. The sleeve shows light wear.', 'Good', 12.00, 1, '/images/items/cl-017.webp', 'music', 4),
('cl-018', 'Acoustic Guitar with Gig Bag', 'Full-size guitar with new strings and a padded gig bag.', 'Good', 110.00, 1, '/images/items/cl-018.webp', 'music', 4),
('cl-019', 'Commuter Bike, 54 cm Frame', 'Seven-speed bike with lights and a lock. Some rust on the chain guard.', 'Fair', 120.00, 1, '/images/items/cl-019.webp', 'sports-outdoors', 6),
('cl-020', 'Yoga Mat and Block Set', 'Four sets from a club that wound down; mats wiped and dried.', 'Like New', 15.00, 4, '/images/items/cl-020.webp', 'sports-outdoors', 1);
