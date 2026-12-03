package com.doj0.validation;

import java.util.Arrays;

import com.doj0.domain.enums.ProductCategory;
import com.doj0.dto.input.CreateProductInputDto;
import com.doj0.dto.input.UpdateProductInputDto;

public class ProductValidator extends Validator {

    public void validateCreateProduct(CreateProductInputDto dto) {

        validateString(dto.getName(), "Product name");
        validateNonNegative(dto.getPrice(), "Product price");
        validateNonNegative(dto.getQuantity(), "Initial quantity");
        validateNonNegative(dto.getReorderThreshold(), "Reorder threshold");

        if (dto.getCategory() == null) {
            throw new IllegalArgumentException(
                "Product category cannot be null"
            );
        }

        validateProductCategory(dto.getCategory().toString());
    }

    public void validateUpdateProduct(UpdateProductInputDto dto) {

        if (
            dto.getName() == null &&
            dto.getDescription() == null &&
            dto.getPrice() == null &&
            dto.getQuantity() == null &&
            dto.getReorderThreshold() == null &&
            dto.getCategory() == null
        ) {
            throw new IllegalArgumentException(
                "At least one field must be provided. No changes have been made."
            );
        }

        if (dto.getName() != null) {
            validateString(dto.getName(), "Product name");
        }

        if (dto.getDescription() != null) {
            validateString(dto.getDescription(), "Product description");
        }

        if (dto.getPrice() != null) {
            validateNonNegative(dto.getPrice(), "Product price");
        }

        if (dto.getQuantity() != null) {
            validateNonNegative(dto.getQuantity(), "Product quantity");
        }

        if (dto.getReorderThreshold() != null) {
            validateNonNegative(dto.getReorderThreshold(), "Reorder threshold");
        }
    }
    
    public void validateUpdateStockQuantity(int newQuantity) {
        validateNonNegative(newQuantity, "Product quantity");
    }

    public void validateProductCategory(String category) {
        boolean valid = Arrays.stream(ProductCategory.values())
            .anyMatch(c ->
                c.name().equalsIgnoreCase(category)
            );

        if (!valid) {
            throw new IllegalArgumentException(
                "Invalid product category"
            );
        }
    }

}
