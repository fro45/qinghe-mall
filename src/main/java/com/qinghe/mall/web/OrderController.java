package com.qinghe.mall.web;

import com.qinghe.mall.dto.Requests;
import com.qinghe.mall.dto.Views;
import com.qinghe.mall.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/api/checkout/preview")
    public Views.CheckoutPreview preview(@RequestParam(required = false) Long couponId) {
        return orderService.preview(couponId);
    }

    @PostMapping("/api/checkout")
    public Views.OrderView checkout(@Valid @RequestBody Requests.CheckoutRequest request) {
        return orderService.checkout(request);
    }

    @GetMapping("/api/coupons/available")
    public List<Views.CouponView> coupons() {
        return orderService.availableCouponsForCurrentUser();
    }

    @GetMapping("/api/orders")
    public List<Views.OrderView> orders() {
        return orderService.myOrders();
    }

    @GetMapping("/api/orders/{id}")
    public Views.OrderView order(@PathVariable Long id) {
        return orderService.myOrder(id);
    }

    @PostMapping("/api/orders/{id}/pay")
    public Views.OrderView pay(@PathVariable Long id) {
        return orderService.pay(id);
    }

    @PostMapping("/api/orders/{id}/cancel")
    public Views.OrderView cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }

    @PostMapping("/api/orders/{id}/confirm")
    public Views.OrderView confirm(@PathVariable Long id) {
        return orderService.confirm(id);
    }
}
