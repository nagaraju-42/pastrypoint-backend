package com.pastrypoint.dto.response;

import com.pastrypoint.entity.Ingredient;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngredientResponse {
    private Long id;
    private String name;
    private BigDecimal currentStock;
    private BigDecimal minimumStock;
    private Ingredient.Unit unit;
    private BigDecimal costPerUnit;
    private boolean active;
    private boolean lowStock;
    private LocalDateTime updatedAt;
}
