package com.example.production.service;

import com.example.production.model.LineStatus;
import com.example.production.model.ProductionLine;
import com.example.production.model.Task;
import com.example.production.model.TaskStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProductionLineService {

    private final List<ProductionLine> lines = new ArrayList<>();

    public List<ProductionLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    void clearLines() {
        lines.clear();
    }

    public int generateLineId() {
        return lines.stream()
                .mapToInt(ProductionLine::getId)
                .max()
                .orElse(0) + 1;
    }

    public void addLine(ProductionLine line) {
        lines.add(line);
    }

    public void removeLine(ProductionLine line) {
        lines.remove(line);
    }

    public void updateStatusFromTasks(ProductionLine line) {
        long inProgress = line.getTasks().stream()
                .filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS)
                .count();
        long completed = line.getTasks().stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
                .count();

        if (line.getStatus() == LineStatus.MAINTENANCE) {
            return;
        }

        if (inProgress > 0) {
            line.setStatus(LineStatus.ACTIVE);
        } else if (completed > 0) {
            line.setStatus(LineStatus.STOPPED);
        } else if (line.getTasks().isEmpty()) {
            line.setStatus(LineStatus.STOPPED);
        }
    }

    public LinePerformance calculatePerformance(ProductionLine line) {
        int total = line.getTasks().size();
        int completed = 0;
        int inProgress = 0;
        int canceled = 0;
        for (Task t : line.getTasks()) {
            if (t.getStatus() == TaskStatus.COMPLETED) completed++;
            else if (t.getStatus() == TaskStatus.IN_PROGRESS) inProgress++;
            else if (t.getStatus() == TaskStatus.CANCELED) canceled++;
        }
        return new LinePerformance(total, completed, inProgress, canceled);
    }

    public static class LinePerformance {
        private final int totalTasks;
        private final int completedTasks;
        private final int inProgressTasks;
        private final int canceledTasks;

        public LinePerformance(int totalTasks, int completedTasks, int inProgressTasks, int canceledTasks) {
            this.totalTasks = totalTasks;
            this.completedTasks = completedTasks;
            this.inProgressTasks = inProgressTasks;
            this.canceledTasks = canceledTasks;
        }

        public int getTotalTasks() {
            return totalTasks;
        }

        public int getCompletedTasks() {
            return completedTasks;
        }

        public int getInProgressTasks() {
            return inProgressTasks;
        }

        public int getCanceledTasks() {
            return canceledTasks;
        }
    }
}


