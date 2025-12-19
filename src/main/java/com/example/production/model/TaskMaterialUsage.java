package com.example.production.model;

/**
 * Represents the usage of a specific raw material in a task
 * with the required quantity.
 */
public class TaskMaterialUsage {

    private RawMaterial material;
    private int quantity;

    public TaskMaterialUsage(RawMaterial material, int quantity) {
        this.material = material;
        this.quantity = quantity;
    }

    public RawMaterial getMaterial() {
        return material;
    }

    public void setMaterial(RawMaterial material) {
        this.material = material;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}


