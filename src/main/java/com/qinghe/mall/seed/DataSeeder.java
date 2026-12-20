package com.qinghe.mall.seed;

import com.qinghe.mall.domain.CartItem;
import com.qinghe.mall.domain.Category;
import com.qinghe.mall.domain.Coupon;
import com.qinghe.mall.domain.CouponUsage;
import com.qinghe.mall.domain.MallOrder;
import com.qinghe.mall.domain.OrderItem;
import com.qinghe.mall.domain.OrderStatus;
import com.qinghe.mall.domain.Product;
import com.qinghe.mall.domain.Role;
import com.qinghe.mall.domain.UserAccount;
import com.qinghe.mall.repo.CartItemRepository;
import com.qinghe.mall.repo.CategoryRepository;
import com.qinghe.mall.repo.CouponRepository;
import com.qinghe.mall.repo.CouponUsageRepository;
import com.qinghe.mall.repo.MallOrderRepository;
import com.qinghe.mall.repo.ProductRepository;
import com.qinghe.mall.repo.UserAccountRepository;
import com.qinghe.mall.support.Money;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserAccountRepository users;
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final CouponRepository coupons;
    private final CouponUsageRepository couponUsages;
    private final MallOrderRepository orders;
    private final CartItemRepository cartItems;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserAccountRepository users, CategoryRepository categories, ProductRepository products,
                      CouponRepository coupons, CouponUsageRepository couponUsages, MallOrderRepository orders,
                      CartItemRepository cartItems, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.categories = categories;
        this.products = products;
        this.coupons = coupons;
        this.couponUsages = couponUsages;
        this.orders = orders;
        this.cartItems = cartItems;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }
        seed();
    }

    private void seed() {
        UserAccount admin = user("admin", "Admin@2026", "青禾店长", null, Role.ADMIN, daysAgo(120));
        List<UserAccount> members = List.of(
                user("13800001001", "Mall@2026", "林青禾", "13800001001", Role.CUSTOMER, daysAgo(90)),
                user("13800001002", "Mall@2026", "周晚晴", "13800001002", Role.CUSTOMER, daysAgo(80)),
                user("13800001003", "Mall@2026", "陈予安", "13800001003", Role.CUSTOMER, daysAgo(70)),
                user("13900002001", "Mall@2026", "苏小满", "13900002001", Role.CUSTOMER, daysAgo(60)),
                user("13900002002", "Mall@2026", "韩知夏", "13900002002", Role.CUSTOMER, daysAgo(50)),
                user("13700003001", "Mall@2026", "顾清和", "13700003001", Role.CUSTOMER, daysAgo(40)),
                user("13700003002", "Mall@2026", "沈南枝", "13700003002", Role.CUSTOMER, daysAgo(30)),
                user("13600004001", "Mall@2026", "叶疏桐", "13600004001", Role.CUSTOMER, daysAgo(18))
        );

        Category fruit = category("时令鲜果", "当季鲜果，产地直发", 1);
        Category grain = category("粮油干货", "一日三餐的底气", 2);
        Category tea = category("茶饮冲调", "慢下来的一杯", 3);
        Category home = category("家居日用", "把日子过得妥帖", 4);
        Category snack = category("休闲零食", "嘴里有点甜", 5);
        Category care = category("个护清洁", "干净也是一种体面", 6);

        List<Product> catalog = new ArrayList<>();
        catalog.add(product(fruit, "云南高原蓝莓", "颗粒饱满，冷链到家", "29.90", "36.00", 86, "125g/盒，建议冷藏",
                "来自云南高原的当季蓝莓，果粉完整，酸甜平衡，适合早餐酸奶或直接鲜食。", "#4c6cb3", true));
        catalog.add(product(fruit, "烟台红富士苹果", "脆甜多汁，家庭装", "39.80", "49.80", 120, "5斤装，单果约80mm",
                "烟台红富士，皮薄核小，咬下去有清脆声。适合全家日常水果。", "#c24b2a", true));
        catalog.add(product(fruit, "赣南脐橙礼盒", "橙香足，好剥皮", "49.00", "59.00", 64, "8枚装，单果约200g",
                "赣南脐橙汁水充足，酸甜适口。礼盒包装，走亲访友也体面。", "#e08a2c", false));
        catalog.add(product(fruit, "海南金钻凤梨", "削皮即食，甜而不腻", "22.50", "28.00", 5, "1个装，约1.2kg",
                "金钻凤梨纤维细，几乎不用泡盐水。库存不多，售完需等下一班冷链。", "#d4a017", false));
        catalog.add(product(grain, "五常稻花香大米", "当季新米，饭香明显", "68.00", "79.00", 90, "5kg/袋",
                "五常稻花香，米粒修长，蒸熟后饭香自然。建议阴凉干燥处存放。", "#c4a35a", true));
        catalog.add(product(grain, "青禾石磨小麦粉", "麦香扎实，适合家常面点", "26.80", null, 70, "2.5kg/袋",
                "石磨低速研磨，保留麦香。适合馒头、手擀面和家常烙饼。", "#b0893e", false));
        catalog.add(product(grain, "东北黑木耳", "肉厚无根，泡发率高", "32.00", "38.00", 54, "250g/袋",
                "东北黑木耳，朵面干净。凉拌、炒肉或煮汤都合适。", "#3d3a36", false));
        catalog.add(product(tea, "明前龙井", "豆香清鲜，春茶口粮", "128.00", "158.00", 28, "50g/罐",
                "明前龙井，扁平光滑，汤色嫩绿。建议80℃左右冲泡，避免久闷。", "#3f7d4e", true));
        catalog.add(product(tea, "桂花乌龙茶包", "独立小袋，办公室也好泡", "36.00", "42.00", 110, "20袋/盒",
                "乌龙茶底配干桂花，香气柔和。冷泡热泡都可以。", "#8a6a3b", false));
        catalog.add(product(tea, "红枣桂圆枸杞茶", "温润日常，独立包装", "42.00", null, 76, "15袋/盒",
                "红枣、桂圆、枸杞搭配，热水焖五分钟即可。适合秋冬日常饮用。", "#a33b32", false));
        catalog.add(product(home, "竹纤维毛巾三件套", "吸水快，不易掉毛", "45.00", "55.00", 48, "面巾+浴巾+方巾",
                "竹纤维混纺，触感柔软。建议首次使用前清水洗一遍。", "#5b8f8a", false));
        catalog.add(product(home, "香樟木衣架", "防蛀耐用，衣柜常备", "29.90", null, 7, "10支装",
                "香樟木衣架，承重稳定，带防滑槽。适合衬衫与外套。", "#8b5a2b", false));
        catalog.add(product(snack, "手撕牛肉干", "独立小包装，咸香有嚼劲", "58.00", "68.00", 66, "200g/袋",
                "选用牛后腿肉，低温烘烤。配料干净，适合作为办公室零食。", "#7a3b2e", true));
        catalog.add(product(snack, "每日坚果混合装", "一天一袋，刚刚好", "79.00", "89.00", 82, "30袋/盒",
                "核桃、腰果、扁桃仁、蔓越莓组合。独立小袋，方便控制分量。", "#6b4f2a", true));
        catalog.add(product(snack, "海苔脆片原味", "薄脆不油，孩子也爱吃", "24.80", "29.80", 95, "6罐/组",
                "原味海苔脆片，少油配方。开罐后请尽快食用，保持酥脆。", "#2f5d50", false));
        catalog.add(product(care, "山茶花氨基酸洗发露", "温和清洁，发丝不紧绷", "49.00", "59.00", 58, "500ml/瓶",
                "氨基酸表活，泡沫细腻。适合日常清洁，洗后头发柔顺。", "#c97b84", false));
        catalog.add(product(care, "青禾草本牙膏", "清新口气，泡沫适中", "16.80", null, 140, "120g/支",
                "草本配方，口感清爽。建议早晚各刷牙一次，每次两分钟。", "#3d7a6a", false));
        catalog.add(product(care, "无香洗衣液", "低泡易漂，适合机洗", "35.90", "42.00", 73, "2kg/瓶",
                "无香型洗衣液，味道干净。深色浅色衣物均可使用。", "#4d6d8a", false));

        Coupon c99 = coupon("满99减10", "99.00", "10.00", true);
        Coupon c199 = coupon("满199减30", "199.00", "30.00", true);
        coupon("满59减5", "59.00", "5.00", true);

        UserAccount demo = members.get(0);
        cart(demo, catalog.get(16), 2);
        cart(demo, catalog.get(4), 1);

        LocalDateTime now = LocalDateTime.now();
        historical(members.get(1), "QH20261201001", OrderStatus.COMPLETED, now.minusDays(12),
                "周晚晴", "13800001002", "浙江省杭州市西湖区文一西路 88 号",
                catalog.get(1), 1, catalog.get(7), 1, null, "顺丰速运", "SF1234567890");
        historical(members.get(2), "QH20261202002", OrderStatus.COMPLETED, now.minusDays(11),
                "陈予安", "13800001003", "江苏省南京市鼓楼区中山北路 16 号",
                catalog.get(4), 1, catalog.get(13), 1, c199, "中通快递", "ZT9988776655");
        historical(members.get(3), "QH20261203003", OrderStatus.SHIPPED, now.minusDays(4),
                "苏小满", "13900002001", "上海市徐汇区衡山路 12 弄 3 号",
                catalog.get(12), 1, catalog.get(8), 1, null, "京东物流", "JD1122334455");
        historical(members.get(4), "QH20261204004", OrderStatus.SHIPPED, now.minusDays(3),
                "韩知夏", "13900002002", "四川省成都市武侯区科华北路 62 号",
                catalog.get(0), 2, catalog.get(14), 1, c99, "圆通速递", "YT5566778899");
        historical(members.get(5), "QH20261205005", OrderStatus.PAID, now.minusDays(1),
                "顾清和", "13700003001", "广东省广州市天河区体育西路 103 号",
                catalog.get(5), 2, catalog.get(10), 1, null, null, null);
        historical(members.get(6), "QH20261206006", OrderStatus.PAID, now.minusHours(20),
                "沈南枝", "13700003002", "湖北省武汉市武昌区中北路 86 号",
                catalog.get(15), 1, catalog.get(17), 1, null, null, null);
        historical(demo, "QH20261207007", OrderStatus.PAID, now.minusHours(8),
                "林青禾", "13800001001", "浙江省杭州市余杭区仓前街道向往街 9 号",
                catalog.get(2), 1, catalog.get(9), 1, null, null, null);
        historical(members.get(7), "QH20261208008", OrderStatus.PENDING_PAY, now.minusHours(3),
                "叶疏桐", "13600004001", "福建省厦门市思明区湖滨南路 76 号",
                catalog.get(11), 1, null, 0, null, null, null);
        historical(members.get(1), "QH20261209009", OrderStatus.PENDING_PAY, now.minusHours(2),
                "周晚晴", "13800001002", "浙江省杭州市西湖区文一西路 88 号",
                catalog.get(3), 1, catalog.get(16), 1, null, null, null);
        historical(members.get(2), "QH20261210010", OrderStatus.CANCELLED, now.minusDays(6),
                "陈予安", "13800001003", "江苏省南京市鼓楼区中山北路 16 号",
                catalog.get(6), 1, null, 0, null, null, null);
        historical(members.get(3), "QH20261211011", OrderStatus.COMPLETED, now.minusDays(9),
                "苏小满", "13900002001", "上海市徐汇区衡山路 12 弄 3 号",
                catalog.get(13), 1, catalog.get(4), 1, c199, "顺丰速运", "SF2233445566");
        historical(demo, "QH20261212012", OrderStatus.COMPLETED, now.minusDays(2),
                "林青禾", "13800001001", "浙江省杭州市余杭区仓前街道向往街 9 号",
                catalog.get(7), 1, null, 0, c99, "中通快递", "ZT6677889900");

        // keep admin referenced so compiler and seed stay explicit
        if (admin.getId() == null) {
            throw new IllegalStateException("管理员初始化失败");
        }
    }

    private UserAccount user(String account, String password, String nickname, String phone, Role role, LocalDateTime createdAt) {
        UserAccount user = new UserAccount();
        user.setAccount(account);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setPhone(phone);
        user.setRole(role);
        user.setCreatedAt(createdAt);
        return users.save(user);
    }

    private Category category(String name, String slogan, int sort) {
        Category category = new Category();
        category.setName(name);
        category.setSlogan(slogan);
        category.setSortOrder(sort);
        category.setEnabled(true);
        return categories.save(category);
    }

    private Product product(Category category, String name, String subtitle, String price, String original,
                            int stock, String spec, String description, String tone, boolean featured) {
        Product product = new Product();
        product.setCategory(category);
        product.setName(name);
        product.setSubtitle(subtitle);
        product.setPrice(Money.of(price));
        product.setOriginalPrice(original == null ? null : Money.of(original));
        product.setStock(stock);
        product.setSpec(spec);
        product.setDescription(description);
        product.setCoverTone(tone);
        product.setFeatured(featured);
        product.setOnSale(true);
        product.setCreatedAt(LocalDateTime.now().minusDays(20));
        return products.save(product);
    }

    private Coupon coupon(String name, String min, String discount, boolean enabled) {
        Coupon coupon = new Coupon();
        coupon.setName(name);
        coupon.setMinAmount(Money.of(min));
        coupon.setDiscountAmount(Money.of(discount));
        coupon.setEnabled(enabled);
        return coupons.save(coupon);
    }

    private void cart(UserAccount user, Product product, int quantity) {
        CartItem item = new CartItem();
        item.setUser(user);
        item.setProduct(product);
        item.setQuantity(quantity);
        cartItems.save(item);
    }

    private void historical(UserAccount user, String orderNo, OrderStatus status, LocalDateTime createdAt,
                            String receiver, String phone, String address,
                            Product first, int qty1, Product second, int qty2, Coupon coupon,
                            String logistics, String tracking) {
        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setUser(user);
        order.setStatus(status);
        order.setReceiverName(receiver);
        order.setReceiverPhone(phone);
        order.setReceiverAddress(address);
        order.setCreatedAt(createdAt);

        BigDecimal goods = Money.ZERO;
        goods = goods.add(addItem(order, first, qty1));
        if (second != null && qty2 > 0) {
            goods = goods.add(addItem(order, second, qty2));
        }
        goods = Money.of(goods);
        if (status != OrderStatus.CANCELLED) {
            deduct(first, qty1);
            if (second != null && qty2 > 0) {
                deduct(second, qty2);
            }
        }
        BigDecimal discount = coupon == null ? Money.ZERO : Money.of(coupon.getDiscountAmount());
        if (discount.compareTo(goods) > 0) {
            discount = goods;
        }
        BigDecimal freight = Money.freightFor(goods);
        order.setGoodsAmount(goods);
        order.setDiscountAmount(discount);
        order.setFreightAmount(freight);
        order.setPayAmount(Money.of(goods.subtract(discount).add(freight)));
        if (coupon != null) {
            order.setCouponId(coupon.getId());
            order.setCouponName(coupon.getName());
        }
        if (status != OrderStatus.PENDING_PAY && status != OrderStatus.CANCELLED) {
            order.setPaidAt(createdAt.plusMinutes(12));
        }
        if (status == OrderStatus.SHIPPED || status == OrderStatus.COMPLETED) {
            order.setShippedAt(createdAt.plusHours(10));
            order.setLogisticsCompany(logistics);
            order.setTrackingNo(tracking);
        }
        if (status == OrderStatus.COMPLETED) {
            order.setCompletedAt(createdAt.plusDays(2));
        }
        if (status == OrderStatus.CANCELLED) {
            order.setCancelledAt(createdAt.plusHours(1));
        }
        orders.save(order);
        if (coupon != null && status != OrderStatus.CANCELLED) {
            CouponUsage usage = new CouponUsage();
            usage.setUser(user);
            usage.setCoupon(coupon);
            usage.setOrderId(order.getId());
            couponUsages.save(usage);
        }
    }

    private void deduct(Product product, int quantity) {
        product.setStock(Math.max(0, product.getStock() - quantity));
        products.save(product);
    }

    private BigDecimal addItem(MallOrder order, Product product, int quantity) {
        OrderItem item = new OrderItem();
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setCoverTone(product.getCoverTone());
        item.setPrice(Money.of(product.getPrice()));
        item.setQuantity(quantity);
        item.setAmount(Money.multiply(product.getPrice(), quantity));
        order.addItem(item);
        return item.getAmount();
    }

    private LocalDateTime daysAgo(int days) {
        return LocalDateTime.now().minusDays(days);
    }
}
