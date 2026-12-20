package com.qinghe.mall.service;

import com.qinghe.mall.domain.CartItem;
import com.qinghe.mall.domain.Product;
import com.qinghe.mall.domain.UserAccount;
import com.qinghe.mall.dto.Views;
import com.qinghe.mall.repo.CartItemRepository;
import com.qinghe.mall.repo.ProductRepository;
import com.qinghe.mall.support.BizException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItems;
    private final ProductRepository products;
    private final AuthService authService;

    public CartService(CartItemRepository cartItems, ProductRepository products, AuthService authService) {
        this.cartItems = cartItems;
        this.products = products;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<Views.CartLineView> list() {
        UserAccount user = authService.requireUser();
        return cartItems.findByUserId(user.getId()).stream().map(Views.CartLineView::from).toList();
    }

    @Transactional
    public List<Views.CartLineView> add(Long productId, int quantity) {
        UserAccount user = authService.requireUser();
        Product product = products.findWithCategory(productId)
                .orElseThrow(() -> new BizException("商品不存在"));
        if (!product.isOnSale()) {
            throw new BizException("该商品已下架，无法加入购物车");
        }
        if (quantity < 1) {
            throw new BizException("数量至少为1");
        }
        CartItem item = cartItems.findByUserIdAndProductId(user.getId(), productId).orElse(null);
        int next = quantity + (item == null ? 0 : item.getQuantity());
        if (next > product.getStock()) {
            throw new BizException("库存不足，当前仅剩 " + product.getStock() + " 件");
        }
        if (item == null) {
            item = new CartItem();
            item.setUser(user);
            item.setProduct(product);
        }
        item.setQuantity(next);
        cartItems.save(item);
        return list();
    }

    @Transactional
    public List<Views.CartLineView> update(Long itemId, int quantity) {
        UserAccount user = authService.requireUser();
        CartItem item = cartItems.findByIdAndUserId(itemId, user.getId())
                .orElseThrow(() -> new BizException("购物车商品不存在"));
        Product product = item.getProduct();
        if (!product.isOnSale()) {
            throw new BizException("该商品已下架");
        }
        if (quantity > product.getStock()) {
            throw new BizException("库存不足，当前仅剩 " + product.getStock() + " 件");
        }
        item.setQuantity(quantity);
        cartItems.save(item);
        return list();
    }

    @Transactional
    public List<Views.CartLineView> remove(Long itemId) {
        UserAccount user = authService.requireUser();
        CartItem item = cartItems.findByIdAndUserId(itemId, user.getId())
                .orElseThrow(() -> new BizException("购物车商品不存在"));
        cartItems.delete(item);
        return list();
    }
}
