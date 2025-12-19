package com.example.production;

import com.example.production.service.InventoryService;
import com.example.production.service.ProductionLineService;
import com.example.production.service.TaskService;

public class AppContext {

    private final InventoryService inventoryService;
    private final ProductionLineService lineService;
    private final TaskService taskService;

    public AppContext() {
        this.inventoryService = new InventoryService("inventory.txt");
        this.lineService = new ProductionLineService();
        this.taskService = new TaskService(inventoryService, lineService);

        // Wire services together for persistence
        this.inventoryService.setLineService(lineService);
        this.inventoryService.setTaskService(taskService);

        // Load all existing data (raw materials, finished products, lines, tasks) from the file
        this.inventoryService.loadAllFromFile();
    }

    public InventoryService getInventoryService() {
        return inventoryService;
    }

    public ProductionLineService getLineService() {
        return lineService;
    }

    public TaskService getTaskService() {
        return taskService;
    }
}


