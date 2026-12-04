package com.doj0.ui;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import com.doj0.domain.enums.ProductCategory;
import com.doj0.domain.enums.SortOrder;
import com.doj0.domain.model.Product;
import com.doj0.dto.input.CreateProductInputDto;
import com.doj0.dto.input.UpdateProductInputDto;
import com.doj0.service.ProductService;

public class ProductMenu {

    private final Scanner scanner;
    private final ProductService productService;

    public ProductMenu(Scanner scanner, ProductService productService) {
        this.scanner = scanner;
        this.productService = productService;
    }

    public void show() {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Select an option: ");

            try {
                switch (choice) {
                    case 1 -> viewAllProducts();
                    case 2 -> viewProductBySku();
                    case 3 -> createProduct();
                    case 4 -> updateProduct();
                    case 5 -> deleteProduct();
                    case 6 -> addStock();
                    case 7 -> reduceStock();
                    case 8 -> viewLowStockProducts();
                    case 9 -> viewOutOfStockProducts();
                    case 10 -> viewProductsByCategory();
                    case 11 -> viewSortedProducts();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                printError(e);
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== Product Management ===");
        System.out.println("1. View all products");
        System.out.println("2. View product by SKU");
        System.out.println("3. Create product");
        System.out.println("4. Update product");
        System.out.println("5. Delete product");
        System.out.println("6. Add stock quantity");
        System.out.println("7. Reduce stock quantity");
        System.out.println("8. View low-stock products");
        System.out.println("9. View out-of-stock products");
        System.out.println("10. View products by category");
        System.out.println("11. View sorted products");
        System.out.println("0. Back");
    }

    private void viewAllProducts() {
        printProducts(productService.getAllProducts());
    }

    private void viewProductBySku() {
        String sku = readRequiredLine("Product SKU: ");
        printProduct(productService.getProductBySku(sku));
    }

    private void createProduct() {
        String name = readRequiredLine("Product name: ");
        String description = readOptionalLine("Description (optional): ");
        BigDecimal price = readBigDecimal("Price: ");
        int quantity = readInt("Initial quantity: ");
        int reorderThreshold = readInt("Reorder threshold: ");
        ProductCategory category = readCategory("Select category: ");

        String sku = productService.generateProductSku(name);

        productService.createProduct(
            new CreateProductInputDto(
                name,
                description,
                price,
                quantity,
                reorderThreshold,
                category
            )
        );

        System.out.println("Product created successfully.");
        printProduct(productService.getProductBySku(sku));
    }

    private void updateProduct() {
        String sku = readRequiredLine("Product SKU to update: ");
        UpdateProductInputDto dto = new UpdateProductInputDto();
        boolean changed = false;

        String name = readOptionalLine("New name (blank to skip): ");
        if (name != null) {
            dto.setName(name);
            changed = true;
        }

        String description = readOptionalLine(
            "New description (blank to skip): "
        );
        if (description != null) {
            dto.setDescription(description);
            changed = true;
        }

        BigDecimal price = readOptionalBigDecimal(
            "New price (blank to skip): "
        );
        if (price != null) {
            dto.setPrice(price);
            changed = true;
        }

        Integer quantity = readOptionalInt(
            "New quantity (blank to skip): "
        );
        if (quantity != null) {
            dto.setQuantity(quantity);
            changed = true;
        }

        Integer reorderThreshold = readOptionalInt(
            "New reorder threshold (blank to skip): "
        );
        if (reorderThreshold != null) {
            dto.setReorderThreshold(reorderThreshold);
            changed = true;
        }

        ProductCategory category = readOptionalCategory(
            "New category (blank or 0 to skip): "
        );
        if (category != null) {
            dto.setCategory(category);
            changed = true;
        }

        if (!changed) {
            System.out.println("No changes made.");
            return;
        }

        Product updated = productService.updateProduct(sku, dto);

        System.out.println("Product updated successfully.");
        printProduct(updated);
    }

    private void deleteProduct() {
        String sku = readRequiredLine("Product SKU to delete: ");
        productService.deleteProduct(sku);
        System.out.println("Product deleted successfully.");
    }

    private void addStock() {
        String sku = readRequiredLine("Product SKU: ");
        int quantity = readInt("Quantity to add: ");
        Product updated = productService.addProductQuantity(sku, quantity);

        System.out.println("Stock added successfully.");
        printProduct(updated);
    }

    private void reduceStock() {
        String sku = readRequiredLine("Product SKU: ");
        int quantity = readInt("Quantity to reduce: ");
        Product updated = productService.reduceProductQuantity(sku, quantity);

        System.out.println("Stock reduced successfully.");
        printProduct(updated);
    }

    private void viewLowStockProducts() {
        printProducts(productService.getLowStockProducts());
    }

    private void viewOutOfStockProducts() {
        printProducts(productService.getOutOfStockProducts());
    }

    private void viewProductsByCategory() {
        ProductCategory category = readCategory("Select category: ");
        printProducts(productService.getProductsByCategory(category));
    }

    private void viewSortedProducts() {
        System.out.println("1. Name");
        System.out.println("2. Price");
        System.out.println("3. Quantity");
        System.out.println("4. Created At");

        int field = readInt("Sort by: ");
        SortOrder order = readSortOrder();

        List<Product> products = List.of();

        switch (field) {
            case 1 -> products = productService.getProductSortedByName(order);
            case 2 -> products = productService.getProductSortedByPrice(order);
            case 3 -> products = productService.getProductSortedByQuantity(order);
            case 4 -> products = productService.getProductSortedByCreatedAt(order);
            default -> {
                System.out.println("Invalid sort field.");
                return;
            }
        }

        printProducts(products);
    }

    private void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        System.out.printf(
            "%-15s %-25s %-15s %10s %8s %8s %-20s %-20s %-30s%n",
            "SKU",
            "Name",
            "Category",
            "Price",
            "Qty",
            "Reorder",
            "Created At",
            "Updated At",
            "Description"
        );

        for (Product product : products) {
            System.out.printf(
                "%-15s %-25s %-15s %10s %8d %8d %-20s %-20s %-30s%n",
                product.getSku(),
                product.getName(),
                product.getCategory(),
                product.getPrice().toPlainString(),
                product.getQuantity(),
                product.getReorderThreshold(),
                product.getCreatedAt(),
                product.getUpdatedAt(),
                product.getDescription() == null
                    ? ""
                    : product.getDescription()
            );
        }
    }

    private void printProduct(Product product) {
        printProducts(List.of(product));
    }

    private ProductCategory readCategory(String prompt) {
        ProductCategory[] categories = ProductCategory.values();

        while (true) {
            System.out.println("Categories:");
            for (int i = 0; i < categories.length; i++) {
                System.out.printf(
                    "%d. %s%n",
                    i + 1,
                    categories[i]
                );
            }

            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                int index = Integer.parseInt(input);
                if (index >= 1 && index <= categories.length) {
                    return categories[index - 1];
                }
            } catch (NumberFormatException ignored) {
            }

            System.out.println("Invalid category.");
        }
    }

