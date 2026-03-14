package com.pastrypoint.service;

import com.pastrypoint.dto.request.IngredientRequest;
import com.pastrypoint.dto.response.IngredientResponse;
import com.pastrypoint.entity.Ingredient;
import com.pastrypoint.exception.BusinessException;
import com.pastrypoint.exception.ResourceNotFoundException;
import com.pastrypoint.repository.IngredientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final IngredientRepository ingredientRepository;

    public List<IngredientResponse> getAllIngredients() {
        return ingredientRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<IngredientResponse> getLowStockIngredients() {
        return ingredientRepository.findLowStockIngredients().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public IngredientResponse getIngredientById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public IngredientResponse createIngredient(IngredientRequest request) {
        if (ingredientRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BusinessException("Ingredient with name '" + request.getName() + "' already exists");
        }
        Ingredient ingredient = Ingredient.builder()
                .name(request.getName())
                .currentStock(request.getCurrentStock())
                .minimumStock(request.getMinimumStock())
                .unit(request.getUnit())
                .costPerUnit(request.getCostPerUnit())
                .build();
        return toResponse(ingredientRepository.save(ingredient));
    }

    @Transactional
    public IngredientResponse updateIngredient(Long id, IngredientRequest request) {
        Ingredient ingredient = findById(id);
        ingredient.setName(request.getName());
        ingredient.setMinimumStock(request.getMinimumStock());
        ingredient.setUnit(request.getUnit());
        ingredient.setCostPerUnit(request.getCostPerUnit());
        return toResponse(ingredientRepository.save(ingredient));
    }

    @Transactional
    public IngredientResponse restockIngredient(Long id, BigDecimal quantity) {
        Ingredient ingredient = findById(id);
        ingredient.setCurrentStock(ingredient.getCurrentStock().add(quantity));
        return toResponse(ingredientRepository.save(ingredient));
    }

    @Transactional
    public void deductIngredientStock(Long id, BigDecimal quantity) {
        Ingredient ingredient = findById(id);
        BigDecimal newStock = ingredient.getCurrentStock().subtract(quantity);
        if (newStock.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Insufficient stock for ingredient: " + ingredient.getName());
        }
        ingredient.setCurrentStock(newStock);
        ingredientRepository.save(ingredient);
    }

    @Transactional
    public void deleteIngredient(Long id) {
        Ingredient ingredient = findById(id);
        ingredient.setActive(false);
        ingredientRepository.save(ingredient);
    }

    private Ingredient findById(Long id) {
        return ingredientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient", id));
    }

    private IngredientResponse toResponse(Ingredient i) {
        return IngredientResponse.builder()
                .id(i.getId())
                .name(i.getName())
                .currentStock(i.getCurrentStock())
                .minimumStock(i.getMinimumStock())
                .unit(i.getUnit())
                .costPerUnit(i.getCostPerUnit())
                .active(i.isActive())
                .lowStock(i.isLowStock())
                .updatedAt(i.getUpdatedAt())
                .build();
    }
}
