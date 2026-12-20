package com.qinghe.mall.web;

import com.qinghe.mall.dto.Requests;
import com.qinghe.mall.dto.Views;
import com.qinghe.mall.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public List<Views.CartLineView> list() {
        return cartService.list();
    }

    @PostMapping
    public List<Views.CartLineView> add(@Valid @RequestBody Requests.CartAddRequest request) {
        return cartService.add(request.productId(), request.quantity());
    }

    @PutMapping("/{id}")
    public List<Views.CartLineView> update(@PathVariable Long id, @Valid @RequestBody Requests.CartUpdateRequest request) {
        return cartService.update(id, request.quantity());
    }

    @DeleteMapping("/{id}")
    public List<Views.CartLineView> remove(@PathVariable Long id) {
        return cartService.remove(id);
    }
}
