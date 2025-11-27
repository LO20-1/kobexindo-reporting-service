package io.lacak.kobexindoreportingservice.service.impl;

import io.lacak.kobexindoreportingservice.entity.*;
import io.lacak.kobexindoreportingservice.enums.RequestType;
import io.lacak.kobexindoreportingservice.enums.TripStatus;
import io.lacak.kobexindoreportingservice.mapper.TripMapper;
import io.lacak.kobexindoreportingservice.model.ExcaMessage;
import io.lacak.kobexindoreportingservice.model.TripMessage;
import io.lacak.kobexindoreportingservice.model.response.IntervalResponse;
import io.lacak.kobexindoreportingservice.repository.ReportRepository;
import io.lacak.kobexindoreportingservice.repository.ReportRequestRepository;
import io.lacak.kobexindoreportingservice.repository.ReportToDeviceRepository;
import io.lacak.kobexindoreportingservice.service.ExcaProductionService;
import io.lacak.kobexindoreportingservice.service.FlespiSyncService;
import io.lacak.kobexindoreportingservice.service.ReportFromFlespiService;
import io.lacak.kobexindoreportingservice.util.TimeUtil;
import io.lacak.models.requests.DataRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportFromFlespiServiceImpl implements ReportFromFlespiService {
    private static final String OHT = "OHT";
    private static final String DT = "DT";
    private final FlespiSyncService flespiSyncService;
    private final List<Trip> tripList;
    private final TripMapper tripMapper;
    private final ReportToDeviceRepository reportToDeviceRepository;
    private final ReportRequestRepository reportRequestRepository;
    private final ReportRepository reportRepository;
    private final ExcaProductionService excaProductionService;

    @Override
    public void syncIntervalFlespi(Long reportRequestId) {
        Optional<ReportRequestEntity> requestEntityOptional =
            reportRequestRepository.findById(reportRequestId);
        if (requestEntityOptional.isPresent()) {
            ReportRequestEntity requestEntity = requestEntityOptional.get();
            List<ReportToDeviceEntity> reportToDevice =
                reportToDeviceRepository.findByReportRequest(requestEntity);
            User user = requestEntity.getUser();
            String startDateTimeReq =
                String.format("%s %s", requestEntity.getStartDate(), requestEntity.getStartTime());
            String endDateTimeReq =
                String.format("%s %s", requestEntity.getEndDate(), requestEntity.getEndTime());
            Long begin =
                TimeUtil.convertToEpochUtcWithTimeZone(user.getTimezone(), "dd MMM yyyy HH:mm:ss",
                    startDateTimeReq);
            Long end =
                TimeUtil.convertToEpochUtcWithTimeZone(user.getTimezone(), "dd MMM yyyy HH:mm:ss",
                    endDateTimeReq);

            for (ReportToDeviceEntity reportToDeviceEntity : reportToDevice) {
                if (requestEntity.getRequestType()
                    .equals(RequestType.PLM) || requestEntity.getRequestType()
                    .equals(RequestType.PLM_OHT)) {
                    this.syncPlmReport(begin, end, reportToDeviceEntity.getDeviceEntity());
                } else {
                    this.syncExcaProductionReport(begin, end,
                        reportToDeviceEntity.getDeviceEntity());
                }
            }
            requestEntity.setFlespiSyncStatus(true);
            reportRequestRepository.save(requestEntity);
        }
    }

    @Override
    public List<Report> syncPlmReport(Long begin, Long end, DeviceEntity device) {
        tripList.clear();

        DataRequest request = new DataRequest();
        request.setBegin(begin);
        request.setEnd(end);

        List<Report> reportList = new ArrayList<>();
        IntervalResponse<TripMessage> tripMessageIntervalResponse =
            flespiSyncService.getPlmReportFromFlespi(device, request);
        for (TripMessage tripMessage : tripMessageIntervalResponse.getResult()) {
            Report dto = null;
            if (device.getGroupAccess().getName().contains("CK OHT"))
                dto = generateReport(tripMessage, OHT);
            else
                dto = generateReport(tripMessage, DT);

            if (dto != null) {
                reportRepository.insertOnKeyUpdate(dto);
                reportList.add(dto);
            }
        }

        return reportList;
    }

    @Override
    public void syncExcaProductionReport(Long begin, Long end, DeviceEntity device) {
        DataRequest request = new DataRequest();
        request.setBegin(begin);
        request.setEnd(end);
        IntervalResponse<ExcaMessage> excaMessageIntervalResponse =
            flespiSyncService.getExcaProductionReportFromFlespi(device, request);

        for (ExcaMessage excaMessage : excaMessageIntervalResponse.getResult()) {
            excaProductionService.injectToDb(excaMessage);
        }
    }

    private Report generateReport(TripMessage tripMessage, String typePlm) {
        Trip trip = tripMapper.mapTripMessageToTrip(tripMessage);

        Report report = null;
        if (trip.getStatus() == TripStatus.LOAD) {
            if (tripList != null) {
                if (typePlm.equals(DT))
                    report = this.calculateTripToReportDt(trip);
                else
                    report = this.calculateTripToReportOht(trip);
            }
        } else if (tripList != null) {
            tripList.add(trip);
        }

        return report;
    }

    private Report calculateTripToReportDt(Trip trip) {
        List<Trip> rawTripReport = tripList;

        Trip load = null;
        Trip haul = null;
        Trip dump = null;
        Trip retu = null;

        TripStatus status = TripStatus.NO_STATUS;
        Integer haulIndex = 0, returnIndex = 0;
        for (int i = 0; i < rawTripReport.size(); i++) {
            Trip currentSourceReport = rawTripReport.get(i);
            status = (currentSourceReport.getStatus() == TripStatus.NO_STATUS) ?
                status :
                currentSourceReport.getStatus();

            if (status == TripStatus.LOAD)
                load = currentSourceReport;
            else if (status == TripStatus.HAUL) {
                haulIndex++;
                haul =
                    (haul == null) ? currentSourceReport : mergeSource(haul, currentSourceReport);
            } else if (status == TripStatus.DUMP)
                dump = (dump == null) ? currentSourceReport : dump;
            else if (status == TripStatus.RETURN) {
                returnIndex++;
                retu =
                    (retu == null) ? currentSourceReport : mergeSource(retu, currentSourceReport);
            }
        }

        Report report = null;
        if (load == null || haul == null || dump == null || retu == null) {
            tripList.clear();
            tripList.add(trip);
            return report;
        }

        haul.setPayload(haul.getPayload() / haulIndex);
        haul.setAverageSpeed(haul.getAverageSpeed() / haulIndex);
        retu.setAverageSpeed(retu.getAverageSpeed() / returnIndex);

        report = createReport(load, haul, dump, retu);
        tripList.clear();
        tripList.add(trip);

        return report;
    }

    public Report calculateTripToReportOht(Trip trip) {
        List<Trip> rawTripReport = tripList;

        Trip load = null;
        Trip haul = null;
        Trip dump = null;
        Trip retu = null;

        TripStatus status = TripStatus.NO_STATUS;
        TripStatus lastStatus = TripStatus.NO_STATUS;
        Integer haulIndex = 0, returnIndex = 0;
        for (int i = 0; i < rawTripReport.size(); i++) {
            Trip currentSourceReport = rawTripReport.get(i);
            status = this.checkTripStatus(lastStatus, currentSourceReport.getStatus());

            if (status == TripStatus.LOAD) {
                load = currentSourceReport;
                lastStatus = TripStatus.LOAD;
            } else if (status == TripStatus.HAUL) {
                haulIndex++;
                haul =
                    (haul == null) ? currentSourceReport : mergeSource(haul, currentSourceReport);
                lastStatus = TripStatus.HAUL;
            } else if (status == TripStatus.DUMP) {
                dump = (dump == null) ? currentSourceReport : dump;
                lastStatus = TripStatus.DUMP;
            } else if (status == TripStatus.RETURN) {
                returnIndex++;
                retu =
                    (retu == null) ? currentSourceReport : mergeSource(retu, currentSourceReport);
                lastStatus.equals(TripStatus.RETURN);
            }
        }

        Report report = null;
        if (load == null || haul == null || dump == null || retu == null) {
            tripList.clear();
            tripList.add(trip);
            return report;
        }

        haul.setPayload(haul.getPayload() / haulIndex);
        haul.setAverageSpeed(haul.getAverageSpeed() / haulIndex);
        retu.setAverageSpeed(retu.getAverageSpeed() / returnIndex);

        report = createReport(load, haul, dump, retu);
        tripList.clear();
        tripList.add(trip);

        return report;
    }

    private TripStatus checkTripStatus(TripStatus lastStatus, TripStatus currentStatus) {
        TripStatus status = TripStatus.NO_STATUS;
        if (currentStatus.equals(TripStatus.LOAD) || currentStatus.equals(TripStatus.DUMP)) {
            status = currentStatus;
        } else {
            status = (currentStatus == TripStatus.NO_STATUS) ? status : currentStatus;
            if (lastStatus.equals(TripStatus.LOAD) && currentStatus.equals(TripStatus.HAUL_RETURN))
                status = TripStatus.HAUL;
            if (lastStatus.equals(TripStatus.DUMP) && currentStatus.equals(TripStatus.HAUL_RETURN))
                status = TripStatus.RETURN;
            if (lastStatus.equals(TripStatus.HAUL) && currentStatus.equals(TripStatus.HAUL_RETURN))
                status = TripStatus.HAUL;
            if (lastStatus.equals(TripStatus.RETURN) && currentStatus.equals(
                TripStatus.HAUL_RETURN))
                status = TripStatus.RETURN;
        }

        return status;
    }

    private Trip mergeSource(Trip a, Trip b) {
        a.setDuration(a.getDuration() + b.getDuration());
        a.setPayload((a.getPayload() != null ? a.getPayload() : 0) + (b.getPayload() != null ?
            b.getPayload() :
            0));
        a.setTravelTime(a.getTravelTime() + b.getTravelTime());
        a.setStopTime(a.getStopTime() + b.getStopTime());
        a.setMileage(a.getMileage() + b.getMileage());
        a.setAverageSpeed(
            (a.getAverageSpeed() != null ? a.getAverageSpeed() : 0) + (b.getAverageSpeed() != null ?
                b.getAverageSpeed() :
                0));
        a.setMaxSpeed(Math.max((a.getMaxSpeed() != null ? a.getMaxSpeed() : 0),
            (b.getMaxSpeed() != null ? b.getMaxSpeed() : 0)));
        a.setEmptyStopTimeEngineOff((a.getEmptyStopTimeEngineOff() != null ?
            a.getEmptyStopTimeEngineOff() :
            0) + (b.getEmptyStopTimeEngineOff() != null ? b.getEmptyStopTimeEngineOff() : 0));
        return a;
    }

    private Report createReport(Trip load, Trip haul, Trip dump, Trip retu) {
        return Report.builder().deviceId(load.getDeviceId()).date(load.getDate())
            .time(load.getTime()).payload(haul.getPayload())
            .loadingTime(TimeUtil.convertSecondToTimeFormat(load.getDuration()))
            .loadingTravelTime(TimeUtil.convertSecondToTimeFormat(haul.getTravelTime()))
            .loadingStopTime(TimeUtil.convertSecondToTimeFormat(haul.getStopTime()))
            .maxLoadedSpeed(haul.getMaxSpeed()).averageLoadedSpeed(haul.getAverageSpeed())
            .loadedDistance(haul.getMileage())
            .dumpingTime(TimeUtil.convertSecondToTimeFormat(dump.getDuration()))
            .timeEndDump(TimeUtil.getTimeFromInstant(dump.getEnd()))
            .emptyTravelTime(TimeUtil.convertSecondToTimeFormat(retu.getTravelTime()))
            .emptyStopTime(TimeUtil.convertSecondToTimeFormat(retu.getStopTime()))
            .maxEmptySpeed(retu.getMaxSpeed()).averageEmptySpeed(retu.getAverageSpeed())
            .emptyDistance(retu.getMileage()).totalTime(TimeUtil.convertSecondToTimeFormat(
                load.getDuration() + haul.getTravelTime() + haul.getStopTime() + dump.getDuration() + retu.getTravelTime() + retu.getStopTime()))
            .totalDistance(haul.getMileage() + retu.getMileage()).reportId(
                load.getDeviceId() + load.getDate().replace(" ", "") + load.getTime()
                    .replace(":", "")).emptyStopTimeEngineOff(
                TimeUtil.convertSecondToTimeFormat(retu.getEmptyStopTimeEngineOff())).build();
    }

}
