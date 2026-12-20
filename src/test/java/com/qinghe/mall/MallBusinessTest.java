package com.qinghe.mall;

import com.qinghe.mall.domain.Category;
import com.qinghe.mall.domain.Coupon;
import com.qinghe.mall.domain.OrderStatus;
import com.qinghe.mall.domain.Product;
import com.qinghe.mall.domain.Role;
import com.qinghe.mall.domain.UserAccount;
import com.qinghe.mall.dto.Requests;
import com.qinghe.mall.dto.Views;
import com.qinghe.mall.repo.CategoryRepository;
import com.qinghe.mall.repo.CouponRepository;
import com.qinghe.mall.repo.ProductRepository;
import com.qinghe.mall.repo.UserAccountRepository;
import com.qinghe.mall.service.CartService;
import com.qinghe.mall.service.OrderService;
import com.qinghe.mall.support.BizException;
import com.qinghe.mall.support.Money;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class MallBusinessTest {

    @Autowired
    private UserAccountRepository users;
    @Autowired
    private CategoryRepository categories;
    @Autowired
    private ProductRepository products;
    @Autowired
    private CouponRepository coupons;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private CartService cartService;
    @Autowired
    private OrderService orderService;

    private UserAccount customer;
    private Product cheap;
    private Product pricey;
    private Coupon thresholdCoupon;

    @BeforeEach
    void setUp() {
        customer = new UserAccount();
        customer.setAccount("13900009999");
        customer.setPhone("13900009999");
        customer.setNickname("测试顾客");
        customer.setPasswordHash(passwordEncoder.encode("Mall@2026"));
        customer.setRole(Role.CUSTOMER);
        customer.setCreatedAt(LocalDateTime.now());
        users.save(customer);
        login(customer);

        Category category = categories.findAll().get(0);
        cheap = newProduct(category, "测试青菜", "20.00", 10);
        pricey = newProduct(category, "测试大米", "80.00", 6);

        thresholdCoupon = new Coupon();
        thresholdCoupon.setName("测试满50减8");
        thresholdCoupon.setMinAmount(Money.of("50.00"));
        thresholdCoupon.setDiscountAmount(Money.of("8.00"));
        thresholdCoupon.setEnabled(true);
        coupons.save(thresholdCoupon);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void orderAmountEqualsGoodsMinusCouponPlusFreight() {
        cartService.add(cheap.getId(), 3);
        Views.OrderView order = orderService.checkout(checkout(thresholdCoupon.getId()));

        BigDecimal goods = Money.of("60.00");
        BigDecimal discount = Money.of("8.00");
        BigDecimal freight = Money.freightFor(goods);
        BigDecimal expected = Money.of(goods.subtract(discount).add(freight));

        assertEquals(0, goods.compareTo(order.goodsAmount()));
        assertEquals(0, discount.compareTo(order.discountAmount()));
        assertEquals(0, freight.compareTo(order.freightAmount()));
        assertEquals(0, expected.compareTo(order.payAmount()));
        assertEquals(0, new BigDecimal("8.00").compareTo(order.freightAmount()));
        assertEquals(0, new BigDecimal("60.00").compareTo(order.payAmount()));
    }

    @Test
    void freeShippingWhenGoodsReachNinetyNine() {
        cartService.add(pricey.getId(), 2);
        Views.OrderView order = orderService.checkout(checkout(null));
        assertEquals(0, Money.of("160.00").compareTo(order.goodsAmount()));
        assertEquals(0, Money.ZERO.compareTo(order.freightAmount()));
        assertEquals(0, Money.of("160.00").compareTo(order.payAmount()));
    }

    @Test
    void cannotCheckoutWhenStockInsufficient() {
        cheap.setStock(1);
        products.save(cheap);
        BizException ex = assertThrows(BizException.class, () -> cartService.add(cheap.getId(), 2));
        assertTrue(ex.getMessage().contains("库存不足"));
    }

    @Test
    void cancelPendingOrderRestoresStock() {
        cartService.add(cheap.getId(), 3);
        Views.OrderView order = orderService.checkout(checkout(null));
        assertEquals(7, products.findById(cheap.getId()).orElseThrow().getStock());

        Views.OrderView cancelled = orderService.cancel(order.id());
        assertEquals(OrderStatus.CANCELLED.name(), cancelled.status());
        assertEquals(10, products.findById(cheap.getId()).orElseThrow().getStock());
    }

    @Test
    void shippedOrderCannotBeCancelled() {
        cartService.add(pricey.getId(), 1);
        Views.OrderView order = orderService.checkout(checkout(null));
        orderService.pay(order.id());

        UserAccount admin = users.findByAccount("admin").orElseThrow();
        login(admin);
        orderService.ship(order.id(), new Requests.ShipRequest("顺丰速运", "SF000111"));

        login(customer);
        BizException ex = assertThrows(BizException.class, () -> orderService.cancel(order.id()));
        assertTrue(ex.getMessage().contains("已发货") || ex.getMessage().contains("不能取消"));
    }

    @Test
    void couponCannotBeUsedBelowThreshold() {
        cartService.add(cheap.getId(), 1);
        BizException ex = assertThrows(BizException.class, () -> orderService.checkout(checkout(thresholdCoupon.getId())));
        assertTrue(ex.getMessage().contains("门槛"));
    }

    @Test
    void passwordsAreHashed() {
        UserAccount demo = users.findByAccount("13800001001").orElseThrow();
        assertTrue(demo.getPasswordHash().startsWith("$2"));
        assertTrue(passwordEncoder.matches("Mall@2026", demo.getPasswordHash()));
        UserAccount admin = users.findByAccount("admin").orElseThrow();
        assertTrue(passwordEncoder.matches("Admin@2026", admin.getPasswordHash()));
        assertEquals(Role.ADMIN, admin.getRole());
    }

    private Requests.CheckoutRequest checkout(Long couponId) {
        return new Requests.CheckoutRequest("测试顾客", "13900009999", "浙江省杭州市余杭区仓前街道向往街 9 号", couponId);
    }

    private Product newProduct(Category category, String name, String price, int stock) {
        Product product = new Product();
        product.setCategory(category);
        product.setName(name + "-" + System.nanoTime());
        product.setSubtitle("测试商品");
        product.setPrice(Money.of(price));
        product.setStock(stock);
        product.setSpec("测试规格");
        product.setDescription("用于自动化测试");
        product.setCoverTone("#2f6b50");
        product.setFeatured(false);
        product.setOnSale(true);
        product.setCreatedAt(LocalDateTime.now());
        return products.save(product);
    }

    private void login(UserAccount account) {
        User principal = (User) User.withUsername(account.getAccount())
                .password(account.getPasswordHash())
                .roles(account.getRole().name())
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }
}
