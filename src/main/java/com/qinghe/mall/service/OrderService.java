package com.qinghe.mall.service;

import com.qinghe.mall.domain.CartItem;
import com.qinghe.mall.domain.Coupon;
import com.qinghe.mall.domain.CouponUsage;
import com.qinghe.mall.domain.MallOrder;
import com.qinghe.mall.domain.OrderItem;
import com.qinghe.mall.domain.OrderStatus;
import com.qinghe.mall.domain.Product;
import com.qinghe.mall.domain.UserAccount;
import com.qinghe.mall.dto.Requests;
import com.qinghe.mall.dto.Views;
import com.qinghe.mall.repo.CartItemRepository;
import com.qinghe.mall.repo.CouponRepository;
import com.qinghe.mall.repo.CouponUsageRepository;
import com.qinghe.mall.repo.MallOrderRepository;
import com.qinghe.mall.repo.ProductRepository;
import com.qinghe.mall.support.BizException;
import com.qinghe.mall.support.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private final AuthService authService;
    private final CartItemRepository cartItems;
    private final ProductRepository products;
    private final CouponRepository coupons;
    private final CouponUsageRepository couponUsages;
    private final MallOrderRepository orders;

    public OrderService(AuthService authService, CartItemRepository cartItems, ProductRepository products,
                        CouponRepository coupons, CouponUsageRepository couponUsages, MallOrderRepository orders) {
        this.authService = authService;
        this.cartItems = cartItems;
        this.products = products;
        this.coupons = coupons;
        this.couponUsages = couponUsages;
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public Views.CheckoutPreview preview(Long couponId) {
        UserAccount user = authService.requireUser();
        List<CartItem> lines = requireCart(user.getId());
        BigDecimal goodsAmount = goodsAmount(lines);
        Coupon coupon = resolveCoupon(user, couponId, goodsAmount, false);
        BigDecimal discount = coupon == null ? Money.ZERO : Money.of(coupon.getDiscountAmount());
        if (discount.compareTo(goodsAmount) > 0) {
            discount = goodsAmount;
        }
        BigDecimal freight = Money.freightFor(goodsAmount);
        BigDecimal pay = Money.of(goodsAmount.subtract(discount).add(freight));
        List<Views.CouponView> couponViews = availableCoupons(user, goodsAmount);
        return new Views.CheckoutPreview(
                lines.stream().map(Views.CartLineView::from).toList(),
                goodsAmount,
                discount,
                freight,
                pay,
                coupon == null ? null : coupon.getId(),
                coupon == null ? null : coupon.getName(),
                couponViews
        );
    }

    @Transactional
    public Views.OrderView checkout(Requests.CheckoutRequest request) {
        UserAccount user = authService.requireUser();
        List<CartItem> lines = requireCart(user.getId());
        List<Product> locked = new ArrayList<>();
        for (CartItem line : lines) {
            Product product = products.findByIdForUpdate(line.getProduct().getId())
                    .orElseThrow(() -> new BizException("商品不存在"));
            if (!product.isOnSale()) {
                throw new BizException("「" + product.getName() + "」已下架，请返回购物车调整");
            }
            if (line.getQuantity() > product.getStock()) {
                throw new BizException("「" + product.getName() + "」库存不足，当前仅剩 " + product.getStock() + " 件");
            }
            locked.add(product);
        }

        BigDecimal goodsAmount = Money.ZERO;
        for (int i = 0; i < lines.size(); i++) {
            goodsAmount = goodsAmount.add(Money.multiply(locked.get(i).getPrice(), lines.get(i).getQuantity()));
        }
        goodsAmount = Money.of(goodsAmount);

        Coupon coupon = resolveCoupon(user, request.couponId(), goodsAmount, true);
        BigDecimal discount = coupon == null ? Money.ZERO : Money.of(coupon.getDiscountAmount());
        if (discount.compareTo(goodsAmount) > 0) {
            discount = goodsAmount;
        }
        BigDecimal freight = Money.freightFor(goodsAmount);
        BigDecimal payAmount = Money.of(goodsAmount.subtract(discount).add(freight));

        MallOrder order = new MallOrder();
        order.setOrderNo(nextOrderNo());
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING_PAY);
        order.setReceiverName(request.receiverName().trim());
        order.setReceiverPhone(request.receiverPhone().trim());
        order.setReceiverAddress(request.receiverAddress().trim());
        order.setGoodsAmount(goodsAmount);
        order.setDiscountAmount(discount);
        order.setFreightAmount(freight);
        order.setPayAmount(payAmount);
        order.setCreatedAt(LocalDateTime.now());
        if (coupon != null) {
            order.setCouponId(coupon.getId());
            order.setCouponName(coupon.getName());
        }

        for (int i = 0; i < lines.size(); i++) {
            CartItem line = lines.get(i);
            Product product = locked.get(i);
            product.setStock(product.getStock() - line.getQuantity());
            products.save(product);

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setCoverTone(product.getCoverTone());
            item.setPrice(Money.of(product.getPrice()));
            item.setQuantity(line.getQuantity());
            item.setAmount(Money.multiply(product.getPrice(), line.getQuantity()));
            order.addItem(item);
        }

        orders.save(order);
        if (coupon != null) {
            CouponUsage usage = new CouponUsage();
            usage.setUser(user);
            usage.setCoupon(coupon);
            usage.setOrderId(order.getId());
            couponUsages.save(usage);
        }
        cartItems.deleteByUserId(user.getId());
        return Views.OrderView.from(orders.findDetail(order.getId()).orElse(order));
    }

    @Transactional(readOnly = true)
    public List<Views.OrderView> myOrders() {
        UserAccount user = authService.requireUser();
        return orders.findByUserId(user.getId()).stream().map(Views.OrderView::from).toList();
    }

    @Transactional(readOnly = true)
    public Views.OrderView myOrder(Long id) {
        UserAccount user = authService.requireUser();
        MallOrder order = orders.findDetail(id).orElseThrow(() -> new BizException(404, "订单不存在"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new BizException(403, "不能查看他人订单");
        }
        return Views.OrderView.from(order);
    }

    @Transactional
    public Views.OrderView pay(Long id) {
        MallOrder order = requireOwnOrder(id);
        if (order.getStatus() != OrderStatus.PENDING_PAY) {
            throw new BizException("当前订单状态不可支付");
        }
        order.setStatus(OrderStatus.PAID);
        order.setPaidAt(LocalDateTime.now());
        orders.save(order);
        return Views.OrderView.from(order);
    }

    @Transactional
    public Views.OrderView cancel(Long id) {
        MallOrder order = requireOwnOrder(id);
        cancelInternal(order);
        return Views.OrderView.from(order);
    }

    @Transactional
    public Views.OrderView confirm(Long id) {
        MallOrder order = requireOwnOrder(id);
        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new BizException("仅已发货订单可以确认收货");
        }
        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        orders.save(order);
        return Views.OrderView.from(order);
    }

    @Transactional
    public Views.OrderView ship(Long id, Requests.ShipRequest request) {
        authService.requireAdmin();
        MallOrder order = orders.findDetail(id).orElseThrow(() -> new BizException(404, "订单不存在"));
        if (order.getStatus() != OrderStatus.PAID) {
            throw new BizException("仅待发货订单可以发货");
        }
        order.setStatus(OrderStatus.SHIPPED);
        order.setLogisticsCompany(request.logisticsCompany().trim());
        order.setTrackingNo(request.trackingNo().trim());
        order.setShippedAt(LocalDateTime.now());
        orders.save(order);
        return Views.OrderView.from(order);
    }

    @Transactional(readOnly = true)
    public List<Views.CouponView> availableCouponsForCurrentUser() {
        UserAccount user = authService.requireUser();
        List<CartItem> lines = cartItems.findByUserId(user.getId());
        BigDecimal goodsAmount = lines.isEmpty() ? Money.ZERO : goodsAmount(lines);
        return availableCoupons(user, goodsAmount);
    }

    void cancelInternal(MallOrder order) {
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.COMPLETED) {
            throw new BizException("已发货或已完成的订单不能取消");
        }
        if (order.getStatus() != OrderStatus.PENDING_PAY) {
            throw new BizException("仅待支付订单可以取消");
        }
        for (OrderItem item : order.getItems()) {
            Product product = products.findByIdForUpdate(item.getProductId()).orElse(null);
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                products.save(product);
            }
        }
        if (order.getCouponId() != null) {
            couponUsages.deleteByOrderId(order.getId());
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        orders.save(order);
    }

    private MallOrder requireOwnOrder(Long id) {
        UserAccount user = authService.requireUser();
        MallOrder order = orders.findDetail(id).orElseThrow(() -> new BizException(404, "订单不存在"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new BizException(403, "不能操作他人订单");
        }
        return order;
    }

    private List<CartItem> requireCart(Long userId) {
        List<CartItem> lines = cartItems.findByUserId(userId);
        if (lines.isEmpty()) {
            throw new BizException("购物车是空的，请先挑选商品");
        }
        return lines;
    }

    private BigDecimal goodsAmount(List<CartItem> lines) {
        BigDecimal total = Money.ZERO;
        for (CartItem line : lines) {
            total = total.add(Money.multiply(line.getProduct().getPrice(), line.getQuantity()));
        }
        return Money.of(total);
    }

    private Coupon resolveCoupon(UserAccount user, Long couponId, BigDecimal goodsAmount, boolean strict) {
        if (couponId == null) {
            return null;
        }
        Coupon coupon = coupons.findById(couponId).orElseThrow(() -> new BizException("优惠券不存在"));
        if (!coupon.isEnabled()) {
            throw new BizException("该优惠券已停用");
        }
        if (couponUsages.existsByUserIdAndCouponId(user.getId(), coupon.getId())) {
            throw new BizException("该优惠券已使用");
        }
        if (goodsAmount.compareTo(Money.of(coupon.getMinAmount())) < 0) {
            if (strict) {
                throw new BizException("未满优惠券使用门槛，无法使用");
            }
            throw new BizException("未满 " + Money.of(coupon.getMinAmount()) + " 元，不能使用该优惠券");
        }
        return coupon;
    }

    private List<Views.CouponView> availableCoupons(UserAccount user, BigDecimal goodsAmount) {
        return coupons.findByEnabledTrueOrderByMinAmountAsc().stream()
                .filter(coupon -> !couponUsages.existsByUserIdAndCouponId(user.getId(), coupon.getId()))
                .map(coupon -> Views.CouponView.from(coupon,
                        goodsAmount.compareTo(Money.of(coupon.getMinAmount())) >= 0))
                .toList();
    }

    private String nextOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int rand = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "QH" + time + rand;
    }
}
