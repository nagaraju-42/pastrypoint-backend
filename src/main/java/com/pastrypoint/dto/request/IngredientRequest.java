package com.pastrypoint.dto.request;

import com.pastrypoint.entity.Ingredient;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class IngredientRequest {
    @NotBlank @Size(max = 100)
    private String name;

    @NotNull @DecimalMin("0.0")
    private BigDecimal currentStock;

    @NotNull @DecimalMin("0.0")
    private BigDecimal minimumStock;

    @NotNull
    private Ingredient.Unit unit;

    @DecimalMin("0.0")
    private BigDecimal costPerUnit;
}
