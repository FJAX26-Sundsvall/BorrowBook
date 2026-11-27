package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.exceptions.StorageException;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.ExportFormat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ReportExportService {

    private final EquipmentStatisticsService statisticsService;
    private final EquipmentService equipmentService;

    public ReportExportService(
            EquipmentStatisticsService statisticsService,
            EquipmentService equipmentService
    ) {
        this.statisticsService = Objects.requireNonNull(
                statisticsService, "statisticsService cannot be null");
        this.equipmentService = Objects.requireNonNull(
                equipmentService, "equipmentService cannot be null");
    }

    public void exportReport(Path destination, ExportFormat format) {
        Objects.requireNonNull(destination, "destination cannot be null");
        Objects.requireNonNull(format, "format cannot be null");

        writeReport(destination, generateEquipmentReport(format));
    }

    private List<String> generateEquipmentReport(ExportFormat format) {
        Map<UUID, Long> usageCounts =
                statisticsService.getUsageCountByEquipment();

        List<Equipment> equipment =
                statisticsService.groupEquipmentByUsage(
                        equipmentService.getAll());

        List<String> lines = new ArrayList<>();

        switch (format) {
            case CSV -> lines.add("Equipment,Category,UsageCount");
            case TXT -> {
                lines.add("EQUIPMENT USAGE REPORT");
                lines.add("==============================");
            }
        }

        lines.addAll(equipment.stream()
                .map(item -> switch (format) {
                    case CSV -> formatEquipmentCsvRow(item, usageCounts);
                    case TXT -> formatEquipmentTxtRow(item, usageCounts);
                })
                .toList());

        return lines;
    }

    private String formatEquipmentCsvRow(
            Equipment item,
            Map<UUID, Long> usageCounts
    ) {
        return formatCsvValue(item.getName()) + ","
                + formatCsvValue(item.getCategory()) + ","
                + usageCounts.getOrDefault(item.getId(), 0L);
    }

    private String formatEquipmentTxtRow(
            Equipment item,
            Map<UUID, Long> usageCounts
    ) {
        return item.getName() + " ("
                + item.getCategory() + ") - "
                + usageCounts.getOrDefault(item.getId(), 0L)
                + " loans";
    }

    private String formatCsvValue(String value) {
        if (value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }

    private void writeReport(Path destination, List<String> lines) {
        try {
            Files.write(destination, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException(
                    "Failed to export report: " + destination
            );
        }
    }
}