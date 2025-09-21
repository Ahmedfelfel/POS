// Commit: Add Javadoc for CategoryDao describing each DAO operation, parameters and failure behavior.

package com.felfel.pos.dao;

import com.felfel.pos.entity.Category;
import com.felfel.pos.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.Collections;
import java.util.List;

/**
 * Data Access Object for Category entity.
 *
 * <p>Provides basic CRUD operations and queries for Category. Each method handles transactions and
 * logs to System.out on failures. The DAO uses a long-lived Session opened from HibernateUtil.
 *
 * <p>Note: session management (open/close) is done outside these methods; this simple app uses one session per DAO.
 */
@SuppressWarnings("ALL")
public class CategoryDao {
    private final Session session = HibernateUtil.getSessionFactory().openSession();

    /**
     * Add category.
     *
     * @param name the name of the category to create; must not be null (not validated here)
     *             Side effects: persists a new Category row to the DB.
     */
    public void addCategory(String name) {
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Category category = new Category();
            category.setName(name);
            session.persist(category);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("❌ Error adding category.");
            e.printStackTrace();
        }
    }

    /**
     * Update category.
     *
     * @param id      the id of the category to update
     * @param newName the new name to set
     *
     * Behavior:
     * - If the category exists it updates the name and merges the entity.
     * - If not found, prints a "not found" message.
     */
    public void updateCategory(int id, String newName) {
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Category category = session.find(Category.class, id);
            if (category != null) {
                category.setName(newName);
                session.merge(category);
                tx.commit();
            } else {
                System.out.println("❌ Category not found.");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("❌ Error updating category.");
            e.printStackTrace();
        }
    }

    /**
     * Delete category.
     *
     * @param id the id of the category to delete
     *
     * Behavior:
     * - Removes the category entity when found. This may cascade or fail depending on DB constraints if products exist.
     */
    public void deleteCategory(int id) {
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Category category = session.find(Category.class, id);
            if (category != null) {
                session.remove(category);
                tx.commit();
            } else {
                System.out.println("❌ Category not found.");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("❌ Error deleting category.");
            e.printStackTrace();
        }
    }

    /**
     * Gets all categories.
     *
     * @return list of all Category entities. Returns empty list on error.
     */
    public List<Category> getAllCategories() {
        try {
            Query<Category> query = session.createQuery("FROM Category", Category.class);
            return query.getResultList();
        } catch (Exception e) {
            System.out.println("❌ Error fetching categories.");
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * Gets category by id.
     *
     * @param id the id of the category to retrieve
     * @return the found Category or null if not found or on error.
     */
    public Category getCategoryById(int id) {
        try {
            return session.find(Category.class, id);
        } catch (Exception e) {
            System.out.println("❌ Error fetching category.");
            e.printStackTrace();
            return null;
        }
    }
}