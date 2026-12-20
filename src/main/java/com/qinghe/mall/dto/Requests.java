package com.qinghe.mall.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class Requests {

    private Requests() {
    }

    public record RegisterRequest(
            @NotBlank(message = "请填写手机号")
            @Pattern(regexp = "^1\\d{10}$", message = "请输入正确的11位手机号")
            String phone,
            @NotBlank(message = "请填写密码")
            @Size(min = 6, max = 32, message = "密码长度需为6到32位")
            String password,
            @NotBlank(message = "请填写昵称")
            @Size(max = 20, message = "昵称最多20个字")
            String nickname
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "请填写账号")
            String account,
            @NotBlank(message = "请填写密码")
            String password
    ) {
    }

    public record CartAddRequest(
            @NotNull(message = "请选择商品")
            Long productId,
            @Min(value = 1, message = "数量至少为1")
            int quantity
    ) {
    }

    public record CartUpdateRequest(
            @Min(value = 1, message = "数量至少为1")
            int quantity
    ) {
    }

    public record CheckoutRequest(
            @NotBlank(message = "请填写收货人")
            @Size(max = 20, message = "收货人姓名过长")
            String receiverName,
            @NotBlank(message = "请填写手机号")
            @Pattern(regexp = "^1\\d{10}$", message = "请输入正确的11位手机号")
            String receiverPhone,
            @NotBlank(message = "请填写收货地址")
            @Size(max = 120, message = "收货地址过长")
            String receiverAddress,
            Long couponId
    ) {
    }

    public record CategorySaveRequest(
            @NotBlank(message = "请填写分类名称")
            @Size(max = 20, message = "分类名称过长")
            String name,
            @Size(max = 40, message = "分类说明过长")
            String slogan,
            Integer sortOrder,
            Boolean enabled
    ) {
    }

    public record ProductSaveRequest(
            @NotNull(message = "请选择分类")
            Long categoryId,
            @NotBlank(message = "请填写商品名称")
            @Size(max = 40, message = "商品名称过长")
            String name,
            @Size(max = 60, message = "副标题过长")
            String subtitle,
            @NotNull(message = "请填写售价")
            @DecimalMin(value = "0.01", message = "售价必须大于0")
            BigDecimal price,
            BigDecimal originalPrice,
            @NotNull(message = "请填写库存")
            @Min(value = 0, message = "库存不能为负数")
            Integer stock,
            @Size(max = 80, message = "规格说明过长")
            String spec,
            @Size(max = 800, message = "商品介绍过长")
            String description,
            String coverTone,
            Boolean featured,
            Boolean onSale
    ) {
    }

    public record ShipRequest(
            @NotBlank(message = "请填写物流公司")
            @Size(max = 20, message = "物流公司名称过长")
            String logisticsCompany,
            @NotBlank(message = "请填写运单号")
            @Size(max = 30, message = "运单号过长")
            String trackingNo
    ) {
    }

    public record CouponSaveRequest(
            @NotBlank(message = "请填写优惠券名称")
            @Size(max = 20, message = "优惠券名称过长")
            String name,
            @NotNull(message = "请填写使用门槛")
            @DecimalMin(value = "0.01", message = "使用门槛必须大于0")
            BigDecimal minAmount,
            @NotNull(message = "请填写减免金额")
            @DecimalMin(value = "0.01", message = "减免金额必须大于0")
            BigDecimal discountAmount,
            Boolean enabled
    ) {
    }

    public record ToggleRequest(Boolean enabled, Boolean onSale, Boolean featured, Integer stock) {
    }
}
