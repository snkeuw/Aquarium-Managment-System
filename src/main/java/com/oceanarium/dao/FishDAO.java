package com.oceanarium.dao;

import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Fish;
import com.oceanarium.model.FishCondition;
import com.oceanarium.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import jakarta.persistence.criteria.*;

public class FishDAO {

    public void save(Fish fish) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(fish);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void delete(Fish fish) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.delete(fish);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void update(Fish fish) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.update(fish);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public List<Fish> getByCondition(FishCondition condition) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Fish> cq = cb.createQuery(Fish.class);
        Root<Fish> root = cq.from(Fish.class);
        cq.where(cb.equal(root.get("condition"), condition));
        return session.createQuery(cq).list();
    }
    }

    public List<Fish> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Fish", Fish.class).list();
        }
    }

    public List<Fish> getByAquarium(Aquarium aquarium) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Fish where aquarium = :aq", Fish.class)
                .setParameter("aq", aquarium)
                .list();
        }
    }
}