    private ProductCategory readOptionalCategory(String prompt) {
        ProductCategory[] categories = ProductCategory.values();

        while (true) {
            System.out.println("Categories:");
            System.out.println("0. Skip");
            for (int i = 0; i < categories.length; i++) {
                System.out.printf(
                    "%d. %s%n",
                    i + 1,
                    categories[i]
                );
            }

            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return null;
            }

            try {
                int index = Integer.parseInt(input);
                if (index == 0) {
                    return null;
                }
                if (index >= 1 && index <= categories.length) {
                    return categories[index - 1];
                }
            } catch (NumberFormatException ignored) {
            }

            System.out.println("Invalid category.");
        }
    }

    private SortOrder readSortOrder() {
        System.out.print(
            "Sort order [1=ASC, 2=DESC, blank=ASC]: "
        );
        String input = scanner.nextLine().trim();

        if (
            input.isEmpty() ||
            input.equals("1") ||
            input.equalsIgnoreCase("ASC")
        ) {
            return SortOrder.ASC;
        }

        if (input.equals("2") || input.equalsIgnoreCase("DESC")) {
            return SortOrder.DESC;
        }

        System.out.println("Invalid sort order. Using ASC.");
        return SortOrder.ASC;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private Integer readOptionalInt(String prompt) {
        String input = readOptionalLine(prompt);

        while (input != null) {
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                input = readOptionalLine(prompt);
            }
        }

        return null;
    }

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private BigDecimal readOptionalBigDecimal(String prompt) {
        String input = readOptionalLine(prompt);

        while (input != null) {
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                input = readOptionalLine(prompt);
            }
        }

        return null;
    }

    private String readRequiredLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.println("Input cannot be empty.");
        }
    }

    private String readOptionalLine(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();

        return input.isEmpty() ? null : input;
    }

    private void printError(RuntimeException e) {
        String message = e.getMessage();
        System.out.println(
            "Error: " +
            (message == null || message.isBlank()
                ? "Unexpected error."
                : message)
        );
    }
}
