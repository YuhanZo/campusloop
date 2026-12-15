# Screenshot evidence

Captured on 2026-12-15 with headless Chrome against a fresh stack (`compose down -v && compose up -d`), through the gateway, at 1280 × 900 (desktop) and 375 × 812 (mobile). All data is synthetic.

| # | Screenshot | Shows | Criteria |
|---|---|---|---|
| 01 | [Home, desktop](01-home-desktop.webp) | Navigation, hero, categories, new listings, footer | AC-01, AC-02 |
| 02 | [Home, mobile](02-home-mobile.webp) | Same page at 375 px wide | AC-01 |
| 03 | [Catalog, desktop](03-catalog-desktop.webp) | All 20 listings from the inventory API: name, price, stock, condition | AC-03 |
| 04 | [Catalog, mobile](04-catalog-mobile.webp) | Two-column grid at 375 px | AC-01, AC-03 |
| 05 | [Search by name](05-search-by-name.webp) | `guitar` returns one listing (API `?name=`) | AC-11 |
| 06 | [Category filter](06-category-filter.webp) | Gaming listings only | AC-03 |
| 07 | [Item detail](07-item-detail.webp) | Item by ID: price, condition, stock, seller, quantity selector | AC-03, AC-10 |
| 08 | [Sold-out item](08-item-sold-out.webp) | Stock 0: "Sold out", purchase disabled with a reason | AC-04 |
| 09 | [About Us](09-about-us.webp) | Mission, strategy, fictional leadership | AC-02 |
| 10 | [Contact Us](10-contact-us.webp) | Support channels and FAQ | AC-02 |
| 11 | [Added to bag](11-added-to-bag.webp) | 3 of 3 added; the page says all available units are in the bag | AC-04 |
| 12 | [Bag at stock limit](12-bag-at-stock-limit.webp) | Quantity controls; "+" disabled at stock; subtotal | AC-04 |
| 13 | [Customer step errors](13-checkout-customer-errors.webp) | Empty name and email: specific messages, form does not advance | AC-07 |
| 14 | [Shipping step errors](14-checkout-shipping-errors.webp) | Missing state, ZIP `123`: specific messages | AC-07 |
| 15 | [Payment step errors](15-checkout-payment-errors.webp) | Expired card `11/24`, CVV `12`: specific messages | AC-07 |
| 16 | [Review](16-checkout-review.webp) | Lines, quantities, line totals, order total, customer, address, card ending | AC-05 |
| 17 | [Confirmation](17-order-confirmation.webp) | Confirmation number from the API and the order summary | AC-06 |
| 18 | [Stock after the order](18-stock-after-order.webp) | The item just bought (3 of 3) is now sold out | AC-18 |
| 19 | [Insufficient stock](19-insufficient-stock.webp) | Last unit taken by another buyer during review: order rejected, item and available quantity listed with a fix | AC-08, AC-19 |
| 20 | [Item, mobile](20-item-mobile.webp) | Item detail at 375 px | AC-01 |
