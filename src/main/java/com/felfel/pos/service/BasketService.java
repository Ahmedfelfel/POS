package com.felfel.pos.service;

import com.felfel.pos.dao.ProductDao;
import com.felfel.pos.dao.PurchaseDao;
import com.felfel.pos.entity.Product;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import static com.felfel.pos.util.TablePrinter.*;

/**
 * BasketService manages an in-memory shopping basket for a POS session.
 *
 * <p>Responsibilities:
 * - Track products (Product -> quantity) that a customer intends to buy.
 * - Maintain a running total price for items in the basket.
 * - Validate availability against ProductDao when adding items.
 * - Persist a purchase record at checkout and update product stock.
 *
 * <p>Notes:
 * - This class is not synchronized; if used concurrently a calling wrapper must provide synchronization.
 * - All user-visible messages (System.out) are printed in the methods; tests needing silence should redirect output.
 */
@SuppressWarnings("ALL")
public class BasketService {
    /**
     * Map of products currently in the basket mapped to their requested quantities.
     * Key: Product entity reference (note: identity is by Product.equals/hashCode if overridden).
     * Value: integer quantity reserved in this basket instance.
     */
    private final Map<Product, Integer> basket = new HashMap<>();

    /**
     * Running total price of items currently in the basket.
     * This is computed incrementally when items are added/removed.
     */
    private double total = 0;

    /**
     * DAO used to fetch and update product persistent state (stock, etc.).
     * Single instance per BasketService.
     */
    private final ProductDao productDao = new ProductDao();

    /**
     * Add product to basket.
     *
     * <p>Behavior:
     * - Fetches Product by id from ProductDao.
     * - Validates available stock considering quantities already reserved in this basket.
     * - If there is enough stock, increases the basket quantity and increments total.
     * - Otherwise prints a warning and does nothing.
     *
     * @param productId         the product id to add; must exist in DB
     * @param requestedQuantity the requested positive quantity to add; non-positive values will be treated by logic (no explicit exception)
     */
// ✅ إضافة منتج للسلة
    public void addProductToBasket(int productId, int requestedQuantity) {
        try {
            Product product = productDao.getProductById(productId);
            if (product == null) {
                System.out.println("❌ المنتج غير موجود.");
                return;
            }

            int alreadyInBasket = getBasketQuantities().getOrDefault(productId, 0);
            int available = product.getQuantity() - alreadyInBasket;

            if (requestedQuantity > available) {
                System.out.printf("⚠️ الكمية المتاحة من %s هي %d فقط بعد خصم السلة.\n", product.getName(), available);
                return;
            }

            basket.put(product, alreadyInBasket + requestedQuantity);
            total += product.getPrice() * requestedQuantity;
            System.out.printf("✔ تمت إضافة %d × %s إلى السلة.\n", requestedQuantity, product.getName());
        } catch (Exception e) {
            System.out.println("❌ خطأ أثناء إضافة المنتج للسلة.");
            e.printStackTrace();
        }
    }

    /**
     * View basket.
     *
     * <p>Prints a formatted table of basket contents including each product id, name, unit price and reserved quantity,
     * followed by the current running total. If the basket is empty a message is printed instead.
     *
     * <p>Side effects: prints to System.out.
     */
// ✅ عرض محتويات السلة في جدول منسق
    public void viewBasket() {
        try {
            if (basket.isEmpty()) {
                System.out.println("🧺 السلة فارغة.");
                return;
            }

            System.out.println("\n🧾 محتويات السلة:");
            int[] widths = {6, 20, 10, 10};
            System.out.println(divider(widths));
            System.out.println(row(new String[]{"ID", "الاسم", "السعر", "الكمية"}, widths));
            System.out.println(divider(widths));

            for (Map.Entry<Product, Integer> entry : basket.entrySet()) {
                Product p = entry.getKey();
                int qty = entry.getValue();
                System.out.println(row(new String[]{
                        ltr(String.valueOf(p.getId())),
                        rtl(p.getName()),
                        ltr(String.format("%.2f", p.getPrice())),
                        ltr(String.valueOf(qty))
                }, widths));
            }

            System.out.println(divider(widths));
            System.out.printf("💰 الإجمالي: %s جنيه\n", ltr(String.format("%.2f", total)));
        } catch (Exception e) {
            System.out.println("❌ خطأ أثناء عرض السلة.");
            e.printStackTrace();
        }
    }

