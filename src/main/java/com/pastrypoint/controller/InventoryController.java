package com.pastrypoint.controller;

import com.pastrypoint.dto.request.IngredientRequest;
import com.pastrypoint.dto.response.ApiResponse;
import com.pastrypoint.dto.response.IngredientResponse;
import com.pastrypoint.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<IngredientResponse>>> getAllIngredients() {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.getAllIngredients()));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<IngredientResponse>>> getLowStockIngredients() {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.getLowStockIngredients()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<IngredientResponse>> getIngredientById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.getIngredientById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<IngredientResponse>> createIngredient(@Valid @RequestBody IngredientRequest request) {
        IngredientResponse ingredient = inventoryService.createIngredient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Ingredient created", ingredient));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<IngredientResponse>> updateIngredient(
            @PathVariable Long id, @Valid @RequestBody IngredientRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Ingredient updated", inventoryService.updateIngredient(id, request)));
    }

    @PatchMapping("/{id}/restock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'BAKER')")
    public ResponseEntity<ApiResponse<IngredientResponse>> restockIngredient(
            @PathVariable Long id, @RequestParam BigDecimal quantity) {
        return ResponseEntity.ok(ApiResponse.success("Stock restocked", inventoryService.restockIngredient(id, quantity)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteIngredient(@PathVariable Long id) {
        inventoryService.deleteIngredient(id);
        return ResponseEntity.ok(ApiResponse.success("Ingredient deleted", null));
    }
}
