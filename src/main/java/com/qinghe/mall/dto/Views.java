package com.qinghe.mall.dto;

import com.qinghe.mall.domain.CartItem;
import com.qinghe.mall.domain.Category;
import com.qinghe.mall.domain.Coupon;
import com.qinghe.mall.domain.MallOrder;
import com.qinghe.mall.domain.OrderItem;
import com.qinghe.mall.domain.Product;
import com.qinghe.mall.domain.UserAccount;
import com.qinghe.mall.support.Money;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class Views {

    private Views() {
    }

    public record UserView(Long id, String account, String nickname, String phone, String role, LocalDateTime createdAt) {
        public static UserView from(UserAccount user) {
            return new UserView(user.getId(), user.getAccount(), user.getNickname(), user.getPhone(),
                    user.getRole().name(), user.getCreatedAt());
        }
    }

    public record CategoryView(Long id, String name, String slogan, int sortOrder, boolean enabled) {
        public static CategoryView from(Category category) {
            return new CategoryView(category.getId(), category.getName(), category.getSlogan(),
                    category.getSortOrder(), category.isEnabled());
        }
    }

    public record ProductView(
            Long id,
            Long categoryId,
            String categoryName,
            String name,
            String subtitle,
            BigDecimal price,
            BigDecimal originalPrice,
            int stock,
            String spec,
            String description,
            String coverTone,
            boolean featured,
            boolean onSale
    ) {
        public static ProductView from(Product product) {
            return new ProductView(
                    product.getId(),
                    product.getCategory().getId(),
                    product.getCategory().getName(),
                    product.getName(),
                    product.getSubtitle(),
                    Money.of(product.getPrice()),
                    product.getOriginalPrice() == null ? null : Money.of(product.getOriginalPrice()),
                    product.getStock(),
                    product.getSpec(),
                    product.getDescription(),
                    product.getCoverTone(),
                    product.isFeatured(),
                    product.isOnSale()
            );
        }
    }

    public record CartLineView(
            Long id,
            Long productId,
            String name,
            String coverTone,
            BigDecimal price,
            int quantity,
            int stock,
            boolean onSale,
            BigDecimal amount,
            boolean stockEnough
    ) {
        public static CartLineView from(CartItem item) {
            Product product = item.getProduct();
            boolean enough = product.isOnSale() && product.getStock() >= item.getQuantity();
            return new CartLineView(
                    item.getId(),
                    product.getId(),
                    product.getName(),
                    product.getCoverTone(),
                    Money.of(product.getPrice()),
                    item.getQuantity(),
                    product.getStock(),
                    product.isOnSale(),
                    Money.multiply(product.getPrice(), item.getQuantity()),
                    enough
            );
        }
    }

    public record CouponView(Long id, String name, BigDecimal minAmount, BigDecimal discountAmount, boolean enabled, boolean usable) {
        public static CouponView from(Coupon coupon, boolean usable) {
            return new CouponView(coupon.getId(), coupon.getName(), Money.of(coupon.getMinAmount()),
                    Money.of(coupon.getDiscountAmount()), coupon.isEnabled(), usable);
        }
    }

    public record CheckoutPreview(
            List<CartLineView> items,
            BigDecimal goodsAmount,
            BigDecimal discountAmount,
            BigDecimal freightAmount,
            BigDecimal payAmount,
            Long couponId,
            String couponName,
            List<CouponView> coupons
    ) {
    }

    public record OrderItemView(Long productId, String productName, String coverTone, BigDecimal price, int quantity, BigDecimal amount) {
        public static OrderItemView from(OrderItem item) {
            return new OrderItemView(item.getProductId(), item.getProductName(), item.getCoverTone(),
                    Money.of(item.getPrice()), item.getQuantity(), Money.of(item.getAmount()));
        }
    }

    public record OrderView(
            Long id,
            String orderNo,
            String status,
            String statusLabel,
            String receiverName,
            String receiverPhone,
            String receiverAddress,
            BigDecimal goodsAmount,
            BigDecimal discountAmount,
            BigDecimal freightAmount,
            BigDecimal payAmount,
            String couponName,
            String logisticsCompany,
            String trackingNo,
            LocalDateTime createdAt,
            LocalDateTime paidAt,
            LocalDateTime shippedAt,
            LocalDateTime completedAt,
            LocalDateTime cancelledAt,
            String customerName,
            String customerPhone,
            List<OrderItemView> items
    ) {
        public static OrderView from(MallOrder order) {
            UserAccount user = order.getUser();
            return new OrderView(
                    order.getId(),
                    order.getOrderNo(),
                    order.getStatus().name(),
                    order.getStatus().getLabel(),
                    order.getReceiverName(),
                    order.getReceiverPhone(),
                    order.getReceiverAddress(),
                    Money.of(order.getGoodsAmount()),
                    Money.of(order.getDiscountAmount()),
                    Money.of(order.getFreightAmount()),
                    Money.of(order.getPayAmount()),
                    order.getCouponName(),
                    order.getLogisticsCompany(),
                    order.getTrackingNo(),
                    order.getCreatedAt(),
                    order.getPaidAt(),
                    order.getShippedAt(),
                    order.getCompletedAt(),
                    order.getCancelledAt(),
                    user == null ? null : user.getNickname(),
                    user == null ? null : user.getPhone(),
                    order.getItems().stream().map(OrderItemView::from).toList()
            );
        }
    }

    public record DashboardView(
            long todayOrderCount,
            BigDecimal todaySales,
            long pendingShipCount,
            long lowStockCount,
            List<ProductView> lowStockProducts
    ) {
    }
}
