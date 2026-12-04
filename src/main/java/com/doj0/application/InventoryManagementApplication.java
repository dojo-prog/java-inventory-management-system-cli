package com.doj0.application;

import java.util.Scanner;

import com.doj0.repository.ProductRepository;
import com.doj0.repository.StockMovementRepository;
import com.doj0.service.ProductService;
import com.doj0.service.StockMovementService;
import com.doj0.ui.MainMenu;
import com.doj0.ui.ProductMenu;
import com.doj0.ui.StockMovementMenu;
import com.doj0.validation.ProductValidator;

public class InventoryManagementApplication {

    public static void run() {
        Scanner scanner = new Scanner(System.in);

        ProductRepository productRepository = new ProductRepository();
        StockMovementRepository movementRepository =
            new StockMovementRepository();

        StockMovementService stockMovementService =
            new StockMovementService(movementRepository);

        ProductService productService = new ProductService(
            productRepository,
            stockMovementService,
            new ProductValidator()
        );

        ProductMenu productMenu =
            new ProductMenu(scanner, productService);

        StockMovementMenu stockMovementMenu =
            new StockMovementMenu(scanner, stockMovementService);

        MainMenu mainMenu = new MainMenu(
            scanner,
            productMenu,
            stockMovementMenu,
            productService
        );

        mainMenu.show();
    }
}
