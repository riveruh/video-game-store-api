# Video Game Store API

For my final Java capstone, I worked on the backend of a video game store using Java, Spring Boot, and MySQL. The starter project already had a storefront. I completed Phases 1 and 2 by adding category management and fixing two bugs: some products were missing from search results, and stock updates weren't being saved.

## Phase 1 — Managing categories

Shoppers can browse the store's categories, look up a category by ID, and see which products belong to it. Admins can also create, update, and delete categories.

I tested the permissions in Insomnia by trying to update the same category with two different accounts. The regular user received `403 Forbidden`. When I signed in as an admin, the update went through. I then looked up the category by ID to confirm that the new name and description had been saved.

## Phase 2 — Fixing product search and stock updates

### Product search

My first search returned only 23 products, and every one of them had `featured` set to `true`. Halo Infinite helped me figure out what was happening. I could see it when I browsed Console Games, but it disappeared when I searched the full store.

I traced the issue to an extra filter in `ProductService.search()` that dropped every non-featured product. After I removed it, the same search returned all 62 products. Shoppers can still narrow the results by category, minimum price, maximum price, or subcategory.

The screenshot below shows one example. With the price range set to $80–$90, both Mario Kart World and the HyperX Cloud II Headset matched. Selecting **Gaming Accessories** narrowed the results to just the headset. It's a non-featured product that used to be missing from search.


<img width="931" height="648" alt="storefront-search png" src="https://github.com/user-attachments/assets/aed490b3-04b2-4e3e-a01c-429063987705" />

### Stock updates

This bug was easy to miss because the API returned `200 OK`. I tried changing a product's stock from 50 to 100. Its name and price updated, but the response still showed 50 units.

The update method was already finding the correct product. It just needed to copy the requested stock onto that product before saving it:

```java
existing.setStock(product.getStock());
```

After adding that line, I sent the update again and made a separate GET request. This time the API read back 100 units. I also checked the catalog count before and after the update. It stayed at 62, confirming that the existing product had been updated.

## Testing

- **Insomnia:** All 69 checks passed in one run covering setup, Phase 1, and Phase 2.
- **Java:** All three tests passed. The starter test checks that the repository finds a product by ID and returns its stored price. I added two service tests: one checks that search includes both featured and non-featured products, and the other checks that an update saves the requested stock on the existing product.

![Insomnia Runner showing all 69 checks passing](screenshots/insomnia-phases-0-2.png)

To run the Java tests, open PowerShell in the project folder and run:

```powershell
.\mvnw.cmd test
```
