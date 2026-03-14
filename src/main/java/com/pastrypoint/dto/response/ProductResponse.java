package com.pastrypoint.dto.response;

import com.pastrypoint.entity.Product;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Product.Category category;
    private Integer stockQuantity;
    private String imageUrl;
    private boolean available;
    private LocalDateTime createdAt;
}
