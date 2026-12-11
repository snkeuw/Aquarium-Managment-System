package com.oceanarium.dao;

import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Fish;
import com.oceanarium.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class AquariumDAO {

    public void save(Aquarium aquarium) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(aquarium);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void delete(Aquarium aquarium) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.delete(aquarium);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void update(Aquarium aquarium) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.update(aquarium);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public List<Aquarium> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Aquarium", Aquarium.class).list();
        }
    }

    public Aquarium getByName(String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Aquarium where aquariumName = :name", Aquarium.class)
                .setParameter("name", name)
                .uniqueResult();
        }
    }

    public List<Fish> getFishByAquariumHQL(Aquarium aquarium) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
        return session.createQuery(
            "from Fish f where f.aquarium = :aq", Fish.class)
            .setParameter("aq", aquarium)
            .list();
    }
}
}