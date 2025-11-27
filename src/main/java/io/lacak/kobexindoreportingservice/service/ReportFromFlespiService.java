package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.entity.DeviceEntity;
import io.lacak.kobexindoreportingservice.entity.Report;

import java.util.List;

public interface ReportFromFlespiService {
    void syncIntervalFlespi(Long reportRequestId);
    List<Report> syncPlmReport(Long begin, Long end, DeviceEntity device);
    void syncExcaProductionReport(Long begin, Long end, DeviceEntity device);
}
