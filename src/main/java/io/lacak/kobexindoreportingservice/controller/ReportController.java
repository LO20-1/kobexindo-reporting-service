package io.lacak.kobexindoreportingservice.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import io.lacak.kobexindoreportingservice.model.ReportDto;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportDailyResponse;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportDetailResponse;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportIntervalResponse;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportSumaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.lacak.kobexindoreportingservice.model.MailResponse;
import io.lacak.kobexindoreportingservice.entity.Report;
import io.lacak.kobexindoreportingservice.service.MailService;
import io.lacak.kobexindoreportingservice.service.ReportService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/report")
public class ReportController {
    
    private final ReportService reportService;

    private final MailService mailService;

    @GetMapping(value = "/download")
    public ResponseEntity<?> getSummaryDownload() {
        try {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            XSSFWorkbook workbook = reportService.createXLSXReport();
            HttpHeaders header = new HttpHeaders();
            header.setContentType(new MediaType("application", "force-download"));
            header.set(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=report.xlsx");
            workbook.write(stream);
            workbook.close();
            return new ResponseEntity<>(new ByteArrayResource(stream.toByteArray()), header, HttpStatus.CREATED);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("some thing went wrong when trying to download with " + e.getClass().getCanonicalName());
        }        
    }

    @GetMapping(value = "/send-email", produces = "application/json")
    public ResponseEntity<MailResponse> getSummarySendEmail() {
        try {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            XSSFWorkbook workbook = reportService.createXLSXReport();
            HttpHeaders header = new HttpHeaders();
            header.setContentType(new MediaType("application", "force-download"));
            header.set(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=report.xlsx");
            workbook.write(stream);
            MailResponse response = mailService.sendEmail(workbook);
            workbook.close();
            return ResponseEntity.status(HttpStatus.OK).body(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            MailResponse response = new MailResponse();
            response.setSuccess(false);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }       
    }

    @Operation(summary = "Get Report By Date And Device (Not Used)", operationId = "getReportByDateAndDevice", description = "Not Used In UI Just For Test Get Data")
    @Deprecated
    @GetMapping("/list")
    public ResponseEntity<List<Report>> getReportByDateAndDevice(
        @RequestParam(value = "deviceId", required = true) Long deviceId,
        @RequestParam(value = "date", required = true) String date){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(reportService.getReportByDateAndDevice(deviceId, date));

    }
    @Operation(summary = "Get Generate Report", operationId = "getGenerateReport", description = "Get Generate Report By Report Request Parameter And Device")
    @GetMapping("/detail-view")
    public ResponseEntity<List<ReportDto>> getReportByReportRequestAndDeviceId(
            @RequestParam(value = "requestId") Long reportrequestId, @RequestParam("deviceId") Long deviceId){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(reportService.getReportByReportRequestAndDeviceId(reportrequestId,deviceId));
    }
    @Operation(summary = "Download Generate Report", operationId = "getGenerateReportByParam", description = "Download Generate Report By Report Request Parameter")
    @GetMapping(value = "/generate-download")
    public ResponseEntity<?> getDownloadByRequestParam(@RequestParam(value = "requestId") Long reportrequestId) {
        try {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            XSSFWorkbook workbook = reportService.createXLSXReportByParam(reportrequestId);
            HttpHeaders header = new HttpHeaders();
            header.setContentType(new MediaType("application", "force-download"));
            header.set(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=report.xlsx");
            workbook.write(stream);
            workbook.close();
            return new ResponseEntity<>(new ByteArrayResource(stream.toByteArray()), header, HttpStatus.CREATED);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("some thing went wrong when trying to download with " + e.getClass().getCanonicalName());
        }
    }
    @Operation(summary = "Generate engine hours report detail", operationId = "getEngineHourDetail", description = "Generate excavator engine hours report detail")
    @GetMapping("/exca/detail")
    public ResponseEntity<List<ExcaReportDetailResponse>> getReportEngineHoursReportDetail(
        @RequestParam(value = "requestId") Long reportrequestId, @RequestParam("deviceId") Long deviceId){
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(reportService.getExcaReportDetail(reportrequestId,deviceId));
    }
    @Operation(summary = "Generate engine hours report daily", operationId = "getEngineHourDaily", description = "Generate excavator engine hours report daily")
    @GetMapping("/exca/daily")
    public ResponseEntity<List<ExcaReportDailyResponse>> getReportEngineHoursReportDaily(
        @RequestParam(value = "requestId") Long reportrequestId, @RequestParam("deviceId") Long deviceId){
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(reportService.getExcaReportDaily(reportrequestId,deviceId));
    }
    @Operation(summary = "Generate engine hours report sumary", operationId = "getEngineHourSumary", description = "Generate excavator engine hours report sumary")
    @GetMapping("/exca/sumary")
    public ResponseEntity<ExcaReportSumaryResponse> getReportEngineHoursReportSumary(
        @RequestParam(value = "requestId") Long reportrequestId, @RequestParam("deviceId") Long deviceId){
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(reportService.getExcaReportSumary(reportrequestId,deviceId));
    }
    @Operation(summary = "Generate engine hours report interval", operationId = "getEngineHourInterval", description = "Generate excavator engine hours report interval")
    @GetMapping("/exca/interval")
    public ResponseEntity<List<ExcaReportIntervalResponse>> getReportEngineHoursReportInterval(
        @RequestParam(value = "requestId") Long reportrequestId, @RequestParam("deviceId") Long deviceId){
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(reportService.getExcaReportInterval(reportrequestId,deviceId));
    }
}
