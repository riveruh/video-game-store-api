package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceTest
{
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final ProductService productService = new ProductService(productRepository);

    @Test
    void searchWithoutFiltersIncludesFeaturedAndNonFeaturedProducts()
    {
        Product godOfWar = new Product();
        godOfWar.setName("God of War");
        godOfWar.setFeatured(true);

        Product haloInfinite = new Product();
        haloInfinite.setName("Halo Infinite");
        haloInfinite.setFeatured(false);

        when(productRepository.findAll()).thenReturn(List.of(godOfWar, haloInfinite));

        List<Product> results = productService.search(null, null, null, null);

        assertEquals(2, results.size());
        assertTrue(results.contains(godOfWar));
        assertTrue(results.contains(haloInfinite));
    }

    @Test
    void updateSavesTheRequestedStockOnTheExistingProduct()
    {
        Product existing = new Product();
        existing.setProductId(1);
        existing.setStock(50);

        Product request = new Product();
        request.setStock(100);

        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        Product updated = productService.update(1, request);

        verify(productRepository).save(existing);
        assertEquals(1, updated.getProductId());
        assertEquals(100, updated.getStock());
    }
}