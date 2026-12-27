# Video Game Store API

For my final Java capstone, I worked on the backend of a video game store using Java, Spring Boot, and MySQL. The storefront was already built. My job was to get category management working and fix two bugs that affected which products shoppers could find and how the store kept track of stock.

## Phase 1 — Managing categories

Shoppers can browse the categories, look up a category by ID, and see the products in it. Admins can also create, update, and delete categories.

I tested those permissions in Insomnia. When I tried to update a category as a regular user, the API returned `403 Forbidden`. When I made the same request as an admin, it saved the change. I then looked up the category again to confirm the new name and description were there.

## Phase 2 — Fixing product search and stock updates

**Product search.** My first search returned only 23 products. Every single one had `featured` set to `true`. I knew something was missing because Halo Infinite showed up when I browsed its category, but disappeared when I searched the whole store. I traced that back to an extra filter in `ProductService`. After removing it, the same search returned all 62 products. Shoppers can still narrow the results by category, price, or subcategory.

**Stock updates.** This bug was easy to miss because the API returned `200 OK`. I sent an update asking for 100 units, but the response still showed the old quantity of 50. The update method copied the price, name, and other fields onto the existing product but skipped stock.

The fix was one line in `ProductService.update()`:

```java
existing.setStock(product.getStock());
```

That line copies the requested quantity onto the product before the repository saves it. To check the fix, I sent the update again and made a separate GET request. This time the API returned 100 units, and the catalog still had 62 products.

## Testing

- **Insomnia:** All 69 checks passed across setup, Phase 1, and Phase 2.
- **Java:** All 3 tests passed. One checks the product repository. The other two cover the bugs I fixed so a future change can catch either problem if it comes back.

Run the Java tests from the project folder in Windows PowerShell:

```powershell
.\mvnw.cmd test
```

![Insomnia Runner showing all 69 checks passing](screenshots/insomnia-phases-0-2.png)
