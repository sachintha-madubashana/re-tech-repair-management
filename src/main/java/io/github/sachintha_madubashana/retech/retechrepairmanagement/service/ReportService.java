package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import javafx.application.Platform;
import javafx.concurrent.Task;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import javax.swing.SwingUtilities;
import java.io.InputStream;
import java.util.Map;
import java.util.Objects;

public class ReportService {
    private ReportService() {}

    private static final String INVOICE_REPORT_RESOURCE = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/report/re_tech_invoice.jasper";

    public static void showInvoice(Map<String, Object> parameters, JRBeanCollectionDataSource dataSource) {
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

            Platform.runLater(()->{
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
}
