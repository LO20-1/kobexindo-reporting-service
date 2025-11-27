package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.entity.*;
import io.lacak.kobexindoreportingservice.enums.RequestType;
import io.lacak.kobexindoreportingservice.exception.ServiceException;
import io.lacak.kobexindoreportingservice.model.*;
import io.lacak.kobexindoreportingservice.model.dto.ExcaReportDailyDto;
import io.lacak.kobexindoreportingservice.model.dto.ExcaReportDetailDto;
import io.lacak.kobexindoreportingservice.model.dto.ExcaReportIntervalDto;
import io.lacak.kobexindoreportingservice.model.dto.ExcaReportSumaryDto;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportDailyResponse;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportDetailResponse;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportIntervalResponse;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportSumaryResponse;
import io.lacak.kobexindoreportingservice.repository.*;
import io.lacak.kobexindoreportingservice.security.AuthenticationContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import io.lacak.kobexindoreportingservice.enums.TripStatus;
import io.lacak.kobexindoreportingservice.util.ExcelUtil;
import io.lacak.kobexindoreportingservice.util.TimeUtil;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final ReportRepository reportRepository;

    private final TripRepository tripRepository;
    private final DeviceRepository deviceRepository;
    private final ReportRequestRepository reportRequestRepository;
    private final ReportToDeviceRepository reportToDeviceRepository;
    private final AuthenticationContext userContext;
    private final ExcaProductionService excaProductionService;

    private String[] headersPlm = {"Device Name","Date","Time","Payload","Loading Time","Loaded Travel Time","Loaded Stop Time","Max Loaded Speed","Average Loaded Speed","Loaded Distance","Dumping Time","Time End Dump","Empty Travel Time","Empty Stop Time","Empty Time Stop Engine Off","Max Empty Speed","Average Empty Speed","Empty Distance","Total Time","Total Distance"};
    private String[] headerDetail =
        {"Unit Number", "Date", "Total Engine Hour", "InMovement Duration", "InMovement Percentage",
            "Idling Duration", "Idling Percentage", "Engine Start Time", "Engine Start Location",
            "Engine Stop Time", "Engine Stop Location"};
    private String[] headerDaily =
        {"Unit Number", "Date", "Total Engine Hour", "InMovement Duration", "InMovement Percentage",
            "Idling Duration", "Idling Percentage", "Average Interval"};
    private String[] headerSumary =
        {"Unit Number", "Total Engine Hour", "In Movement", "Idling", "Average Interval", "Interval"};
    private String[] headerInterval =
        {"Unit Number", "Date", "Start", "End", "Status", "Duration"};

    public List<Report> createDailyReport(Long deviceId){
        List<Trip> rawTripReport = tripRepository.getLastTripCycle(deviceId);
        System.out.println(rawTripReport);
        List<Report> reports = new ArrayList<>();

        Trip load = null;
        Trip haul = null;
        Trip dump = null;
        Trip retu = null;

        TripStatus status = TripStatus.NO_STATUS;
        Integer haulIndex = 0, returnIndex = 0;
        for(int i=0; i<rawTripReport.size(); i++){
            Trip currentSourceReport = rawTripReport.get(i);
            status = (currentSourceReport.getStatus() == TripStatus.NO_STATUS) ? status : currentSourceReport.getStatus();

            if(status == TripStatus.LOAD)
                load = currentSourceReport;
            else if(status == TripStatus.HAUL) {
                haulIndex++;
                haul = (haul == null) ? currentSourceReport : mergeSource(haul, currentSourceReport);
            } else if(status == TripStatus.DUMP)
                dump = (dump == null) ? currentSourceReport : dump;
            else if(status == TripStatus.RETURN) {
                returnIndex++;
                retu = (retu == null) ? currentSourceReport : mergeSource(retu, currentSourceReport);
            }
        }

        if(load == null || haul == null || dump == null || retu == null) return reports;

        haul.setPayload(haul.getPayload() / haulIndex);
        haul.setAverageSpeed(haul.getAverageSpeed() / haulIndex);
        retu.setAverageSpeed(retu.getAverageSpeed() / returnIndex);

        Report report = createReport(load, haul, dump, retu);
        reports.add(report);

        reportRepository.insertOnKeyUpdate(report);
        return reports;
    }

    public List<Report> createDailyReportOht(Long deviceId){
        List<Trip> rawTripReport = tripRepository.getLastTripCycle(deviceId);
        System.out.println(rawTripReport);
        List<Report> reports = new ArrayList<>();

        Trip load = null;
        Trip haul = null;
        Trip dump = null;
        Trip retu = null;

        TripStatus status = TripStatus.NO_STATUS;
        TripStatus lastStatus = TripStatus.NO_STATUS;
        Integer haulIndex = 0, returnIndex = 0;
        for(int i=0; i<rawTripReport.size(); i++){
            Trip currentSourceReport = rawTripReport.get(i);
            status = this.checkTripStatus(lastStatus,currentSourceReport.getStatus());

            if(status == TripStatus.LOAD) {
                load = currentSourceReport;
                lastStatus = TripStatus.LOAD;
            } else if(status == TripStatus.HAUL) {
                haulIndex++;
                haul = (haul == null) ? currentSourceReport : mergeSource(haul, currentSourceReport);
                lastStatus = TripStatus.HAUL;
            } else if(status == TripStatus.DUMP) {
                dump = (dump == null) ? currentSourceReport : dump;
                lastStatus = TripStatus.DUMP;
            } else if(status == TripStatus.RETURN) {
                returnIndex++;
                retu = (retu == null) ? currentSourceReport : mergeSource(retu, currentSourceReport);
                lastStatus.equals(TripStatus.RETURN);
            }
        }

        if(load == null || haul == null || dump == null || retu == null) return reports;

        haul.setPayload(haul.getPayload() / haulIndex);
        haul.setAverageSpeed(haul.getAverageSpeed() / haulIndex);
        retu.setAverageSpeed(retu.getAverageSpeed() / returnIndex);

        Report report = createReport(load, haul, dump, retu);
        reports.add(report);

        reportRepository.insertOnKeyUpdate(report);
        return reports;
    }
    private TripStatus checkTripStatus(TripStatus lastStatus, TripStatus currentStatus){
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
            if (lastStatus.equals(TripStatus.RETURN) && currentStatus.equals(TripStatus.HAUL_RETURN))
                status = TripStatus.RETURN;
        }

        return status;
    }

    public List<Report> getYesterdayReports(){
        LocalDateTime getFirstDate = TimeUtil.getFirstDateOneDayPrevious();
        LocalDateTime getEndDate = TimeUtil.getEndDateOneDayPrevious();

        String startDate = TimeUtil.convertLocalDateTime("dd MMM YYYY",getFirstDate);
        String endDate = TimeUtil.convertLocalDateTime("dd MMM YYYY",getEndDate);

        log.info("Fetching data report DB from : "+startDate+" to :"+endDate);
        return reportRepository.getCurrentReportData(startDate,endDate);
    }

    public List<Report> getReportByDateAndDevice(Long deviceId, String date){
        return reportRepository.getReportByDateAndDevice(deviceId, date);
    }

    public XSSFWorkbook createXLSXReport(){
        List<Report> reports = getYesterdayReports();
        List<ReportDto> reportDtos = reports.stream().map((r)->{
            ReportDto reportDto = new ReportDto();
            BeanUtils.copyProperties(r,reportDto);

            Optional<DeviceEntity> deviceEntity = deviceRepository.findByDeviceId(r.getDeviceId());
            if (deviceEntity.isPresent())
                reportDto.setDeviceName(deviceEntity.get().getDeviceName());

            return reportDto;
        }).collect(Collectors.toList());
        return ExcelUtil.exportReport(headersPlm,reportDtos);
    }

    private Report createReport(Trip load, Trip haul, Trip dump, Trip retu){
        return Report.builder()
            .deviceId(load.getDeviceId())
            .date(load.getDate())
            .time(load.getTime())
            .payload(haul.getPayload())
            .loadingTime(TimeUtil.convertSecondToTimeFormat(load.getDuration()))
            .loadingTravelTime(TimeUtil.convertSecondToTimeFormat(haul.getTravelTime()))
            .loadingStopTime(TimeUtil.convertSecondToTimeFormat(haul.getStopTime()))
            .maxLoadedSpeed(haul.getMaxSpeed())
            .averageLoadedSpeed(haul.getAverageSpeed())
            .loadedDistance(haul.getMileage())
            .dumpingTime(TimeUtil.convertSecondToTimeFormat(dump.getDuration()))
            .timeEndDump(TimeUtil.getTimeFromInstant(dump.getEnd()))
            .emptyTravelTime(TimeUtil.convertSecondToTimeFormat(retu.getTravelTime()))
            .emptyStopTime(TimeUtil.convertSecondToTimeFormat(retu.getStopTime()))
            .maxEmptySpeed(retu.getMaxSpeed())
            .averageEmptySpeed(retu.getAverageSpeed())
            .emptyDistance(retu.getMileage())
            .totalTime(TimeUtil.convertSecondToTimeFormat(load.getDuration()+haul.getTravelTime()+haul.getStopTime()+dump.getDuration()+retu.getTravelTime()+retu.getStopTime()))
            .totalDistance(haul.getMileage() + retu.getMileage())
            .reportId(load.getDeviceId()+load.getDate().replace(" ","")+load.getTime().replace(":",""))
            .emptyStopTimeEngineOff(TimeUtil.convertSecondToTimeFormat(retu.getEmptyStopTimeEngineOff()))
            .build();
    }

    private Trip mergeSource(Trip a, Trip b){
        a.setDuration(a.getDuration() + b.getDuration());
        a.setPayload(a.getPayload() + b.getPayload());
        a.setTravelTime(a.getTravelTime() + b.getTravelTime());
        a.setStopTime(a.getStopTime() + b.getStopTime());
        a.setMileage(a.getMileage() + b.getMileage());
        a.setAverageSpeed(a.getAverageSpeed() + b.getAverageSpeed());
        a.setMaxSpeed(Math.max(a.getMaxSpeed(), b.getMaxSpeed()));
        a.setEmptyStopTimeEngineOff(a.getEmptyStopTimeEngineOff() + b.getEmptyStopTimeEngineOff());
        return a;
    }

    public List<ReportDto> getReportByReportRequest(ReportRequestEntity requestEntity) {
        User user = requestEntity.getUser();
        List<ReportToDeviceEntity> reportToDeviceEntities = reportToDeviceRepository.findByReportRequest(requestEntity);
        List<Long> deviceIdList = reportToDeviceEntities.stream().map((rtd)->{
            Long idDeviceFlespi = rtd.getDeviceEntity().getDeviceId();
            return idDeviceFlespi;
        }).collect(Collectors.toList());

        String startDateTimeReq =
            String.format("%s %s", requestEntity.getStartDate(), requestEntity.getStartTime());
        String endDateTimeReq =
            String.format("%s %s", requestEntity.getEndDate(), requestEntity.getEndTime());
        String startDateTime =
            TimeUtil.convertLocaldatetimeToStringWithTimezone(user.getTimezone(),"dd MMM yyyy HH:mm:ss", startDateTimeReq);
        String endDateTime =
            TimeUtil.convertLocaldatetimeToStringWithTimezone(user.getTimezone(),"dd MMM yyyy HH:mm:ss", endDateTimeReq);

        List<Report> reportList = reportRepository.getReportByRequestParam(startDateTime,endDateTime,deviceIdList);
        List<ReportDto> reportDtos = reportList.stream().map((rl)->{
            ReportDto reportDto = convertToReportDto(rl,user);
            Optional<DeviceEntity> deviceEntity = deviceRepository.findByDeviceId(rl.getDeviceId());
            if (deviceEntity.isPresent())
                reportDto.setDeviceName(deviceEntity.get().getDeviceName());

            return reportDto;
        }).collect(Collectors.toList());
        return reportDtos;
    }

    public List<ReportDto> getReportByReportRequestAndDeviceId(Long reportrequestId, Long deviceId) {
        User user = userContext.getCurrentLoggedInUser();
        ReportRequestEntity requestEntity = this.checkReportRequestEntity(reportrequestId, user);
        if (!requestEntity.getRequestType().equals(RequestType.PLM) && !requestEntity.getRequestType().equals(RequestType.PLM_OHT))
            throw new ServiceException("This request not for PLM!",ServiceException.BAD_REQUEST_STATUS_CODE);

        DeviceEntity deviceEntity = this.checkReportToDeviceEntity(deviceId, requestEntity);

        String startDateTimeReq =
            String.format("%s %s", requestEntity.getStartDate(), requestEntity.getStartTime());
        String endDateTimeReq =
            String.format("%s %s", requestEntity.getEndDate(), requestEntity.getEndTime());
        String startDateTime =
            TimeUtil.convertLocaldatetimeToStringWithTimezone(user.getTimezone(),"dd MMM yyyy HH:mm:ss", startDateTimeReq);
        String endDateTime =
            TimeUtil.convertLocaldatetimeToStringWithTimezone(user.getTimezone(),"dd MMM yyyy HH:mm:ss", endDateTimeReq);

        List<Report> reportList =
            reportRepository.getReportByRequestAndDevice(startDateTime, endDateTime, deviceEntity.getDeviceId());
        List<ReportDto> reportDtos = reportList.stream().map((rl) -> {
            ReportDto reportDto = convertToReportDto(rl,user);
            reportDto.setDeviceName(deviceEntity.getDeviceName());

            return reportDto;
        }).collect(Collectors.toList());

        return reportDtos;
    }
    private ReportDto convertToReportDto(Report report, User user){
        ReportDto reportDto = new ReportDto();
        BeanUtils.copyProperties(report, reportDto);
        String dateTimeReport = String.format("%s %s", report.getDate(), report.getTime());
        LocalDateTime dateTime = TimeUtil.convertToTimeZoneFromGmt7(user.getTimezone(),
            TimeUtil.convertLocalDateTimeFromString("dd MMM yyyy HH:mm:ss", dateTimeReport));

        reportDto.setDate(TimeUtil.convertLocalDateTime("dd MMM yyyy", dateTime));
        reportDto.setTime(TimeUtil.convertLocalDateTime("HH:mm:ss", dateTime));
        reportDto.setLoadedTravelTime(report.getLoadingTravelTime());
        reportDto.setLoadedStopTime(report.getLoadingStopTime());

        return reportDto;
    }

    public List<ExcaReportDetailResponse> getExcaReportDetail(Long reportRequestId, Long deviceId) {
        User user = userContext.getCurrentLoggedInUser();
        ReportRequestEntity requestEntity = checkReportRequestEntity(reportRequestId, user);
        if (!requestEntity.getRequestType().equals(RequestType.DETAIL))
            throw new ServiceException("This request not for Exca Detail!",ServiceException.BAD_REQUEST_STATUS_CODE);

        DeviceEntity deviceEntity = this.checkReportToDeviceEntity(deviceId, requestEntity);
        List<ExcaReportDetailResponse> dtoList =
            excaProductionService.getExcaReportDetail(requestEntity, deviceEntity).stream().map(dto->{
                ExcaReportDetailResponse response = new ExcaReportDetailResponse();
                BeanUtils.copyProperties(dto,response);
                return response;
            }).collect(Collectors.toList());

        return dtoList;
    }
    private ReportRequestEntity checkReportRequestEntity(Long reportRequestId, User user){
        Optional<ReportRequestEntity> reportRequest =
            reportRequestRepository.findByIdAndUser(reportRequestId, user);
        if (!reportRequest.isPresent())
            throw new ServiceException(
                "Report Request with ID : " + reportRequestId + " Not Found!",
                ServiceException.NOT_FOUND_STATUS_CODE);

        return reportRequest.get();
    }
    private DeviceEntity checkReportToDeviceEntity(Long deviceId, ReportRequestEntity requestEntity){
        Optional<ReportToDeviceEntity> reportToDeviceEntities =
            reportToDeviceRepository.findByDeviceAndReportRequest(deviceId,
                requestEntity);
        if (!reportToDeviceEntities.isPresent())
            throw new ServiceException("Device with ID : " + deviceId + " Not In Report Request!",
                ServiceException.NOT_FOUND_STATUS_CODE);

        return reportToDeviceEntities.get().getDeviceEntity();
    }

    public XSSFWorkbook createXLSXReportByParam(Long requestId){
        ReportRequestEntity requestEntity = this.validateReportRequestEnity(requestId);
        XSSFWorkbook xssfWorkbook = new XSSFWorkbook();
        if (requestEntity.getRequestType().equals(RequestType.PLM) || requestEntity.getRequestType().equals(RequestType.PLM_OHT)) {
            List<ReportDto> reportDtos = this.getReportByReportRequest(requestEntity);
            xssfWorkbook = ExcelUtil.exportReport(headersPlm, reportDtos);
        }

        if (requestEntity.getRequestType().equals(RequestType.DETAIL)) {
            List<ExcaReportDetailResponse> reportResponse = this.createExcaReportDetail(requestEntity);
            xssfWorkbook = ExcelUtil.exportExcaReportDetail(headerDetail, reportResponse);
        }

        if (requestEntity.getRequestType().equals(RequestType.DAILY)) {
            List<ExcaReportDailyResponse> reportResponse = this.createExcaReportDaily(requestEntity);
            xssfWorkbook = ExcelUtil.exportExcaReportDaily(headerDaily, reportResponse);
        }

        if (requestEntity.getRequestType().equals(RequestType.SUMMARY)) {
            List<ExcaReportSumaryResponse> reportResponse = this.createExcaReportSumary(requestEntity);
            xssfWorkbook = ExcelUtil.exportExcaReportSumary(headerSumary, reportResponse);
        }

        if (requestEntity.getRequestType().equals(RequestType.INTERVAL)) {
            List<ExcaReportIntervalResponse> reportResponse = this.createExcaReportInterval(requestEntity);
            xssfWorkbook = ExcelUtil.exportExcaReportInterval(headerInterval, reportResponse);
        }

        return xssfWorkbook;
    }

    private List<ExcaReportIntervalResponse> createExcaReportInterval(ReportRequestEntity requestEntity) {
        List<ReportToDeviceEntity> reportToDeviceList = reportToDeviceRepository.findByReportRequest(requestEntity);
        List<ExcaReportIntervalResponse> responseList = new ArrayList<>();
        for (ReportToDeviceEntity reportToDevice:reportToDeviceList) {
            List<ExcaReportIntervalDto> dto = excaProductionService.getExcaReportInterval(requestEntity,reportToDevice.getDeviceEntity());
            for (ExcaReportIntervalDto excaReportIntervalDto:dto) {
                ExcaReportIntervalResponse excaReportIntervalResponse = new ExcaReportIntervalResponse();
                BeanUtils.copyProperties(excaReportIntervalDto,excaReportIntervalResponse);

                responseList.add(excaReportIntervalResponse);
            }
        }

        return responseList;
    }

    private List<ExcaReportSumaryResponse> createExcaReportSumary(ReportRequestEntity requestEntity) {
        List<ReportToDeviceEntity> reportToDeviceList =
            reportToDeviceRepository.findByReportRequest(requestEntity);
        List<ExcaReportSumaryResponse> sumaryResponseList = new ArrayList<>();
        for (ReportToDeviceEntity reportToDeviceEntity : reportToDeviceList) {
            ExcaReportSumaryDto dto = excaProductionService.getExcaReportSumary(requestEntity,
                reportToDeviceEntity.getDeviceEntity());
            ExcaReportSumaryResponse response = new ExcaReportSumaryResponse();
            BeanUtils.copyProperties(dto, response);

            sumaryResponseList.add(response);
        }

        return sumaryResponseList;
    }

    private List<ExcaReportDailyResponse> createExcaReportDaily(ReportRequestEntity requestEntity) {
        List<ReportToDeviceEntity> reportToDeviceList = reportToDeviceRepository.findByReportRequest(requestEntity);
        List<ExcaReportDailyResponse> responseList = new ArrayList<>();
        for (ReportToDeviceEntity reportToDevice:reportToDeviceList) {
            List<ExcaReportDailyDto> dto = excaProductionService.getExcaReportDaily(requestEntity,reportToDevice.getDeviceEntity());
            for (ExcaReportDailyDto excaReportDailyDto:dto) {
                ExcaReportDailyResponse excaReportDailyResponse = new ExcaReportDailyResponse();
                BeanUtils.copyProperties(excaReportDailyDto,excaReportDailyResponse);

                responseList.add(excaReportDailyResponse);
            }
        }

        return responseList;
    }

    private List<ExcaReportDetailResponse> createExcaReportDetail(ReportRequestEntity requestEntity) {
        List<ReportToDeviceEntity> reportToDeviceList = reportToDeviceRepository.findByReportRequest(requestEntity);
        List<ExcaReportDetailResponse> responseList = new ArrayList<>();
        for (ReportToDeviceEntity reportToDevice:reportToDeviceList) {
            List<ExcaReportDetailDto> dto = excaProductionService.getExcaReportDetail(requestEntity,reportToDevice.getDeviceEntity());
            for (ExcaReportDetailDto excaReportDetailDto:dto) {
                ExcaReportDetailResponse excaReportDetailResponse = new ExcaReportDetailResponse();
                BeanUtils.copyProperties(excaReportDetailDto,excaReportDetailResponse);

                responseList.add(excaReportDetailResponse);
            }
        }

        return responseList;
    }

    private ReportRequestEntity validateReportRequestEnity(Long requestId){
        User user = userContext.getCurrentLoggedInUser();
        Optional<ReportRequestEntity> reportRequest = reportRequestRepository.findByIdAndUser(requestId,user);
        if (!reportRequest.isPresent())
            throw new ServiceException("Report Request with ID : "+requestId+" Not Found!",ServiceException.NOT_FOUND_STATUS_CODE);

        return reportRequest.get();
    }

    public List<ExcaReportDailyResponse> getExcaReportDaily(Long reportRequestId, Long deviceId) {
        User user = userContext.getCurrentLoggedInUser();
        ReportRequestEntity requestEntity = checkReportRequestEntity(reportRequestId, user);
        if (!requestEntity.getRequestType().equals(RequestType.DAILY))
            throw new ServiceException("This request not for Exca Daily!",ServiceException.BAD_REQUEST_STATUS_CODE);

        DeviceEntity deviceEntity = this.checkReportToDeviceEntity(deviceId, requestEntity);
        List<ExcaReportDailyResponse> dtoList =
            excaProductionService.getExcaReportDaily(requestEntity, deviceEntity).stream().map(dto->{
                ExcaReportDailyResponse excaReportDailyResponse = new ExcaReportDailyResponse();
                BeanUtils.copyProperties(dto,excaReportDailyResponse);
                return excaReportDailyResponse;
            }).collect(Collectors.toList());

        return dtoList;
    }
    public ExcaReportSumaryResponse getExcaReportSumary(Long reportRequestId, Long deviceId) {
        User user = userContext.getCurrentLoggedInUser();
        ReportRequestEntity requestEntity = checkReportRequestEntity(reportRequestId, user);
        if (!requestEntity.getRequestType().equals(RequestType.SUMMARY))
            throw new ServiceException("This request not for Exca Sumary!",ServiceException.BAD_REQUEST_STATUS_CODE);

        DeviceEntity deviceEntity = this.checkReportToDeviceEntity(deviceId, requestEntity);
        ExcaReportSumaryDto dto =
            excaProductionService.getExcaReportSumary(requestEntity, deviceEntity);
        ExcaReportSumaryResponse response = new ExcaReportSumaryResponse();
        BeanUtils.copyProperties(dto, response);

        return response;
    }

    public List<ExcaReportIntervalResponse> getExcaReportInterval(Long reportRequestId, Long deviceId) {
        User user = userContext.getCurrentLoggedInUser();
        ReportRequestEntity requestEntity = checkReportRequestEntity(reportRequestId, user);
        if (!requestEntity.getRequestType().equals(RequestType.INTERVAL))
            throw new ServiceException("This request not for Exca Interval!",ServiceException.BAD_REQUEST_STATUS_CODE);

        DeviceEntity deviceEntity = this.checkReportToDeviceEntity(deviceId, requestEntity);
        List<ExcaReportIntervalResponse> responseList =
            excaProductionService.getExcaReportInterval(requestEntity, deviceEntity).stream().map(dto->{
                ExcaReportIntervalResponse response = new ExcaReportIntervalResponse();
                BeanUtils.copyProperties(dto,response);

                return response;
            }).collect(Collectors.toList());

        return responseList;
    }
}
