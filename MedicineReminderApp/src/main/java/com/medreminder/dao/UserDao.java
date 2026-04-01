package com.medreminder.dao;

import com.medreminder.entities.User;
import com.medreminder.utils.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;

public class UserDao extends GenericDaoImpl<User, Long> {

    public UserDao() {
        super(User.class);
    }

    public User findByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("from User where email = :email", User.class);
            query.setParameter("email", email);
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
