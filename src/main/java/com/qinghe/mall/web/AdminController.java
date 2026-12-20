package com.qinghe.mall.web;

import com.qinghe.mall.dto.Requests;
import com.qinghe.mall.dto.Views;
import com.qinghe.mall.service.AdminService;
import com.qinghe.mall.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final OrderService orderService;

    public AdminController(AdminService adminService, OrderService orderService) {
        this.adminService = adminService;
        this.orderService = orderService;
    }

    @GetMapping("/dashboard")
    public Views.DashboardView dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/products")
    public List<Views.ProductView> products() {
        return adminService.products();
    }

    @PostMapping("/products")
    public Views.ProductView createProduct(@Valid @RequestBody Requests.ProductSaveRequest request) {
        return adminService.saveProduct(null, request);
    }

    @PutMapping("/products/{id}")
    public Views.ProductView updateProduct(@PathVariable Long id, @Valid @RequestBody Requests.ProductSaveRequest request) {
        return adminService.saveProduct(id, request);
    }

    @PostMapping("/products/{id}/sale")
    public Views.ProductView toggleSale(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean onSale = Boolean.TRUE.equals(body.get("onSale"));
        return adminService.toggleSale(id, onSale);
    }

    @PostMapping("/products/{id}/stock")
    public Views.ProductView stock(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer stock = body.get("stock");
        return adminService.updateStock(id, stock == null ? -1 : stock);
    }

    @GetMapping("/orders")
    public List<Views.OrderView> orders(@RequestParam(required = false) String status) {
        return adminService.orders(status);
    }

    @PostMapping("/orders/{id}/ship")
    public Views.OrderView ship(@PathVariable Long id, @Valid @RequestBody Requests.ShipRequest request) {
        return orderService.ship(id, request);
    }

    @GetMapping("/members")
    public List<Views.UserView> members() {
        return adminService.members();
    }

    @GetMapping("/categories")
    public List<Views.CategoryView> categories() {
        return adminService.categories();
    }

    @PostMapping("/categories")
    public Views.CategoryView createCategory(@Valid @RequestBody Requests.CategorySaveRequest request) {
        return adminService.saveCategory(null, request);
    }

    @PutMapping("/categories/{id}")
    public Views.CategoryView updateCategory(@PathVariable Long id, @Valid @RequestBody Requests.CategorySaveRequest request) {
        return adminService.saveCategory(id, request);
    }

    @GetMapping("/coupons")
    public List<Views.CouponView> coupons() {
        return adminService.coupons();
    }

    @PostMapping("/coupons")
    public Views.CouponView createCoupon(@Valid @RequestBody Requests.CouponSaveRequest request) {
        return adminService.saveCoupon(request);
    }

    @PostMapping("/coupons/{id}/toggle")
    public Views.CouponView toggleCoupon(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        return adminService.toggleCoupon(id, Boolean.TRUE.equals(body.get("enabled")));
    }
}
