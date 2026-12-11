package com.oceanarium.util;

import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Fish;
import com.oceanarium.model.Rating;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            sessionFactory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Aquarium.class)
                .addAnnotatedClass(Fish.class)
                .addAnnotatedClass(Rating.class)
                .buildSessionFactory();
        }
        return sessionFactory;
    }

    public static void shutdown() {
        getSessionFactory().close();
    }
}