    /**
     * Delete product (or reduce quantity) from the basket.
     *
     * <p>Behavior:
     * - If the product id is not present in the basket, prints a message and returns.
     * - If quantityToRemove >= current reserved quantity the product is removed entirely from the basket and the total adjusted.
     * - Otherwise the reserved quantity is reduced by quantityToRemove and the total adjusted accordingly.
     *
     * @param productId        the product id to act on (lookup by Product.getId())
     * @param quantityToRemove the quantity to remove from the basket (if >= current reserved quantity the item is removed)
     */
// ✅ حذف منتج من السلة
    public void deleteProduct(int productId, int quantityToRemove) {
        try {
            Product target = basket.keySet().stream()
                    .filter(p -> p.getId() == productId)
                    .findFirst()
                    .orElse(null);

            if (target == null) {
                System.out.println("❌ المنتج غير موجود في السلة.");
                return;
            }

            int currentQty = basket.get(target);
            if (quantityToRemove >= currentQty) {
                basket.remove(target);
                total -= target.getPrice() * currentQty;
                System.out.printf("🗑️ تم حذف كل الكمية من %s.\n", target.getName());
            } else {
                basket.put(target, currentQty - quantityToRemove);
                total -= target.getPrice() * quantityToRemove;
                System.out.printf("➖ تم حذف %d × %s من السلة.\n", quantityToRemove, target.getName());
            }
        } catch (Exception e) {
            System.out.println("❌ خطأ أثناء حذف المنتج من السلة.");
            e.printStackTrace();
        }
    }

    /**
     * Checkout.
     *
     * <p>Behavior:
     * - If basket is empty prints a message and returns.
     * - Records a new Purchase record using PurchaseDao with the current total and timestamp.
     * - For each product in the basket reduces the persistent product quantity by the reserved amount (never negative).
     * - Prints a formatted invoice with each line item and final total.
     * - Clears the in-memory basket and resets the running total.
     *
     * <p>Side effects: updates persistent product quantities (ProductDao.updateProduct) and writes a Purchase record.
     */
// ✅ إنهاء البيع وطباعة الفاتورة وتعديل المخزون
    public void checkout() {
        try {
            if (basket.isEmpty()) {
                System.out.println("🧺 السلة فارغة. لا يوجد عملية شراء.");
                return;
            }

            new PurchaseDao().recordPurchase(total);

            String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
            System.out.println("\n🧾 الفاتورة:");
            System.out.println("🕒 التاريخ: " + ltr(formattedDate));

            int[] widths = {6, 20, 10, 10};
            System.out.println(divider(widths));
            System.out.println(row(new String[]{"ID", "الاسم", "السعر", "الكمية"}, widths));
            System.out.println(divider(widths));

            for (Map.Entry<Product, Integer> entry : basket.entrySet()) {
                Product p = entry.getKey();
                int qty = entry.getValue();

                Product dbProduct = productDao.getProductById(p.getId());
                int newQty = Math.max(0, dbProduct.getQuantity() - qty);
                productDao.updateProduct(p.getId(), dbProduct.getName(), dbProduct.getPrice(), newQty);

                System.out.println(row(new String[]{
                        ltr(String.valueOf(p.getId())),
                        p.getName(),
                        ltr(String.format("%.2f", p.getPrice())),
                        ltr(String.valueOf(qty))
                }, widths));
            }

            System.out.println(divider(widths));
            System.out.printf("💰 الإجمالي: %s جنيه\n", ltr(String.format("%.2f", total)));
            System.out.println("✅ تم إنهاء عملية الشراء.");

            clearBasket();
        } catch (Exception e) {
            System.out.println("❌ خطأ أثناء إنهاء الشراء.");
            e.printStackTrace();
        }
    }

    /**
     * Clear basket.
     *
     * <p>Removes all items from the in-memory basket and resets the running total to zero.
     * This does not affect persistent stock (i.e. it is a local cancellation).
     */
// ✅ تفريغ السلة
    public void clearBasket() {
        basket.clear();
        total = 0;
        System.out.println("🧺 تم تفريغ السلة.");
    }

    /**
     * Gets basket quantities.
     *
     * <p>Returns a simplified mapping productId -> reserved quantity useful for other UI/services
     * that need to know how much of each product is currently reserved in this basket.
     *
     * @return a Map keyed by product id with reserved integer quantities (never null). Empty map if basket is empty.
     */
// ✅ حساب الكميات المحجوزة في السلة (للطباعة اللحظية)
    public Map<Integer, Integer> getBasketQuantities() {
        Map<Integer, Integer> map = new HashMap<>();
        for (Map.Entry<Product, Integer> entry : basket.entrySet()) {
            map.put(entry.getKey().getId(), entry.getValue());
        }
        return map;
    }
}