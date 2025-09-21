package com.felfel.pos;

import com.felfel.pos.service.InventoryService;
import com.felfel.pos.service.BasketService;
import com.felfel.pos.service.MenuService;

import java.util.Scanner;

/**
 * The type Main.
 */
public class Main {
    /**
     *  The entry point of application.
     *
     * @param args args
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        InventoryService inventoryService = new InventoryService();
        BasketService basketService = new BasketService();
        MenuService menuService = new MenuService(inventoryService, basketService, scanner);

        menuService.mainMenu();
    }
}