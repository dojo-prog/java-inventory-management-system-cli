package com.doj0.ui;

import java.util.List;
import java.util.Scanner;

import com.doj0.domain.enums.SortOrder;
import com.doj0.domain.enums.StockMovementType;
import com.doj0.domain.model.StockMovement;
import com.doj0.service.StockMovementService;

public class StockMovementMenu {

    private final Scanner scanner;
    private final StockMovementService stockMovementService;

    public StockMovementMenu(
        Scanner scanner,
        StockMovementService stockMovementService
    ) {
        this.scanner = scanner;
        this.stockMovementService = stockMovementService;
    }

    public void show() {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Select an option: ");

            try {
                switch (choice) {
                    case 1 -> viewAllMovements();
                    case 2 -> viewMovementById();
                    case 3 -> viewMovementHistoryBySku();
                    case 4 -> viewMovementsByPastDays();
                    case 5 -> viewMovementsByType();
                    case 6 -> viewMovementsSorted();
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
        System.out.println("=== Stock Movement Management ===");
        System.out.println("1. View all movements");
        System.out.println("2. View movement by ID");
        System.out.println("3. View movement history by SKU");
        System.out.println("4. View movements from the past N days");
        System.out.println("5. View movements by type");
        System.out.println("6. View movements sorted by timestamp");
        System.out.println("0. Back");
    }

    private void viewAllMovements() {
        printMovements(stockMovementService.getAllMovements());
    }

    private void viewMovementById() {
        String movementId = readRequiredLine("Movement ID: ");
        printMovement(
            stockMovementService.getMovementById(movementId)
        );
    }

    private void viewMovementHistoryBySku() {
        String sku = readRequiredLine("Product SKU: ");
        printMovements(
            stockMovementService.getProductMovementHistory(sku)
        );
    }

    private void viewMovementsByPastDays() {
        int days = readInt("Number of past days: ");

        if (days < 0) {
            System.out.println("Days cannot be negative.");
            return;
        }

        printMovements(
            stockMovementService.getMovementsByPastDays(days)
        );
    }

    private void viewMovementsByType() {
        StockMovementType type = readMovementType();
        printMovements(stockMovementService.getMovementsByType(type));
    }

    private void viewMovementsSorted() {
        SortOrder order = readSortOrder();
        printMovements(
            stockMovementService.getMovementsByTimestamp(order)
        );
    }

    private void printMovements(List<StockMovement> movements) {
        if (movements.isEmpty()) {
            System.out.println("No movements found.");
            return;
        }

        System.out.printf(
            "%-12s %-15s %-12s %8s %-20s %-30s%n",
            "ID",
            "Product SKU",
            "Type",
            "Qty",
            "Timestamp",
            "Remarks"
        );

        for (StockMovement movement : movements) {
            System.out.printf(
                "%-12s %-15s %-12s %8d %-20s %-30s%n",
                movement.getMovementId(),
                movement.getProductSku(),
                movement.getType(),
                movement.getQuantity(),
                movement.getTimestamp(),
                movement.getRemarks() == null
                    ? ""
                    : movement.getRemarks()
            );
        }
    }

    private void printMovement(StockMovement movement) {
        printMovements(List.of(movement));
    }

    private StockMovementType readMovementType() {
        while (true) {
            System.out.println("1. STOCK_IN");
            System.out.println("2. STOCK_OUT");

            int choice = readInt("Select type: ");

            if (choice == 1) {
                return StockMovementType.STOCK_IN;
            }

            if (choice == 2) {
                return StockMovementType.STOCK_OUT;
            }

            System.out.println("Invalid type.");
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
