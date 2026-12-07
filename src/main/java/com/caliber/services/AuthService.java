package com.caliber.services;

import com.caliber.models.User;

import java.util.List;
import com.caliber.models.*;

public class AuthService {
    private static AuthService instance;

    private AuthService() {}

    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public User authenticate(String login, String password) {
        List<User> users = DataStorage.getInstance().getUsers();
        for (User user : users) {
            if (user.getLogin().equals(login) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public boolean register(User newUser) {
        List<User> users = DataStorage.getInstance().getUsers();
        for (User user : users) {
            if (user.getLogin().equals(newUser.getLogin())) {
                return false;
            }
        }
        users.add(newUser);
        DataStorage.getInstance().saveAll();
        return true;
    }

    public List<User> getAllUsers() {
        return DataStorage.getInstance().getUsers();
    }

    public boolean deleteUser(String login) {
        List<User> users = DataStorage.getInstance().getUsers();
        User toRemove = null;
        for (User u : users) {
            if (u.getLogin().equals(login)) {
                toRemove = u;
                break;
            }
        }
        if (toRemove != null) {
            users.remove(toRemove);
            DataStorage.getInstance().saveAll();
            return true;
        }
        return false;
    }
}