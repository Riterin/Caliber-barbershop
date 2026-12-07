package com.caliber.models;

import java.io.Serializable;

public class Client implements Serializable {
    private static final long serialVersionUID = 2L;

    private String id;
    private String fullName;
    private String phone;
    private String email;
    private String birthDate;
    private String firstVisitDate;

    /** Конструктор для нового клиента: дата первого визита = сегодня. */
    public Client(String id, String fullName, String phone, String email, String birthDate) {
        this(id, fullName, phone, email, birthDate, java.time.LocalDate.now().toString());
    }

    /** Конструктор для чтения из БД. */
    public Client(String id, String fullName, String phone, String email,
                  String birthDate, String firstVisitDate) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.birthDate = birthDate;
        this.firstVisitDate = firstVisitDate != null
                ? firstVisitDate : java.time.LocalDate.now().toString();
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getBirthDate() { return birthDate; }
    public String getFirstVisitDate() { return firstVisitDate; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
}