package com.felfel.pos.service;

import com.felfel.pos.dao.PurchaseDao;
import com.felfel.pos.entity.Purchase;
import com.felfel.pos.util.TablePrinter;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

import static com.felfel.pos.util.TablePrinter.*;

/**
 * MenuService orchestrates the top-level command-line menus of the POS application.
 *
 * <p>It delegates inventory and basket actions to InventoryService and BasketService respectively.
 * Methods are interactive and print to System.out; they use the provided Scanner for user input.
 */
public class MenuService {
    private final InventoryService inventoryService;
    private final BasketService basketService;
    private final Scanner scanner;

    /**
     * Constructs a MenuService.
     *
     * @param inventoryService injected InventoryService used for stock operations
     * @param basketService    injected BasketService used to manage the current sale
     * @param scanner          Scanner used for interactive input (shared across menus)
     */
    public MenuService(InventoryService inventoryService, BasketService basketService, Scanner scanner) {
        this.inventoryService = inventoryService;
        this.basketService = basketService;
        this.scanner = scanner;
    }

    /**
     * Main menu.
     *
     * <p>Interactive loop presenting top-level options: selling, inventory, viewing purchases, or exit.
     */
    public void mainMenu() {
        while (true) {
            System.out.println("\n📋 القائمة الرئيسية:");
            System.out.println("1. البيع");
            System.out.println("2. إدارة المخزون");
            System.out.println("3. عرض الفواتير");
            System.out.println("4. خروج");

            int choice = scanner.nextInt();
            switch (choice) {
                case 1 -> sellMenu();
                case 2 -> inventoryService.inventoryMenu(scanner);
                case 3 -> showAllPurchases();
                case 4 -> {
                    System.out.println("👋 تم الخروج من النظام.");
                    return;
                }
                default -> System.out.println("❌ اختيار غير صحيح.");
            }
        }
    }

    /**
     * Sell menu.
     *
     * <p>Starts a selling session: ensures there is stock, shows a summary, and lets user pick a category to sell from.
     * Returns to the main menu when the user chooses to do so.
     */
    public void sellMenu() {
        if (inventoryService.isStockEmpty()) {
            System.out.println("⚠️ لا يوجد أصناف أو منتجات في المخزون.");
            return;
        }

        System.out.println("\n📦 نبذة عن المخزون:");
        inventoryService.displayStockSummary();

        while (true) {
            inventoryService.checkCategories();
            System.out.print("📂 اختر ID الصنف لبدء البيع أو 0 للرجوع: ");
            int categoryId = scanner.nextInt();
            if (categoryId == 0) return;

            boolean exitToMain = sellFromCategory(categoryId);
            if (exitToMain) return;
        }
    }

    private boolean sellFromCategory(int categoryId) {
        while (true) {
            inventoryService.checkProducts(categoryId, basketService.getBasketQuantities());

            System.out.println("\n🛒 البيع من هذا الصنف:");
            System.out.println("1. إضافة منتج للسلة");
            System.out.println("2. عرض السلة");
            System.out.println("3. حذف منتج من السلة");
            System.out.println("4. إنهاء البيع وطباعة الفاتورة");
            System.out.println("5. الرجوع لاختيار صنف آخر");

            int choice = scanner.nextInt();
            switch (choice) {
                case 1 -> {
                    System.out.print("📦 أدخل ID المنتج: ");
                    int productId = scanner.nextInt();
                    System.out.print("🔢 الكمية: ");
                    int qty = scanner.nextInt();
                    basketService.addProductToBasket(productId, qty);
                }
                case 2 -> basketService.viewBasket();
                case 3 -> {
                    System.out.print("🗑️ أدخل ID المنتج للحذف: ");
                    int productId = scanner.nextInt();
                    System.out.print("🔢 الكمية للحذف: ");
                    int qty = scanner.nextInt();
                    basketService.deleteProduct(productId, qty);
                }
                case 4 -> {
                    basketService.checkout();
                    return true;
                }
                case 5 -> {
                    System.out.println("🔙 الرجوع لاختيار صنف آخر...");
                    return false;
                }
                default -> System.out.println("❌ اختيار غير صحيح.");
            }
        }
    }

    private void showAllPurchases() {
        PurchaseDao purchaseDao = new PurchaseDao();
        List<Purchase> purchases = purchaseDao.getAllPurchases();

        if (purchases.isEmpty()) {
            System.out.println("⚠️ لا توجد فواتير مسجلة.");
            return;
        }

        System.out.println("\n📜 الفواتير المسجلة:");
        int[] widths = {5, 8, 20};
        String divider = divider(widths);
        System.out.println(divider);
        System.out.println(row(new String[]{"ID", "التاريخ ", "الإجمالي"}, widths));
        System.out.println(divider);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        for (Purchase p : purchases) {
            String id = ltr(String.valueOf(p.getId()));
            String date = ltr(p.getPurchaseDate().format(formatter));
            String total = ltr(String.format("%.2f", p.getTotal()));
            System.out.println(row(new String[]{id,total , date}, widths));
        }

        System.out.println(divider);
        System.out.print("\n🔙 اضغط Enter للرجوع...");
        scanner.nextLine();
        scanner.nextLine();
    }
}