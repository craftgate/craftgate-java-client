package io.craftgate.sample;

import io.craftgate.Craftgate;
import io.craftgate.model.ReportFileType;
import io.craftgate.request.CreateReportFromTemplateRequest;
import io.craftgate.request.CreateReportRequest;
import io.craftgate.request.RetrieveDailyPaymentReportRequest;
import io.craftgate.request.RetrieveDailyTransactionReportRequest;
import io.craftgate.request.RetrieveReportRequest;
import io.craftgate.request.dto.ReportFilter;
import io.craftgate.response.ReportDemandResponse;
import io.craftgate.response.ReportFromTemplateResponse;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileReportingSample {

    private final Craftgate craftgate = new Craftgate("api-key", "secret-key", "https://sandbox-api.craftgate.io");

    @Test
    void retrieve_daily_transaction_report() {
        RetrieveDailyTransactionReportRequest retrieveRequest = RetrieveDailyTransactionReportRequest.builder()
                .reportDate(LocalDate.now())
                .fileType(ReportFileType.CSV)
                .build();

        String response = new String(craftgate.fileReporting().retrieveDailyTransactionReport(retrieveRequest));
        assertNotNull(response);
    }

    @Test
    void retrieve_daily_payment_report() {
        RetrieveDailyPaymentReportRequest retrieveRequest = RetrieveDailyPaymentReportRequest.builder()
                .reportDate(LocalDate.now())
                .fileType(ReportFileType.CSV)
                .build();

        String response = new String(craftgate.fileReporting().retrieveDailyPaymentReport(retrieveRequest));
        assertNotNull(response);
    }

    @Test
    void create_report_demand() {
        CreateReportRequest request = CreateReportRequest.builder()
                .startDate(LocalDateTime.now().minusDays(2))
                .endDate(LocalDateTime.now())
                .build();

        ReportDemandResponse response = craftgate.fileReporting().createReport(request);
        assertNotNull(response);
        assertNotNull(response.getId());
    }

    @Test
    void create_report_from_template() {
        CreateReportFromTemplateRequest request = CreateReportFromTemplateRequest.builder()
                .filters(Collections.singletonList(ReportFilter.reportDate(LocalDateTime.now().minusDays(2), LocalDateTime.now())))
                .fileFormats(EnumSet.of(ReportFileType.CSV))
                .build();

        ReportFromTemplateResponse response = craftgate.fileReporting().createReportFromTemplate(7L, request);
        assertNotNull(response);
        assertNotNull(response.getId());
    }

    @Test
    void download_report() throws IOException {
        Long reportId = 31L;
        ReportFileType fileType = ReportFileType.CSV;
        RetrieveReportRequest request = RetrieveReportRequest.builder()
                .fileType(fileType)
                .build();

        byte[] report = craftgate.fileReporting().downloadReport(request, reportId);
        assertNotNull(report);
        assertTrue(report.length > 0);

        Path reportFile = Paths.get("build", "report-" + reportId + "." + fileType.name().toLowerCase());
        Files.createDirectories(reportFile.getParent());
        Files.write(reportFile, report);
        System.out.println("Report saved to " + reportFile.toAbsolutePath());
    }

    @Test
    void retrieve_report() {
        RetrieveReportRequest retrieveReportRequest = RetrieveReportRequest.builder()
                .fileType(ReportFileType.CSV)
                .build();

        String response = new String(craftgate.fileReporting().retrieveReport(retrieveReportRequest, 49L));
        assertNotNull(response);
    }
}
