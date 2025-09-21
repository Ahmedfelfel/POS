package com.felfel.pos.util;

import com.felfel.pos.entity.Category;
import com.felfel.pos.entity.Product;
import com.felfel.pos.entity.Purchase;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.FileInputStream;
import java.util.Properties;

public class HibernateUtil {
    private static final SessionFactory sessionFactory;

    static {
        try {
            Properties props = new Properties();
            props.load(new FileInputStream("db.properties"));

            // تحميل الخصائص إلى System properties قبل تحميل XML
            props.forEach((key, value) -> System.setProperty(key.toString(), value.toString()));

            Configuration configuration = new Configuration()
                    .configure("hibernate.cfg.xml") // الآن يقرأ placeholders من System properties
                    .addAnnotatedClass(Category.class)
                    .addAnnotatedClass(Product.class)
                    .addAnnotatedClass(Purchase.class);

            sessionFactory = configuration.buildSessionFactory();
        } catch (Exception e) {
            System.err.println("❌ Failed to initialize Hibernate SessionFactory.");
            e.printStackTrace();
            throw new ExceptionInInitializerError(e);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}