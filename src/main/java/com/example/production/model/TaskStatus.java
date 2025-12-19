package com.example.production.model;

public enum TaskStatus {
    IN_PROGRESS("قيد التنفيذ"),
    COMPLETED("مكتملة"),
    CANCELED("ملغاة");

    private final String arabicLabel;

    TaskStatus(String arabicLabel) {
        this.arabicLabel = arabicLabel;
    }

    @Override
    public String toString() {
        return arabicLabel;
    }
}


