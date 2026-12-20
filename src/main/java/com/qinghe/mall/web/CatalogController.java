package com.qinghe.mall.web;

import com.qinghe.mall.dto.Views;
import com.qinghe.mall.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    public List<Views.CategoryView> categories() {
        return catalogService.listCategories();
    }

    @GetMapping("/products")
    public List<Views.ProductView> products(@RequestParam(required = false) Long categoryId,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Boolean featured) {
        return catalogService.listProducts(categoryId, keyword, featured);
    }

    @GetMapping("/products/{id}")
    public Views.ProductView product(@PathVariable Long id) {
        return catalogService.getProduct(id);
    }
}
