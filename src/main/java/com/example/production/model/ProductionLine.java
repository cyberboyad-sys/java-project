package com.example.production.model;

import java.util.ArrayList;
import java.util.List;

public class ProductionLine {
    private int id;
    private String name;
    private LineStatus status;
    private final List<Task> tasks = new ArrayList<>();

    public ProductionLine(int id, String name, LineStatus status) {
        this.id = id;
        this.name = name;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LineStatus getStatus() {
        return status;
    }

    public void setStatus(LineStatus status) {
        this.status = status;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    @Override
    public String toString() {
        return name + " (#" + id + ")";
    }
}


