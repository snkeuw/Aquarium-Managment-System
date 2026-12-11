package com.oceanarium.dao;

import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Rating;
import com.oceanarium.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class RatingDAO {

    public void save(Rating rating) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(rating);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public List<Rating> getByAquarium(Aquarium aquarium) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Rating where aquarium = :aq", Rating.class)
                .setParameter("aq", aquarium)
                .list();
        }
    }

    public double getAverage(Aquarium aquarium) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Double avg = session.createQuery(
                "select avg(r.value) from Rating r where r.aquarium = :aq", Double.class)
                .setParameter("aq", aquarium)
                .uniqueResult();
            return avg != null ? avg : 0.0;
        }
    }

    public long getCount(Aquarium aquarium) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                "select count(r) from Rating r where r.aquarium = :aq", Long.class)
                .setParameter("aq", aquarium)
                .uniqueResult();
        }
    }
}