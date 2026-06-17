package com.caliber.models;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String login;
    private String password;
    private String fullName;
    private String phone;
    private String email;
    private String role;

    public User(String login, String password, String fullName, String phone, String email, String role) {
        this.id = "U" + System.currentTimeMillis();
        this.login = login;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.role = role;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public String getLogin() { return login; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getRole() { return role; }

    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(String role) { this.role = role; }

    public String getRoleDisplayName() {
        switch (role) {
            case "client": return "Клиент";
            case "barber": return "Мастер";
            case "owner": return "Владелец";
            default: return role;
        }
    }
}