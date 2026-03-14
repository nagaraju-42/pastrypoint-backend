package com.pastrypoint.dto.request;

import com.pastrypoint.entity.Product;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRequest {
    @NotBlank @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull @DecimalMin("0.01")
    private BigDecimal price;

    @NotNull
    private Product.Category category;

    @Min(0)
    private Integer stockQuantity;

    private String imageUrl;
    private boolean available = true;
}
