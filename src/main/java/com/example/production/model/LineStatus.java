package com.example.production.model;

public enum LineStatus {
    ACTIVE("نشط"),
    STOPPED("متوقف"),
    MAINTENANCE("صيانة");

    private final String arabicLabel;

    LineStatus(String arabicLabel) {
        this.arabicLabel = arabicLabel;
    }

    @Override
    public String toString() {
        return arabicLabel;
    }
}


