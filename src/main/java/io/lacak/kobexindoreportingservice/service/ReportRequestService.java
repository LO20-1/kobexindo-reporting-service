package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.model.request.ReportReqRequest;
import io.lacak.kobexindoreportingservice.model.response.ReportRequestResponse;

import java.util.List;

public interface ReportRequestService {
    ReportRequestResponse createReportRequest(ReportReqRequest request);
    List<ReportRequestResponse> getAllReportRequest();
    ReportRequestResponse getById(Long id);
    ReportRequestResponse updateReportRequest(Long id, ReportReqRequest request);
    String deleteById(Long id);
}
