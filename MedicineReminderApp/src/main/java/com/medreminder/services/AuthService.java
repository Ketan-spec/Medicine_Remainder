package com.medreminder.services;

import com.medreminder.dao.UserDao;
import com.medreminder.entities.User;
import com.medreminder.utils.PasswordUtil;

public class AuthService {

    private final UserDao userDao;

    public AuthService() {
        this.userDao = new UserDao();
    }

    public User registerUser(String name, String email, String password) {
        if (userDao.findByEmail(email) != null) {
            System.out.println("User with this email already exists.");
            return null;
        }

        String hashedPassword = PasswordUtil.hashPassword(password);
        User newUser = new User(name, email, hashedPassword);
        userDao.save(newUser);
        
        System.out.println("Registration successful.");
        return newUser;
    }

    public User loginUser(String email, String password) {
        User user = userDao.findByEmail(email);
        
        if (user != null && PasswordUtil.checkPassword(password, user.getPassword())) {
            System.out.println("Login successful.");
            return user;
        } else {
            System.out.println("Invalid email or password.");
            return null;
        }
    }
}
