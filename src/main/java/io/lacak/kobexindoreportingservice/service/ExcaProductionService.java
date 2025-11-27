package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.entity.*;
import io.lacak.kobexindoreportingservice.mapper.ExcaProductionMapper;
import io.lacak.kobexindoreportingservice.mapper.MovementMapper;
import io.lacak.kobexindoreportingservice.model.ExcaMessage;
import io.lacak.kobexindoreportingservice.model.MovementMessage;
import io.lacak.kobexindoreportingservice.model.dto.ExcaReportDailyDto;
import io.lacak.kobexindoreportingservice.model.dto.ExcaReportDetailDto;
import io.lacak.kobexindoreportingservice.model.dto.ExcaReportIntervalDto;
import io.lacak.kobexindoreportingservice.model.dto.ExcaReportSumaryDto;
import io.lacak.kobexindoreportingservice.repository.DeviceRepository;
import io.lacak.kobexindoreportingservice.repository.ExcaProductionRepository;
import io.lacak.kobexindoreportingservice.repository.GroupAccessRepository;
import io.lacak.kobexindoreportingservice.repository.MovementRepository;
import io.lacak.kobexindoreportingservice.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExcaProductionService {
    private final ExcaProductionRepository excaProductionRepository;
    private final MovementRepository movementRepository;
    private final ExcaProductionMapper excaMapper;
    private final MovementMapper movementMapper;
    private final GroupAccessRepository groupAccessRepository;
    private final DeviceRepository deviceRepository;
    private static final String ENGINE_ON = "Engine On";
    private static final String ENGINE_OFF = "Engine Off";
    private static final String LOC_URL = "https://live.lacak.io/pro/applications/map/?lat=";

    public String injectToDb(ExcaMessage excaMessage) {
        log.info("Inject Exca to DB : {}", excaMessage);
        ExcaProduction excaProduction = excaMapper.mapExcaProduction(excaMessage);
        groupAccessRepository.insertOnKeyUpdate(excaMessage.getGroupId(),
            excaMessage.getGroupName());
        Optional<GroupAccess> groupAccessOptional =
            groupAccessRepository.findBygroupIdFlespi(excaMessage.getGroupId());
        Long groupId = 1L;
        if (groupAccessOptional.isPresent())
            groupId = groupAccessOptional.get().getId();

        deviceRepository.insertOnKeyUpdate(excaMessage.getDeviceName(), excaMessage.getDeviceId(),
            groupId);

        Optional<DeviceEntity> deviceEntity =
            deviceRepository.findByDeviceId(excaMessage.getDeviceId());
        excaProduction.setDevice(deviceEntity.get());

        excaProductionRepository.injectToExcaProd(excaProduction);
        Optional<ExcaProduction> excaProductionOptional =
            excaProductionRepository.findByExcaIdFlespi(excaMessage.getId(), deviceEntity.get());
        if (excaProductionOptional.isPresent()) {
            List<Integer> movementFlespiIds = new ArrayList<>();
            for (MovementMessage movementMessage : excaMessage.getMovement()) {
                Movement movement = movementMapper.convertToMovement(movementMessage);
                movement.setExcaProduction(excaProductionOptional.get());

                movementRepository.injectToDb(movement);
                movementFlespiIds.add(movementMessage.getId());
            }

            movementRepository.deleteMovementNotInId(excaProductionOptional.get(),
                movementFlespiIds);
        }

        return "OK";
    }

    public List<ExcaReportDetailDto> getExcaReportDetail(ReportRequestEntity requestEntity, DeviceEntity deviceEntity){
        List<ExcaProduction> excaProductionList = this.getExcaProductionList(requestEntity,deviceEntity);

        List<ExcaReportDetailDto> excaReportSumaryDto = new ArrayList<>();
        for (ExcaProduction excaProd:excaProductionList) {
            if (excaProd.getEngineStatus().equalsIgnoreCase(ENGINE_ON)) {
                ExcaReportDetailDto dto = new ExcaReportDetailDto();
                Double movDur = movementRepository.getMovementDto(excaProd) == null ? 0 : movementRepository.getMovementDto(excaProd);
                Double idlDur = excaProd.getDuration() - movDur;
                Double inMovementPercentage = (movDur / excaProd.getDuration()) * 100;
                Double idlingPercentage = (idlDur / excaProd.getDuration()) * 100;

                LocalDateTime beginWithTimeZone = TimeUtil.convertToTimeZoneFromGmt7(requestEntity.getUser()
                    .getTimezone(), excaProd.getBegin());
                LocalDateTime endWithTimeZone = TimeUtil.convertToTimeZoneFromGmt7(requestEntity.getUser()
                    .getTimezone(), excaProd.getEnd());

                dto.setUnitNumber(deviceEntity.getDeviceName());
                dto.setDate(TimeUtil.convertLocalDateTime("yyyy-MM-dd", beginWithTimeZone));
                dto.setTotalEngineHour(excaProd.getDuration());
                dto.setInMovementDuration(movDur);
                dto.setInMovementPercentage(inMovementPercentage);
                dto.setIdlingDuration(idlDur);
                dto.setIdlingPercentage(idlingPercentage);
                dto.setEngineStartTime(TimeUtil.convertLocalDateTime("HH:mm:ss", beginWithTimeZone));
                dto.setEngineStartLocation(locationUrl(excaProd.getStartLat(), excaProd.getStartLon()));
                dto.setEngineStopTime(TimeUtil.convertLocalDateTime("HH:mm:ss", endWithTimeZone));
                dto.setEngineStopLocation(locationUrl(excaProd.getStopLat(), excaProd.getStopLon()));

                excaReportSumaryDto.add(dto);
            }
        }
        return excaReportSumaryDto;
    }
    private List<ExcaProduction> getExcaProductionList(ReportRequestEntity requestEntity, DeviceEntity deviceEntity){
        String startDateTimeReq =
            String.format("%s %s", requestEntity.getStartDate(), requestEntity.getStartTime());
        String endDateTimeReq =
            String.format("%s %s", requestEntity.getEndDate(), requestEntity.getEndTime());
        LocalDateTime startDateTime = TimeUtil.getFromTimeZone(requestEntity.getUser().getTimezone(),
            TimeUtil.convertLocalDateTimeFromString("dd MMM yyyy HH:mm:ss", startDateTimeReq));
        LocalDateTime endDateTime = TimeUtil.getFromTimeZone(requestEntity.getUser().getTimezone(),
            TimeUtil.convertLocalDateTimeFromString("dd MMM yyyy HH:mm:ss", endDateTimeReq));

        return excaProductionRepository.findByReportRequestAndId(startDateTime, endDateTime,
                deviceEntity.getId());
    }

    private String locationUrl(Double lat, Double lon){
        return LOC_URL+lat+"&lng="+lon;
    }

    public List<ExcaReportDailyDto> getExcaReportDaily(ReportRequestEntity requestEntity, DeviceEntity deviceEntity) {
        List<ExcaProduction> excaProductionList = this.getExcaProductionList(requestEntity,deviceEntity);

        Map<String,ExcaReportDailyDto> reportDailyDtoMap = new HashMap<>();
        Integer intervalCount = 0;

        for (ExcaProduction excaProd : excaProductionList) {
            if (excaProd.getEngineStatus().equalsIgnoreCase(ENGINE_ON)) {
                String date = TimeUtil.convertLocalDateTime("yyyy-MM-dd",
                    TimeUtil.convertToTimeZoneFromGmt7(requestEntity.getUser().getTimezone(),
                        excaProd.getBegin()));
                Double movDur = movementRepository.getMovementDto(excaProd) == null ?
                    0 :
                    movementRepository.getMovementDto(excaProd);
                Double idlDur = excaProd.getDuration() - movDur;
                if (reportDailyDtoMap.containsKey(date)) {
                    ExcaReportDailyDto lastDto = reportDailyDtoMap.get(date);
                    intervalCount++;

                    Double totalEngineHour =
                        Double.valueOf(lastDto.getTotalEngineHour()) + excaProd.getDuration();
                    Double inMovementDur = Double.valueOf(lastDto.getInMovementDuration()) + movDur;
                    Double idlingduration = Double.valueOf(lastDto.getIdlingDuration()) + idlDur;
                    Double averageInterval = totalEngineHour / intervalCount;
                    Double inMovementPercentage = (inMovementDur / totalEngineHour) * 100;
                    Double idlingPercentage = (idlingduration / totalEngineHour) * 100;

                    ExcaReportDailyDto newDto = new ExcaReportDailyDto();
                    newDto.setDate(date);
                    newDto.setTotalEngineHour(totalEngineHour);
                    newDto.setUnitNumber(deviceEntity.getDeviceName());
                    newDto.setInMovementDuration(inMovementDur);
                    newDto.setIdlingDuration(idlingduration);
                    newDto.setInMovementPercentage(inMovementPercentage);
                    newDto.setIdlingPercentage(idlingPercentage);
                    newDto.setAverageInterval(averageInterval);

                    reportDailyDtoMap.put(date, newDto);
                } else {
                    intervalCount = 1;
                    ExcaReportDailyDto newDto = new ExcaReportDailyDto();
                    newDto.setDate(date);
                    newDto.setTotalEngineHour(excaProd.getDuration());
                    newDto.setUnitNumber(deviceEntity.getDeviceName());
                    newDto.setInMovementDuration(movDur);
                    newDto.setIdlingDuration(idlDur);
                    newDto.setInMovementPercentage((movDur / excaProd.getDuration()) * 100);
                    newDto.setIdlingPercentage((idlDur / excaProd.getDuration()) * 100);
                    newDto.setAverageInterval(excaProd.getDuration() / intervalCount);
                    reportDailyDtoMap.put(date, newDto);
                }
            }
        }

        return reportDailyDtoMap.values().stream().toList();
    }

    public ExcaReportSumaryDto getExcaReportSumary(ReportRequestEntity requestEntity, DeviceEntity deviceEntity) {
        List<ExcaProduction> excaProductionList = this.getExcaProductionList(requestEntity,deviceEntity);
        Double movDur = 0.0;
        Double totalEngineHour = 0.0;
        Double idling = 0.0;
        Double averageInterval = 0.0;
        Integer intervals = 0;
        for (ExcaProduction excaProd:excaProductionList) {
            if (excaProd.getEngineStatus().equalsIgnoreCase(ENGINE_ON)) {
                movDur += movementRepository.getMovementDto(excaProd) == null ? 0 : movementRepository.getMovementDto(excaProd);
                totalEngineHour += excaProd.getDuration();
                intervals++;
            }
        }

        idling = totalEngineHour - movDur;
        averageInterval = totalEngineHour/intervals;

        ExcaReportSumaryDto dto = new ExcaReportSumaryDto();
        dto.setUnitNumber(deviceEntity.getDeviceName());
        dto.setTotalEngineHour(totalEngineHour);
        dto.setInMovement(movDur);
        dto.setIdling(idling);
        dto.setAverageInterval(averageInterval);
        dto.setIntervals(intervals);

        return dto;
    }

    public List<ExcaReportIntervalDto> getExcaReportInterval(ReportRequestEntity requestEntity, DeviceEntity deviceEntity) {
        List<ExcaProduction> excaProductionList = this.getExcaProductionList(requestEntity,deviceEntity);

        List<ExcaReportIntervalDto> dtoList = new ArrayList<>();
        for (ExcaProduction excaProd : excaProductionList) {
            LocalDateTime beginWithTimeZone = TimeUtil.convertToTimeZoneFromGmt7(requestEntity.getUser()
                .getTimezone(), excaProd.getBegin());
            LocalDateTime endWithTimeZone = TimeUtil.convertToTimeZoneFromGmt7(requestEntity.getUser()
                .getTimezone(), excaProd.getEnd());

            String date = TimeUtil.convertLocalDateTime("yyyy-MM-dd", beginWithTimeZone);
            ExcaReportIntervalDto dto = new ExcaReportIntervalDto();
            dto.setUnitNumber(deviceEntity.getDeviceName());
            dto.setDuration(excaProd.getDuration());
            dto.setDate(date);
            dto.setStart(TimeUtil.convertLocalDateTime("HH:mm:ss", beginWithTimeZone));
            dto.setEnd(TimeUtil.convertLocalDateTime("HH:mm:ss", endWithTimeZone));
            dto.setStatus(excaProd.getEngineStatus());

            dtoList.add(dto);
        }

        return dtoList;
    }
}
