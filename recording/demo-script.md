# CampusLoop demo: narration script

Video: `campusloop-demo.mp4` (5:17, 1280×720) with a voice-over narration. The times below are when each part starts.

What the exam asks the demo to show: the storefront (3), a successful order (5), an insufficient-stock rejection (7), and persistent database changes (4, 6, 8).

## 1. Introduction

- **0:00**: CampusLoop: students buy and sell used items to each other. This demo shows the storefront, a successful order, an insufficient-stock rejection, and the database changes.

## 2. Architecture

- **0:14**: Three tiers in containers: a React storefront behind an nginx gateway, two Spring Boot microservices (inventory and orders) and MySQL. One command starts everything.

## 3. Storefront tour

- **0:33**: The home page: categories follow what students trade, and new listings come from the inventory API.
- **0:44**: Every listing shows a condition grade, the student seller, the stock and the price.
- **0:53**: The catalog lists all 20 items from the database: name, price and available quantity.
- **1:05**: Search by name calls the inventory API with ?name=.
- **1:13**: Filtering by category.
- **1:20**: About Us: mission, strategy and a fictional leadership team.
- **1:31**: Contact Us: support channels and frequently asked questions.

## 4. Database before the order

- **1:38**: Before ordering, a live query: cl-001 has 3 in stock, cl-020 has 4, and the order tables are empty.

## 5. A successful order

- **1:51**: Item detail by ID: condition, stock and the student seller.
- **2:00**: The quantity stops at the available stock.
- **2:04**: Two calculators added to the bag.
- **2:14**: The bag: change quantities or remove items. The subtotal updates.
- **2:24**: Inputs are validated with clear, field-level messages.
- **2:33**: Only synthetic data: the sample buttons fill a made-up customer.
- **2:45**: A ZIP code of 123 is rejected with an understandable error.
- **2:54**: Payment is simulated with the test card 4111 1111 1111 1111. Card numbers and CVVs are never stored.
- **3:05**: The review shows every line, the quantities and the order total before submitting.
- **3:15**: Order confirmed. The confirmation number comes from the order service.

## 6. Database after the order

- **3:27**: After the order: the order, its two lines and the address are saved in one transaction, with a mock payment reference and no card data. Stock went from 3 to 1 and from 4 to 3.

## 7. Insufficient stock

- **3:45**: Now the insufficient-stock case. This chemistry kit has exactly one unit left.
- **4:01**: While this buyer is on the review step, another student buys the last unit.
- **4:07**: Another student (Riley) just bought the last chemistry kit through the API.
- **4:13**: The order is rejected: the stock check runs again inside the transaction. Nothing is charged or saved, and the page names the item and how many are left.

## 8. Database after the rejection

- **4:28**: The database confirms it: only Riley's order was added. The rejected order wrote nothing, and stock stopped at 0: no partial updates.

## 9. Evidence and close

- **4:44**: Everything is backed by evidence in the repository: 83 automated tests, integration checks with database state, and 40 review findings, each fixed and verified. Thank you.
