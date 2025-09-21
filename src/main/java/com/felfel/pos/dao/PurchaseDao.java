package com.felfel.pos.dao;

import com.felfel.pos.entity.Purchase;
import com.felfel.pos.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO for Purchase entity. Responsible for recording and retrieving purchases.
 */
@SuppressWarnings("ALL")
public class PurchaseDao {
    private final Session session = HibernateUtil.getSessionFactory().openSession();


    /**
     * Record purchase.
     *
     * <p>Creates and persists a Purchase entity with the provided total and current timestamp.
     * Side effects: writes a new row to the purchases table.
     *
     * @param total the total amount to record for the purchase
     */
    public void recordPurchase(double total) {
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Purchase purchase = new Purchase();
            purchase.setTotal(total);
            purchase.setPurchaseDate(LocalDateTime.now());
            session.persist(purchase);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("❌ Error recording purchase.");
            e.printStackTrace();
        }
    }

    /**
     * Gets all purchases.
     *
     * @return list of Purchase entities or an empty list on error
     **/
    public List<Purchase> getAllPurchases() {
        try {
            return session.createQuery("FROM Purchase", Purchase.class).list();
        } catch (Exception e) {
            System.out.println("❌ Error fetching purchases.");
            e.printStackTrace();
            return List.of();
        }
    }

}