package com.tomato.dto;

import java.math.BigDecimal;

public record OrderItemResponse(

        Long id,

        Long menuItemId,

        String itemName,

        BigDecimal unitPrice,

        Integer quantity,

        BigDecimal subtotal

) {}