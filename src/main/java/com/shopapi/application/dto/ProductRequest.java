package com.shopapi.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductRequest {

    @NotBlank(message = "name must not be blank")
    @Size(min = 2, max = 120, message = "name length must be between 2 and 120")
    private String name;

    @Size(max = 500, message = "description must not exceed 500 characters")
    private String description;

    @NotNull(message = "price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "price must be greater than or equal to 0")
    private BigDecimal price;

    @NotNull(message = "quantity is required")
    @Min(value = 0, message = "quantity must be greater than or equal to 0")
    private Integer quantity;

    @NotBlank(message = "sku must not be blank")
    @Size(min = 2, max = 64, message = "sku length must be between 2 and 64")
    private String sku;

    @NotNull(message = "active is required")
    private Boolean active;

    @NotNull(message = "categoryId is required")
    private Long categoryId;
}
