package com.example.production.service;

import com.example.production.model.FinishedProduct;
import com.example.production.model.LineStatus;
import com.example.production.model.ProductionLine;
import com.example.production.model.RawMaterial;
import com.example.production.model.Task;
import com.example.production.model.TaskMaterialUsage;
import com.example.production.model.TaskStatus;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InventoryService {

    private final List<RawMaterial> rawMaterials = new ArrayList<>();
    private final List<FinishedProduct> finishedProducts = new ArrayList<>();
    private final Path inventoryFile;

    // References to other services so that we can load/save lines and tasks
    private ProductionLineService lineService;
    private TaskService taskService;

    public InventoryService(String fileName) {
        this.inventoryFile = Paths.get(fileName);
    }

    public void setLineService(ProductionLineService lineService) {
        this.lineService = lineService;
    }

    public void setTaskService(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Load all data (raw materials, finished products, production lines, and tasks)
     * from the shared text file.
     */
    public void loadAllFromFile() {
        rawMaterials.clear();
        finishedProducts.clear();
        if (lineService != null) {
            lineService.clearLines();
        }
        if (taskService != null) {
            taskService.clearTasks();
        }

        if (!Files.exists(inventoryFile)) {
            return;
        }

        Map<Integer, RawMaterial> rawById = new HashMap<>();
        Map<Integer, ProductionLine> lineById = new HashMap<>();
        List<String[]> taskRecords = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(inventoryFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length < 1) {
                    continue;
                }
                switch (parts[0]) {
                    case "RAW" -> parseRaw(parts, rawById);
                    case "FIN" -> parseFinished(parts);
                    case "LINE" -> parseLine(parts, lineById);
                    case "TASK" -> taskRecords.add(parts);
                    default -> {
                        // ignore unknown
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Now that all raw materials and lines have been loaded, we can safely create tasks.
        for (String[] parts : taskRecords) {
            parseTask(parts, rawById, lineById);
        }
    }

    public List<RawMaterial> getRawMaterials() {
        return Collections.unmodifiableList(rawMaterials);
    }

    public List<FinishedProduct> getFinishedProducts() {
        return Collections.unmodifiableList(finishedProducts);
    }

    public int generateRawMaterialId() {
        return rawMaterials.stream()
                .mapToInt(RawMaterial::getId)
                .max()
                .orElse(0) + 1;
    }

    public int generateFinishedProductId() {
        return finishedProducts.stream()
                .mapToInt(FinishedProduct::getId)
                .max()
                .orElse(0) + 1;
    }

    public void addRawMaterial(RawMaterial material) {
        rawMaterials.add(material);
        saveToFile();
    }

    public void removeRawMaterial(RawMaterial material) {
        rawMaterials.remove(material);
        saveToFile();
    }

    public void addFinishedProduct(FinishedProduct product) {
        finishedProducts.add(product);
        saveToFile();
    }

    /**
     * Save all data (raw materials, finished products, production lines, and tasks)
     * to the shared text file.
     */
    public void saveToFile() {
        try {
            if (inventoryFile.getParent() != null) {
                Files.createDirectories(inventoryFile.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(inventoryFile, StandardCharsets.UTF_8)) {
                // RAW;id;name;category;quantity
                for (RawMaterial rm : rawMaterials) {
                    writer.write(String.join(";",
                            "RAW",
                            String.valueOf(rm.getId()),
                            escape(rm.getName()),
                            escape(rm.getCategory()),
                            String.valueOf(rm.getQuantity())));
                    writer.newLine();
                }
                // FIN;id;name;quantity
                for (FinishedProduct fp : finishedProducts) {
                    writer.write(String.join(";",
                            "FIN",
                            String.valueOf(fp.getId()),
                            escape(fp.getName()),
                            String.valueOf(fp.getQuantity())));
                    writer.newLine();
                }

                // LINE;id;name;statusName
                if (lineService != null) {
                    for (ProductionLine line : lineService.getLines()) {
                        writer.write(String.join(";",
                                "LINE",
                                String.valueOf(line.getId()),
                                escape(line.getName()),
                                line.getStatus().name()));
                        writer.newLine();
                    }
                }

                // TASK;id;productName;producedQty;customer;startDate;deliveryDate;statusName;lineId;materialsSpec
                if (taskService != null) {
                    for (Task task : taskService.getTasks()) {
                        int lineId = task.getProductionLine() != null ? task.getProductionLine().getId() : -1;
                        String startDate = task.getStartDate() != null ? task.getStartDate().toString() : "";
                        String deliveryDate = task.getDeliveryDate() != null ? task.getDeliveryDate().toString() : "";
                        String statusName = task.getStatus() != null ? task.getStatus().name() : "";
                        int producedQty = task.getProducedQuantity();

                        // materialsSpec format: rawId1:qty1,rawId2:qty2,...
                        StringBuilder materialsSpec = new StringBuilder();
                        if (task.getMaterials() != null) {
                            for (TaskMaterialUsage usage : task.getMaterials()) {
                                RawMaterial m = usage.getMaterial();
                                int qty = usage.getQuantity();
                                if (m == null || qty <= 0) {
                                    continue;
                                }
                                if (materialsSpec.length() > 0) {
                                    materialsSpec.append(",");
                                }
                                materialsSpec.append(m.getId()).append(":").append(qty);
                            }
                        }

                        writer.write(String.join(";",
                                "TASK",
                                String.valueOf(task.getId()),
                                escape(task.getProductName()),
                                String.valueOf(producedQty),
                                escape(task.getCustomer() != null ? task.getCustomer() : ""),
                                startDate,
                                deliveryDate,
                                statusName,
                                String.valueOf(lineId),
                                materialsSpec.toString()));
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void parseRaw(String[] parts, Map<Integer, RawMaterial> rawById) {
        if (parts.length < 5) return;
        try {
            int id = Integer.parseInt(parts[1]);
            String name = unescape(parts[2]);
            String category = unescape(parts[3]);
            int quantity = Integer.parseInt(parts[4]);
            RawMaterial rm = new RawMaterial(id, name, category, quantity);
            rawMaterials.add(rm);
            rawById.put(id, rm);
        } catch (NumberFormatException ignored) {
        }
    }

    private void parseFinished(String[] parts) {
        if (parts.length < 4) return;
        try {
            int id = Integer.parseInt(parts[1]);
            String name = unescape(parts[2]);
            int quantity = Integer.parseInt(parts[3]);
            finishedProducts.add(new FinishedProduct(id, name, quantity));
        } catch (NumberFormatException ignored) {
        }
    }

    private void parseLine(String[] parts, Map<Integer, ProductionLine> lineById) {
        if (parts.length < 4 || lineService == null) return;
        try {
            int id = Integer.parseInt(parts[1]);
            String name = unescape(parts[2]);
            LineStatus status = LineStatus.valueOf(parts[3]);
            ProductionLine line = new ProductionLine(id, name, status);
            lineService.addLine(line);
            lineById.put(id, line);
        } catch (IllegalArgumentException ignored) {
        }
    }

    private void parseTask(String[] parts,
                           Map<Integer, RawMaterial> rawById,
                           Map<Integer, ProductionLine> lineById) {
        if (parts.length < 9 || taskService == null) return;
        try {
            int index = 1;
            int id = Integer.parseInt(parts[index++]);
            String productName = unescape(parts[index++]);
            int producedQty = Integer.parseInt(parts[index++]);
            String customer = unescape(parts[index++]);
            String startStr = parts[index++];
            String deliveryStr = parts[index++];
            String statusName = parts[index++];
            int lineId = Integer.parseInt(parts[index++]);
            String materialsSpec = parts.length > index ? parts[index] : "";

            ProductionLine line = lineById.getOrDefault(lineId, null);

            LocalDate startDate = null;
            LocalDate deliveryDate = null;
            try {
                if (!startStr.isBlank()) {
                    startDate = LocalDate.parse(startStr);
                }
                if (!deliveryStr.isBlank()) {
                    deliveryDate = LocalDate.parse(deliveryStr);
                }
            } catch (DateTimeParseException ignored) {
            }

            TaskStatus status = null;
            if (statusName != null && !statusName.isBlank()) {
                try {
                    status = TaskStatus.valueOf(statusName);
                } catch (IllegalArgumentException ignored) {
                }
            }

            if (status == null) {
                status = TaskStatus.CANCELED;
            }

            List<TaskMaterialUsage> materials = new ArrayList<>();
            if (materialsSpec != null && !materialsSpec.isBlank()) {
                String[] tokens = materialsSpec.split(",");
                for (String token : tokens) {
                    token = token.trim();
                    if (token.isEmpty()) continue;
                    String[] pair = token.split(":");
                    if (pair.length != 2) continue;
                    try {
                        int rawId = Integer.parseInt(pair[0]);
                        int qty = Integer.parseInt(pair[1]);
                        RawMaterial rm = rawById.get(rawId);
                        if (rm != null && qty > 0) {
                            materials.add(new TaskMaterialUsage(rm, qty));
                        }
                    } catch (NumberFormatException ignored) {
                        // ignore invalid material entries
                    }
                }
            }

            Task task = new Task(id, productName, materials, customer, startDate, deliveryDate, status, line, producedQty);
            taskService.addTaskFromFile(task);
        } catch (NumberFormatException ignored) {
        }
    }

    public Optional<RawMaterial> findRawMaterialById(int id) {
        return rawMaterials.stream().filter(r -> r.getId() == id).findFirst();
    }

    public Optional<RawMaterial> findRawMaterialByName(String name) {
        return rawMaterials.stream()
                .filter(r -> r.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public Optional<FinishedProduct> findFinishedProductByName(String name) {
        return finishedProducts.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public void updateRawMaterialQuantity(RawMaterial material, int newQuantity) {
        material.setQuantity(newQuantity);
        saveToFile();
    }

    public void updateFinishedProductQuantity(FinishedProduct product, int newQuantity) {
        product.setQuantity(newQuantity);
        saveToFile();
    }

    private String escape(String value) {
        return value.replace(";", "\\;");
    }

    private String unescape(String value) {
        return value.replace("\\;", ";");
    }
}


