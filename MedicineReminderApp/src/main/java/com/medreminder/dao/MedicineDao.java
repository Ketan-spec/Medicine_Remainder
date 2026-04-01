package com.medreminder.dao;

import com.medreminder.entities.Medicine;
import com.medreminder.utils.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.Collections;
import java.util.List;

public class MedicineDao extends GenericDaoImpl<Medicine, Long> {

    public MedicineDao() {
        super(Medicine.class);
    }

    public List<Medicine> findByUserId(Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Medicine> query = session.createQuery("from Medicine m where m.user.id = :userId", Medicine.class);
            query.setParameter("userId", userId);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
