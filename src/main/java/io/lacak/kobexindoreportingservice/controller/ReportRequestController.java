package io.lacak.kobexindoreportingservice.controller;

import io.lacak.kobexindoreportingservice.model.request.ReportReqRequest;
import io.lacak.kobexindoreportingservice.model.response.ReportRequestResponse;
import io.lacak.kobexindoreportingservice.service.ReportRequestService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/report-request")
public class ReportRequestController {
    private final ReportRequestService reportRequestService;

    @Operation(summary = "Create Report Request", operationId = "createReportRequest", description = "Create Report Request Constraint :" +
            "\n- deviceName,startDateTime,endDateTime cannot null" +
            "\n- startDateTime & endDateTime format : yyyy-MM-dd'T'HH:mm:ss" +
            "\n- requestType Enum : PLM, PLM_OHT, DAILY, SUMMARY, DETAIL, INTERVAL")
    @PostMapping
    public ResponseEntity<ReportRequestResponse> createReportRequest(@RequestBody ReportReqRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportRequestService.createReportRequest(request));
    }
    @Operation(summary = "Get All Report Request", operationId = "getAllReportRequest", description = "Get All Report Request")
    @GetMapping
    public ResponseEntity<List<ReportRequestResponse>> getAllReportRequest() {
        return ResponseEntity.status(HttpStatus.OK).body(reportRequestService.getAllReportRequest());
    }
    @Operation(summary = "Get Report Request By Id", operationId = "getReportRequestById", description = "Get Report Request By Id")
    @GetMapping("/{id}")
    public ResponseEntity<ReportRequestResponse> getReportRequest(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(reportRequestService.getById(id));
    }
    @Operation(summary = "Update Report Request", operationId = "updateReportRequest", description = "Update Report Request Constraint :"+
            "\n- startDateTime & endDateTime format : yyyy-MM-dd'T'HH:mm:ss")
    @PutMapping
    public ResponseEntity<ReportRequestResponse> updateReportRequest(@RequestParam("id") Long id, ReportReqRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(reportRequestService.updateReportRequest(id,request));
    }
    @Operation(summary = "Delete Report Request", operationId = "deleteReportRequestById", description = "Delete Report Request")
    @DeleteMapping
    public ResponseEntity<String> deleteReportRequest(@RequestParam("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(reportRequestService.deleteById(id));
    }
}
