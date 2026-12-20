package com.qinghe.mall.service;

import com.qinghe.mall.domain.Category;
import com.qinghe.mall.domain.Product;
import com.qinghe.mall.dto.Views;
import com.qinghe.mall.repo.CategoryRepository;
import com.qinghe.mall.repo.ProductRepository;
import com.qinghe.mall.support.BizException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class CatalogService {

    private final CategoryRepository categories;
    private final ProductRepository products;

    public CatalogService(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<Views.CategoryView> listCategories() {
        return categories.findByEnabledTrueOrderBySortOrderAscIdAsc().stream().map(Views.CategoryView::from).toList();
    }

    @Transactional(readOnly = true)
    public List<Views.ProductView> listProducts(Long categoryId, String keyword, Boolean featured) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return products.findOnSale().stream()
                .filter(p -> p.getCategory().isEnabled())
                .filter(p -> categoryId == null || p.getCategory().getId().equals(categoryId))
                .filter(p -> featured == null || !featured || p.isFeatured())
                .filter(p -> q.isEmpty()
                        || p.getName().toLowerCase(Locale.ROOT).contains(q)
                        || (p.getSubtitle() != null && p.getSubtitle().toLowerCase(Locale.ROOT).contains(q))
                        || p.getCategory().getName().toLowerCase(Locale.ROOT).contains(q))
                .map(Views.ProductView::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Views.ProductView getProduct(Long id) {
        Product product = products.findWithCategory(id)
                .orElseThrow(() -> new BizException(404, "商品不存在或已下架"));
        if (!product.isOnSale() || !product.getCategory().isEnabled()) {
            throw new BizException(404, "商品不存在或已下架");
        }
        return Views.ProductView.from(product);
    }

    public Category requireCategory(Long id) {
        return categories.findById(id).orElseThrow(() -> new BizException("分类不存在"));
    }
}
