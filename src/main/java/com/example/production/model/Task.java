package com.example.production.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Task {
    private int id;
    private String productName;
    /**
     * List of raw materials used in this task with their required quantities.
     */
    private List<TaskMaterialUsage> materials = new ArrayList<>();
    private String customer;
    private LocalDate startDate;
    private LocalDate deliveryDate;
    private TaskStatus status;
    private ProductionLine productionLine;
    /**
     * Quantity of finished products produced by this task.
     */
    private int producedQuantity;

    public Task(int id,
                String productName,
                List<TaskMaterialUsage> materials,
                String customer,
                LocalDate startDate,
                LocalDate deliveryDate,
                TaskStatus status,
                ProductionLine productionLine,
                int producedQuantity) {
        this.id = id;
        this.productName = productName;
        if (materials != null) {
            this.materials = new ArrayList<>(materials);
        }
        this.customer = customer;
        this.startDate = startDate;
        this.deliveryDate = deliveryDate;
        this.status = status;
        this.productionLine = productionLine;
        this.producedQuantity = producedQuantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public List<TaskMaterialUsage> getMaterials() {
        return materials;
    }

    public void setMaterials(List<TaskMaterialUsage> materials) {
        this.materials = materials != null ? new ArrayList<>(materials) : new ArrayList<>();
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public ProductionLine getProductionLine() {
        return productionLine;
    }

    public void setProductionLine(ProductionLine productionLine) {
        this.productionLine = productionLine;
    }

    public int getProducedQuantity() {
        return producedQuantity;
    }

    public void setProducedQuantity(int producedQuantity) {
        this.producedQuantity = producedQuantity;
    }

    @Override
    public String toString() {
        return "Task #" + id + " - " + productName;
    }
}

