package com.example.production.service;

import com.example.production.model.FinishedProduct;
import com.example.production.model.LineStatus;
import com.example.production.model.ProductionLine;
import com.example.production.model.RawMaterial;
import com.example.production.model.Task;
import com.example.production.model.TaskMaterialUsage;
import com.example.production.model.TaskStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskService {

    private final List<Task> tasks = new ArrayList<>();
    private final InventoryService inventoryService;
    private final ProductionLineService lineService;

    public TaskService(InventoryService inventoryService, ProductionLineService lineService) {
        this.inventoryService = inventoryService;
        this.lineService = lineService;
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    void clearTasks() {
        tasks.clear();
    }

    public int generateTaskId() {
        return tasks.stream()
                .mapToInt(Task::getId)
                .max()
                .orElse(0) + 1;
    }

    public void addTask(Task task) {
        TaskStatus initialStatus = task.getStatus();
        // Temporarily set to CANCELED so that changeTaskStatus can apply side effects
        task.setStatus(TaskStatus.CANCELED);

        tasks.add(task);
        ProductionLine line = task.getProductionLine();
        if (line != null) {
            line.getTasks().add(task);
            lineService.updateStatusFromTasks(line);
        }

        if (initialStatus != null && initialStatus != TaskStatus.CANCELED) {
            changeTaskStatus(task, initialStatus);
        } else {
            // Persist the newly added task even if it stays in the CANCELED state
            inventoryService.saveToFile();
        }
    }

    /**
     * Used only when loading data from the text file.
     * Adds a task without applying any side effects on inventory or line status.
     */
    void addTaskFromFile(Task task) {
        tasks.add(task);
        ProductionLine line = task.getProductionLine();
        if (line != null) {
            line.getTasks().add(task);
        }
    }

    public void changeTaskStatus(Task task, TaskStatus newStatus) throws IllegalStateException {
        TaskStatus oldStatus = task.getStatus();
        if (oldStatus == newStatus) {
            return;
        }

        List<TaskMaterialUsage> usages = task.getMaterials();

        // When starting execution, consume raw materials if available
        if (newStatus == TaskStatus.IN_PROGRESS && usages != null && !usages.isEmpty()) {
            // First, validate quantities for all materials
            for (TaskMaterialUsage usage : usages) {
                RawMaterial material = usage.getMaterial();
                int neededQty = usage.getQuantity();
                if (material == null || neededQty <= 0) {
                    continue;
                }
                if (material.getQuantity() < neededQty) {
                    throw new IllegalStateException(
                            "لا توجد كمية كافية من المادة الخام (" + material.getName() + ") في المخزون لهذه المهمة."
                    );
                }
            }

            // Then, consume quantities
            for (TaskMaterialUsage usage : usages) {
                RawMaterial material = usage.getMaterial();
                int neededQty = usage.getQuantity();
                if (material == null || neededQty <= 0) {
                    continue;
                }
                inventoryService.updateRawMaterialQuantity(material, material.getQuantity() - neededQty);
            }
        }

        // When completed, add finished products to inventory
        if (newStatus == TaskStatus.COMPLETED) {
            FinishedProduct product = inventoryService.findFinishedProductByName(task.getProductName())
                    .orElseGet(() -> {
                        FinishedProduct fp = new FinishedProduct(
                                inventoryService.generateFinishedProductId(),
                                task.getProductName(),
                                0
                        );
                        inventoryService.addFinishedProduct(fp);
                        return fp;
                    });

            int producedQty = Math.max(0, task.getProducedQuantity());
            int newQty = product.getQuantity() + producedQty;
            inventoryService.updateFinishedProductQuantity(product, newQty);
        }

        task.setStatus(newStatus);

        ProductionLine line = task.getProductionLine();
        if (line != null) {
            if (newStatus == TaskStatus.IN_PROGRESS) {
                line.setStatus(LineStatus.ACTIVE);
            } else {
                lineService.updateStatusFromTasks(line);
            }
        }

        // Persist the new task status and any related inventory/line changes
        inventoryService.saveToFile();
    }
}


