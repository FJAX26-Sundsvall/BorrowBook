package se.chasacademy.fjax26.sundsvall.service;


import se.chasacademy.fjax26.sundsvall.exceptions.StorageException;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.ExportFormat;
import se.chasacademy.fjax26.sundsvall.model.ReportType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ReportExportService {

    private final EquipmentStatisticsService statisticsService;
    private final EquipmentService equipmentService;

    public ReportExportService(EquipmentStatisticsService statisticsService, EquipmentService equipmentService) {
        this.statisticsService = Objects.requireNonNull(statisticsService, "statisticsService cannot be null");
        this.equipmentService = Objects.requireNonNull(equipmentService, "equipmentService cannot be null");
    }

    private List<String> generateEquipmentCsvReport() {
        Map<UUID, Long> usageCounts =
                statisticsService.getUsageCountByEquipment();

        List<Equipment> sortedEquipment =
                sortEquipmentByUsage(equipmentService.getAll(), usageCounts);

        List<String> lines = new ArrayList<>();
        lines.add("Equipment,Category,UsageCount");

        lines.addAll(sortedEquipment.stream()
                .map(item -> formatEquipmentCsvRow(item, usageCounts))
                .toList());

        return lines;
    }

    private List<Equipment> sortEquipmentByUsage(
            List<Equipment> equipment,
            Map<UUID, Long> usageCounts
    ) {
        return equipment.stream()
                .sorted(Comparator.comparingLong(
                        (Equipment item) ->
                                usageCounts.getOrDefault(item.getId(), 0L)
                ).reversed().thenComparing(Equipment::getName))
                .toList();
    }

    private String formatEquipmentCsvRow(
            Equipment item,
            Map<UUID, Long> usageCounts
    ) {
        return item.getName() + ","
                + item.getCategory() + ","
                + usageCounts.getOrDefault(item.getId(), 0L);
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

    public void exportReport(
            Path destination,
            ReportType reportType,
            ExportFormat format
    ) {
        List<String> lines = generateEquipmentCsvReport();
        writeReport(destination, lines);
    }
}
