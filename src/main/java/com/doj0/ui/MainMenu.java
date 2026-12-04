package com.doj0.ui;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Scanner;

import com.doj0.domain.enums.ProductCategory;
import com.doj0.service.ProductService;

public class MainMenu {

    private final Scanner scanner;
    private final ProductMenu productMenu;
    private final StockMovementMenu stockMovementMenu;
    private final ProductService productService;

    public MainMenu(
        Scanner scanner,
        ProductMenu productMenu,
        StockMovementMenu stockMovementMenu,
        ProductService productService
    ) {
        this.scanner = scanner;
        this.productMenu = productMenu;
        this.stockMovementMenu = stockMovementMenu;
        this.productService = productService;
    }

    public void show() {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Select an option: ");

            try {
                switch (choice) {
                    case 1 -> productMenu.show();
                    case 2 -> stockMovementMenu.show();
                    case 3 -> showReports();
                    case 0 -> {
                        running = false;
                        System.out.println("Goodbye.");
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                printError(e);
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== Inventory Management System ===");
        System.out.println("1. Product Management");
        System.out.println("2. Stock Movement Management");
        System.out.println("3. Inventory Reports");
        System.out.println("0. Exit");
    }

    private void showReports() {
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println("=== Inventory Reports ===");
            System.out.println("1. Total inventory value");
            System.out.println("2. Product count");
            System.out.println("3. Total stock quantity");
            System.out.println("4. Product count by category");
            System.out.println("5. Inventory value by category");
            System.out.println("0. Back");

            int choice = readInt("Select an option: ");

            try {
                switch (choice) {
                    case 1 -> System.out.println(
                        "Total inventory value: " +
                        productService.getTotalInventoryValue()
                    );
                    case 2 -> System.out.println(
                        "Product count: " +
                        productService.getProductCount()
                    );
                    case 3 -> System.out.println(
                        "Total stock quantity: " +
                        productService.getTotalStockQuantity()
                    );
                    case 4 -> printCategoryCounts();
                    case 5 -> printCategoryValues();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                printError(e);
            }
        }
    }

    private void printCategoryCounts() {
        Map<ProductCategory, Long> counts =
            productService.getProductCountByCategory();

        if (counts.isEmpty()) {
            System.out.println("No data available.");
            return;
        }

        counts.forEach((category, count) ->
            System.out.printf("%-15s %d%n", category, count)
        );
    }

    private void printCategoryValues() {
        Map<ProductCategory, BigDecimal> values =
            productService.getInventoryValueByCategory();

        if (values.isEmpty()) {
            System.out.println("No data available.");
            return;
        }

        values.forEach((category, value) ->
            System.out.printf(
                "%-15s %s%n",
                category,
                value.toPlainString()
            )
        );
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
