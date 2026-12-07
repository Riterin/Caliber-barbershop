package com.caliber.models;

public enum AppointmentStatus {
    ОЖИДАЕТ("ожидает"),
    ЗАВЕРШЕНА("завершена"),
    ОПЛАЧЕНА("оплачена"),
    ОТМЕНЕНА("отменена");

    private final String title;

    AppointmentStatus(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public static AppointmentStatus fromTitle(String title) {
        for (AppointmentStatus s : values()) {
            if (s.title.equals(title)) return s;
        }
        throw new IllegalArgumentException("Неизвестный статус: " + title);
    }
}