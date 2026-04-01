package com.medreminder.dao;

import com.medreminder.entities.Reminder;
import com.medreminder.utils.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.Collections;
import java.util.List;

public class ReminderDao extends GenericDaoImpl<Reminder, Long> {

    public ReminderDao() {
        super(Reminder.class);
    }

    public List<Reminder> findByMedicineId(Long medicineId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Reminder> query = session.createQuery("from Reminder r where r.medicine.id = :medicineId order by r.reminderTime asc", Reminder.class);
            query.setParameter("medicineId", medicineId);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public List<Reminder> findByUserId(Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Reminder> query = session.createQuery("from Reminder r where r.medicine.user.id = :userId order by r.reminderTime asc", Reminder.class);
            query.setParameter("userId", userId);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
