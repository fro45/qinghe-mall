package com.qinghe.mall.service;

import com.qinghe.mall.domain.Category;
import com.qinghe.mall.domain.Coupon;
import com.qinghe.mall.domain.OrderStatus;
import com.qinghe.mall.domain.Product;
import com.qinghe.mall.domain.Role;
import com.qinghe.mall.dto.Requests;
import com.qinghe.mall.dto.Views;
import com.qinghe.mall.repo.CategoryRepository;
import com.qinghe.mall.repo.CouponRepository;
import com.qinghe.mall.repo.MallOrderRepository;
import com.qinghe.mall.repo.ProductRepository;
import com.qinghe.mall.repo.UserAccountRepository;
import com.qinghe.mall.support.BizException;
import com.qinghe.mall.support.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private static final int LOW_STOCK = 8;

    private final AuthService authService;
    private final MallOrderRepository orders;
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final CouponRepository coupons;
    private final UserAccountRepository users;

    public AdminService(AuthService authService, MallOrderRepository orders, ProductRepository products,
                        CategoryRepository categories, CouponRepository coupons, UserAccountRepository users) {
        this.authService = authService;
        this.orders = orders;
        this.products = products;
        this.categories = categories;
        this.coupons = coupons;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public Views.DashboardView dashboard() {
        authService.requireAdmin();
        LocalDateTime start = LocalDate.now().atStartOfDay();
        List<Product> lowStock = products.findByOnSaleTrueAndStockLessThanEqualOrderByStockAsc(LOW_STOCK);
        List<Views.ProductView> views = lowStock.stream()
                .map(p -> products.findWithCategory(p.getId()).orElse(p))
                .map(Views.ProductView::from)
                .toList();
        return new Views.DashboardView(
                orders.countByCreatedAtGreaterThanEqual(start),
                Money.of(orders.sumPaidSince(start)),
                orders.countByStatus(OrderStatus.PAID),
                views.size(),
                views
        );
    }

    @Transactional(readOnly = true)
    public List<Views.ProductView> products() {
        authService.requireAdmin();
        return products.findAllWithCategory().stream().map(Views.ProductView::from).toList();
    }

    @Transactional
    public Views.ProductView saveProduct(Long id, Requests.ProductSaveRequest request) {
        authService.requireAdmin();
        Category category = categories.findById(request.categoryId())
                .orElseThrow(() -> new BizException("分类不存在"));
        Product product = id == null ? new Product() : products.findWithCategory(id)
                .orElseThrow(() -> new BizException("商品不存在"));
        if (id == null) {
            product.setCreatedAt(LocalDateTime.now());
        }
        product.setCategory(category);
        product.setName(request.name().trim());
        product.setSubtitle(blankToNull(request.subtitle()));
        product.setPrice(Money.of(request.price()));
        product.setOriginalPrice(request.originalPrice() == null ? null : Money.of(request.originalPrice()));
        product.setStock(request.stock());
        product.setSpec(blankToNull(request.spec()));
        product.setDescription(blankToNull(request.description()));
        product.setCoverTone(request.coverTone() == null || request.coverTone().isBlank() ? "#2f6b50" : request.coverTone());
        product.setFeatured(Boolean.TRUE.equals(request.featured()));
        product.setOnSale(request.onSale() == null || request.onSale());
        products.save(product);
        return Views.ProductView.from(products.findWithCategory(product.getId()).orElse(product));
    }

    @Transactional
    public Views.ProductView toggleSale(Long id, boolean onSale) {
        authService.requireAdmin();
        Product product = products.findWithCategory(id).orElseThrow(() -> new BizException("商品不存在"));
        product.setOnSale(onSale);
        products.save(product);
        return Views.ProductView.from(product);
    }

    @Transactional
    public Views.ProductView updateStock(Long id, int stock) {
        authService.requireAdmin();
        if (stock < 0) {
            throw new BizException("库存不能为负数");
        }
        Product product = products.findWithCategory(id).orElseThrow(() -> new BizException("商品不存在"));
        product.setStock(stock);
        products.save(product);
        return Views.ProductView.from(product);
    }

    @Transactional(readOnly = true)
    public List<Views.OrderView> orders(String status) {
        authService.requireAdmin();
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return orders.findAllDetail().stream().map(Views.OrderView::from).toList();
        }
        OrderStatus parsed;
        try {
            parsed = OrderStatus.valueOf(status);
        } catch (IllegalArgumentException ex) {
            throw new BizException("订单状态不正确");
        }
        return orders.findByStatusDetail(parsed).stream().map(Views.OrderView::from).toList();
    }

    @Transactional(readOnly = true)
    public List<Views.UserView> members() {
        authService.requireAdmin();
        return users.findByRoleOrderByCreatedAtDesc(Role.CUSTOMER).stream().map(Views.UserView::from).toList();
    }

    @Transactional(readOnly = true)
    public List<Views.CategoryView> categories() {
        authService.requireAdmin();
        return categories.findAllByOrderBySortOrderAscIdAsc().stream().map(Views.CategoryView::from).toList();
    }

    @Transactional
    public Views.CategoryView saveCategory(Long id, Requests.CategorySaveRequest request) {
        authService.requireAdmin();
        String name = request.name().trim();
        Category category;
        if (id == null) {
            if (categories.findByName(name).isPresent()) {
                throw new BizException("分类名称已存在");
            }
            category = new Category();
        } else {
            category = categories.findById(id).orElseThrow(() -> new BizException("分类不存在"));
            if (categories.existsByNameAndIdNot(name, id)) {
                throw new BizException("分类名称已存在");
            }
        }
        category.setName(name);
        category.setSlogan(blankToNull(request.slogan()));
        category.setSortOrder(request.sortOrder() == null ? 99 : request.sortOrder());
        category.setEnabled(request.enabled() == null || request.enabled());
        categories.save(category);
        return Views.CategoryView.from(category);
    }

    @Transactional(readOnly = true)
    public List<Views.CouponView> coupons() {
        authService.requireAdmin();
        return coupons.findAllByOrderByIdDesc().stream()
                .map(coupon -> Views.CouponView.from(coupon, coupon.isEnabled()))
                .toList();
    }

    @Transactional
    public Views.CouponView saveCoupon(Requests.CouponSaveRequest request) {
        authService.requireAdmin();
        if (request.discountAmount().compareTo(request.minAmount()) >= 0) {
            throw new BizException("减免金额需小于使用门槛");
        }
        Coupon coupon = new Coupon();
        coupon.setName(request.name().trim());
        coupon.setMinAmount(Money.of(request.minAmount()));
        coupon.setDiscountAmount(Money.of(request.discountAmount()));
        coupon.setEnabled(request.enabled() == null || request.enabled());
        coupons.save(coupon);
        return Views.CouponView.from(coupon, coupon.isEnabled());
    }

    @Transactional
    public Views.CouponView toggleCoupon(Long id, boolean enabled) {
        authService.requireAdmin();
        Coupon coupon = coupons.findById(id).orElseThrow(() -> new BizException("优惠券不存在"));
        coupon.setEnabled(enabled);
        coupons.save(coupon);
        return Views.CouponView.from(coupon, coupon.isEnabled());
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
