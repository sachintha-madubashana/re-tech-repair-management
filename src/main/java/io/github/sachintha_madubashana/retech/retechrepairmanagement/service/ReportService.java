package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.ReportStatusData;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.InvoiceRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import javafx.application.Platform;
import javafx.concurrent.Task;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import javax.swing.*;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Objects;

public class ReportService {

    private static final String INVOICE_REPORT_RESOURCE = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/report/re_tech_invoice.jasper";

    private final InvoiceRepository invoiceRepository;

    public ReportService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    // Service methods
    public void showInvoice(Map<String, Object> parameters, JRBeanCollectionDataSource dataSource) {
        Objects.requireNonNull(parameters, "parameters must not be null");
        Objects.requireNonNull(dataSource, "dataSource must not be null");

        Task<JasperPrint> reportTask = new Task<>() {
            @Override
            protected JasperPrint call() throws Exception {
                try (InputStream reportStream = ReportService.class.getResourceAsStream(INVOICE_REPORT_RESOURCE)) {
                    if (reportStream == null) {
                        throw new IllegalStateException("Invoice report resource was not found: " + INVOICE_REPORT_RESOURCE);
                    }
                    return JasperFillManager.fillReport(reportStream, parameters, dataSource);
                }
            }
        };

        reportTask.setOnSucceeded(event -> {
            JasperPrint jasperPrint = reportTask.getValue();
            SwingUtilities.invokeLater(() -> JasperViewer.viewReport(jasperPrint, false));
        });
        reportTask.setOnFailed(event -> {
            Throwable exception = reportTask.getException();
            if (exception != null) {
                exception.printStackTrace();
            }

            Platform.runLater(() -> {
                AlertDialog alertDialog = new AlertDialog(null)
                        .setIcon(FontIcon.of(Feather.INFO))
                        .setTitle("Invoice report")
                        .setDescription(exception == null || exception.getMessage() == null
                                ? "The invoice report could not be generated."
                                : exception.getMessage())
                        .setCancelText("Cancel")
                        .setConfirmText("OK");
                alertDialog.showAndWait();
            });
        });

        Thread thread = new Thread(reportTask, "invoice-report");
        thread.setDaemon(true);
        thread.start();
    }

    public Result<ReportStatusData> getReportStatsData(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return Result.error("'from' and 'to' dates must not be null");
        }

        long days = ChronoUnit.DAYS.between(from, to) + 1;

        if (days <= 0) {
            return Result.error("'from' date must be before or equal to 'to' date");
        }

        try {
            long invoiceCount = invoiceRepository.countBetween(from, to);
            BigDecimal totalRevenue = invoiceRepository.sumPaidAmountBetween(from.atStartOfDay(), to.plusDays(1).atStartOfDay());
            ReportStatusData reportStatusData = getReportStatusData(from, to, invoiceCount, totalRevenue, days);

            return Result.success("Report statistics data retrieved successfully", reportStatusData);
        } catch (Exception e) {
            return Result.error("Failed to retrieve report statistics data: " + e.getMessage());
        }
    }

    // Calculates report statistics
    private ReportStatusData getReportStatusData(LocalDate from, LocalDate to, long invoiceCount, BigDecimal totalRevenue, long days) {
        BigDecimal averageInvoiceValue = invoiceCount > 0 ? totalRevenue.divide(BigDecimal.valueOf(invoiceCount), RoundingMode.UNNECESSARY) : BigDecimal.ZERO;
        long averageRepairsPerDay = Math.round((double) invoiceCount / days);

        LocalDate lastFrom = from.minusDays(days);
        LocalDate lastTo = to.minusDays(days);
        BigDecimal lastTotalRevenue = invoiceRepository.sumPaidAmountBetween(lastFrom.atStartOfDay(), lastTo.plusDays(1).atStartOfDay());

        double totalRevenuePercentage = lastTotalRevenue.compareTo(BigDecimal.ZERO) > 0
                ? totalRevenue.subtract(lastTotalRevenue).divide(lastTotalRevenue, RoundingMode.HALF_UP).doubleValue() * 100
                : 0.0;

        return new ReportStatusData(
                totalRevenue,
                totalRevenuePercentage,
                (int) invoiceCount,
                averageRepairsPerDay,
                averageInvoiceValue,
                (int) invoiceCount
        );
    }
}
