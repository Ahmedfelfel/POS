package com.felfel.pos.service;

import com.felfel.pos.dao.CategoryDao;
import com.felfel.pos.dao.ProductDao;
import com.felfel.pos.entity.Category;
import com.felfel.pos.entity.Product;


import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static com.felfel.pos.util.TablePrinter.*;

/**
 * InventoryService provides interactive console operations to inspect and manage categories and products.
 *
 * <p>It uses CategoryDao and ProductDao for persistence and prints results to System.out. Methods that accept
 * a Scanner will block waiting for user input and are designed for CLI use.
 */
@SuppressWarnings("ALL")
public class InventoryService {
    private final CategoryDao categoryDao = new CategoryDao();
    private final ProductDao productDao = new ProductDao();

    /**
     * Inventory menu.
     *
     * @param scanner the scanner
     */
    public void inventoryMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n📦 إدارة المخزون:");
            System.out.println("1. عرض الأصناف");
            System.out.println("2. تعديل الأصناف");
            System.out.println("3. تعديل المنتجات");
            System.out.println("4. رجوع");

            int choice = scanner.nextInt();
            switch (choice) {
                case 1 -> checkCategories();
                case 2 -> modifyCategories(scanner);
                case 3 -> modifyProductsMenu(scanner);
                case 4 -> {
                    System.out.println("🔙 الرجوع للقائمة الرئيسية...");
                    return;
                }
                default -> System.out.println("❌ اختيار غير صحيح.");
            }
        }
    }

    /**
     * Is stock empty boolean.
     *
     * @return the boolean
     */
    public boolean isStockEmpty() {
        List<Category> categories = categoryDao.getAllCategories();
        if (categories.isEmpty()) return true;

        for (Category category : categories) {
            List<Product> products = productDao.getProductsByCategory(category.getId());
            if (!products.isEmpty()) return false;
        }
        return true;
    }

    /**
     * Check categories.
     *
     * <p>Prints a table of all categories. If none exist prints a warning.
     */
    public void checkCategories() {
        try {
            List<Category> categories = categoryDao.getAllCategories();
            if (categories.isEmpty()) {
                System.out.println("⚠️ لا توجد أصناف.");
                return;
            }

            System.out.println("\n📦 الأصناف:");
            int[] widths = {6, 20};
            System.out.println(divider(widths));
            System.out.println(row(new String[]{"ID", "الاسم"}, widths));
            System.out.println(divider(widths));

            for (Category category : categories) {
                System.out.println(row(new String[]{
                        ltr(String.valueOf(category.getId())),
                        category.getName()
                }, widths));
            }

            System.out.println(divider(widths));
        } catch (Exception e) {
            System.out.println("❌ خطأ في عرض الأصناف.");
            //noinspection CallToPrintStackTrace
            e.printStackTrace();
        }
    }

    /**
     * Check products.
     *
     * <p>Prints a table of products for the provided category id showing id, name, price and stock.
     *
     * @param categoryId the id of the category whose products to list
     */
    public void checkProducts(int categoryId) {
        try {
            List<Product> products = productDao.getProductsByCategory(categoryId);
            if (products.isEmpty()) {
                System.out.println("⚠️ لا توجد منتجات في هذا الصنف.");
                return;
            }

            System.out.println("\n📦 المنتجات:");
            int[] widths = {4, 15, 7, 15};
            System.out.println(divider(widths));
            System.out.println(row(new String[]{"ID", "المتاح", "السعر", "   الاسم   "}, widths));
            System.out.println(divider(widths));

            for (Product product : products) {
                System.out.println(row(new String[]{
                        ltr(String.valueOf(product.getId())),
                        rtl(product.getName()),
                        ltr(String.format("%.2f", product.getPrice())),
                        ltr(String.valueOf(product.getQuantity()))
                }, widths));
            }

            System.out.println(divider(widths));
        } catch (Exception e) {
            System.out.println("❌ خطأ في عرض المنتجات.");
            e.printStackTrace();
        }
    }

    /**
     * Check products with basket reservations taken into account.
     *
     * <p>For each product computes available = product.quantity - reserved and prints available quantities
     * so a seller won't reserve more than is available given the current basket state.
     *
     * @param categoryId       the category id to examine
     * @param basketQuantities mapping of productId -> reserved quantity in the active basket
     */
    public void checkProducts(int categoryId, Map<Integer, Integer> basketQuantities) {
        try {
            List<Product> products = productDao.getProductsByCategory(categoryId);
            if (products.isEmpty()) {
                System.out.println("⚠️ لا تو��د منتجات في هذا الصنف.");
                return;
            }

            System.out.println("\n📦 المنتجات المتاحة للبيع:");
            int[] widths = {4, 15, 7, 10};
            System.out.println(divider(widths));
            System.out.println(row(new String[]{"ID", "المتاح", "السعر", "   الاسم   "}, widths));
            System.out.println(divider(widths));

            for (Product product : products) {
                int reserved = basketQuantities.getOrDefault(product.getId(), 0);
                int available = Math.max(0, product.getQuantity() - reserved);

                System.out.println(row(new String[]{
                        ltr(String.valueOf(product.getId())),
                        rtl(product.getName()),
                        ltr(String.format("%.2f", product.getPrice())),
                        ltr(String.valueOf(available))
                }, widths));
            }

            System.out.println(divider(widths));
        } catch (Exception e) {
            System.out.println("❌ خطأ في عرض المنتجات.");
            e.printStackTrace();
        }
    }

    /**
     * Display stock summary.
     *
     * <p>Prints a concise per-category summary (number of products and total quantity).
     * No return value, side effects only to System.out.
     */
    public void displayStockSummary() {
        List<Category> categories = categoryDao.getAllCategories();
        if (categories.isEmpty()) {
            System.out.println("⚠️ لا توجد أصناف.");
            return;
        }

        System.out.println("\n📊 ملخص المخزون:");
        for (Category category : categories) {
            List<Product> products = productDao.getProductsByCategory(category.getId());
            int totalQty = products.stream().mapToInt(Product::getQuantity).sum();
            System.out.printf("🗂️ %s - عدد المنتجات: %d - إجمالي الكمية: %d%n",
                    category.getName(), products.size(), totalQty);
        }
    }

    /**
     * Modify categories.
     *
     * <p>An interactive loop that lets the user create, delete or rename categories via the provided Scanner.
     *
     * @param scanner the Scanner used to read user input (must be non-null)
     */
    public void modifyCategories(Scanner scanner) {
        while (true) {
            System.out.println("\n🛠️ تعديل الأصناف:");
            System.out.println("1. إضافة صنف");
            System.out.println("2. حذف صنف");
            System.out.println("3. تعديل اسم صنف");
            System.out.println("4. رجوع");

            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 -> {
                    System.out.print("📝 اسم الص��ف: ");
                    String name = scanner.nextLine();
                    categoryDao.addCategory(name);
                    System.out.println("✔️ تم إضافة الصنف.");
                }
                case 2 -> {
                    checkCategories();
                    System.out.print("🗑️ ID الصنف للحذف: ");
                    int id = scanner.nextInt();
                    categoryDao.deleteCategory(id);
                    System.out.println("✔️ تم حذف الصنف.");
                }
                case 3 -> {
                    checkCategories();
                    System.out.print("✏️ ID الصنف للتعديل: ");
                    int id = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("🔤 الاسم الجديد: ");
                    String newName = scanner.nextLine();
                    categoryDao.updateCategory(id, newName);
                    System.out.println("✔️ تم تعديل اسم الصنف.");
                }
                case 4 -> {
                    System.out.println("🔙 الرجوع...");
                    return;
                }
                default -> System.out.println("❌ اختيار غير صحيح.");
            }
        }
    }

    /**
     * Modify products menu.
     *
     * @param scanner the scanner
     */
    public void modifyProductsMenu(Scanner scanner) {
        while (true) {
            checkCategories();
            System.out.print("📂 اختر ID الصنف لتعديل منتجاته أو 0 للرجوع: ");
            int categoryId = scanner.nextInt();
            if (categoryId == 0) return;

            productEditMenu(scanner, categoryId);
        }
    }

    private void productEditMenu(Scanner scanner, int categoryId) {
        while (true) {
            System.out.println("\n🛠️ تعديل منتجات الصنف:");
            System.out.println("1. عرض المنتجات");
            System.out.println("2. إضافة منتج");
            System.out.println("3. تعديل منتج");
            System.out.println("4. حذف منتج");
            System.out.println("5. رجوع");

            int action = scanner.nextInt();
            switch (action) {
                case 1 -> checkProducts(categoryId);
                case 2 -> addProduct(scanner, categoryId);
                case 3 -> updateProduct(scanner, categoryId);
                case 4 -> deleteProduct(scanner, categoryId);
                case 5 -> {
                    System.out.println("🔙 الرجوع لقائمة اختيار الصنف...");
                    return;
                }
                default -> System.out.println("❌ اختيار غير صحيح.");
            }
        }
    }

    private void addProduct(Scanner scanner, int categoryId) {
        scanner.nextLine();
        System.out.print("📝 اسم المنتج: ");
        String name = scanner.nextLine();
        System.out.print("💰 السعر: ");
        double price = scanner.nextDouble();
        System.out.print("📦 الكمية: ");
        int quantity = scanner.nextInt();

        productDao.addProduct(name, price, quantity, categoryId);
        System.out.println("✔️ تم إضافة المنتج.");
    }

    private void updateProduct(Scanner scanner, int categoryId) {
        checkProducts(categoryId);
        System.out.print("✏️ ID المنتج للتعديل: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        System.out.print("🔤 الاسم الجديد: ");
        String name = scanner.nextLine();
        System.out.print("💰 السعر الجديد: ");
        double price = scanner.nextDouble();
        System.out.print("📦 الكمية الجديدة: ");
        int quantity = scanner.nextInt();

        productDao.updateProduct(id, name, price, quantity);
        System.out.println("✔️ تم تعديل المنتج.");
    }

    private void deleteProduct(Scanner scanner, int categoryId) {
        checkProducts(categoryId);
        System.out.print("🗑️ ID المنتج للحذف: ");
        int id = scanner.nextInt();
        productDao.deleteProduct(id);
        System.out.println("✔️ تم حذف المنتج بنجاح.");
    }
}

