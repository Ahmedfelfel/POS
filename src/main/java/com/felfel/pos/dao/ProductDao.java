package com.felfel.pos.dao;

import com.felfel.pos.entity.Product;
import com.felfel.pos.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.Collections;
import java.util.List;

/**
 * DAO for Product entity. Provides CRUD and query helpers.
 *
 * <p>Methods manage transactions internally and print errors to System.out if operations fail.
 */
@SuppressWarnings("ALL")
public class ProductDao {
    private final Session session = HibernateUtil.getSessionFactory().openSession();

    /**
     * Add product.
     *
     * @param name       product display name
     * @param price      unit price
     * @param quantity   initial stock quantity
     * @param categoryId id of the Category to associate (must exist)
     *
     * Side effects: persists a new Product row and links it to the category.
     */
    public void addProduct(String name, double price, int quantity, int categoryId) {
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product product = new Product();
            product.setName(name);
            product.setPrice(price);
            product.setQuantity(quantity);
            product.setCategory(session.find(com.felfel.pos.entity.Category.class, categoryId));
            session.persist(product);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("❌ Error adding product.");
            e.printStackTrace();
        }
    }

    /**
     * Update product.
     *
     * @param id          id of the product to update
     * @param newName     new name to set
     * @param newPrice    new price to set
     * @param newQuantity new stock quantity to set
     *
     * Behavior: merges changes if product exists, prints "Product not found." otherwise.
     */
    public void updateProduct(int id, String newName, double newPrice, int newQuantity) {
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product product = session.find(Product.class, id);
            if (product != null) {
                product.setName(newName);
                product.setPrice(newPrice);
                product.setQuantity(newQuantity);
                session.merge(product);
                tx.commit();
            } else {
                System.out.println("❌ Product not found.");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("❌ Error updating product.");
            e.printStackTrace();
        }
    }

    /**
     * Delete product.
     *
     * @param id id of the product to remove
     */
    public void deleteProduct(int id) {
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product product = session.find(Product.class, id);
            if (product != null) {
                session.remove(product);
                tx.commit();
            } else {
                System.out.println("❌ Product not found.");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("❌ Error deleting product.");
            e.printStackTrace();
        }
    }

    /**
     * Gets product by id.
     *
     * @param id product id to fetch
     * @return Product entity or null if not found or on error
     */
    public Product getProductById(int id) {
        try {
            return session.find(Product.class, id);
        } catch (Exception e) {
            System.out.println("❌ Error fetching product.");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Gets products by category.
     *
     * @param categoryId id of the category to query
     * @return list of products in the category or empty list on error
     */
    public List<Product> getProductsByCategory(int categoryId) {
        try {
            Query<Product> query = session.createQuery("FROM Product WHERE category.id = :categoryId", Product.class);
            query.setParameter("categoryId", categoryId);
            return query.getResultList();
        } catch (Exception e) {
            System.out.println("❌ Error fetching products by category.");
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * Gets all products.
     *
     * @return list of all Product entities or empty list on error
     */
    public List<Product> getAllProducts() {
        try {
            return session.createQuery("FROM Product", Product.class).list();
        } catch (Exception e) {
            System.out.println("❌ Error fetching all products.");
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}