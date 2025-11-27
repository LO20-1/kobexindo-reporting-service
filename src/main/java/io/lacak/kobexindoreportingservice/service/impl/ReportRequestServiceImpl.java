package io.lacak.kobexindoreportingservice.service.impl;

import io.lacak.kobexindoreportingservice.entity.*;
import io.lacak.kobexindoreportingservice.exception.ServiceException;
import io.lacak.kobexindoreportingservice.messaging.produce.SyncFlespiProducer;
import io.lacak.kobexindoreportingservice.model.request.ReportReqRequest;
import io.lacak.kobexindoreportingservice.model.response.DeviceResponse;
import io.lacak.kobexindoreportingservice.model.response.ReportRequestResponse;
import io.lacak.kobexindoreportingservice.repository.ReportToDeviceRepository;
import io.lacak.kobexindoreportingservice.repository.DeviceRepository;
import io.lacak.kobexindoreportingservice.repository.ReportRequestRepository;
import io.lacak.kobexindoreportingservice.security.AuthenticationContext;
import io.lacak.kobexindoreportingservice.service.ReportRequestService;
import io.lacak.kobexindoreportingservice.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportRequestServiceImpl implements ReportRequestService {
    private final ReportRequestRepository reportRequestRepository;
    private final ReportToDeviceRepository reportToDeviceRepository;
    private final DeviceRepository deviceRepository;
    private final AuthenticationContext userContext;
    private final SyncFlespiProducer syncFlespiProducer;

    @Override
    public ReportRequestResponse createReportRequest(ReportReqRequest request) {
        User user = userContext.getCurrentLoggedInUser();
        if (request.getReportName() == null)
            throw new ServiceException("reportName cannot be null!",
                ServiceException.BAD_REQUEST_STATUS_CODE);

        if (request.getDeviceId() == null || request.getDeviceId().isEmpty())
            throw new ServiceException("deviceId cannot be null!",
                ServiceException.BAD_REQUEST_STATUS_CODE);

        if (request.getStartDateTime() == null || request.getEndDateTime() == null)
            throw new ServiceException("startDateTime or endDateTime cannot be null!",
                ServiceException.BAD_REQUEST_STATUS_CODE);

        String startDate = TimeUtil.convertLocalDateTime("dd MMM YYYY", request.getStartDateTime());
        String endDate = TimeUtil.convertLocalDateTime("dd MMM YYYY", request.getEndDateTime());
        String startTime = TimeUtil.convertLocalDateTime("HH:mm:ss", request.getStartDateTime());
        String endTime = TimeUtil.convertLocalDateTime("HH:mm:ss", request.getEndDateTime());

        ReportRequestEntity entity = new ReportRequestEntity();
        entity.setReportName(request.getReportName());
        entity.setStartDate(startDate);
        entity.setStartTime(startTime);
        entity.setEndDate(endDate);
        entity.setEndTime(endTime);
        entity.setUser(user);
        entity.setRequestType(request.getRequestType());
        entity.setFlespiSyncStatus(false);

        entity = reportRequestRepository.save(entity);
        for (Long id : request.getDeviceId()) {
            Optional<DeviceEntity> deviceEntity = deviceRepository.findById(id);
            if (!deviceEntity.isPresent())
                throw new ServiceException("This ID : " + id + " Not Found!",
                    ServiceException.NOT_FOUND_STATUS_CODE);

            ReportToDeviceEntity reportToDeviceEntity = new ReportToDeviceEntity();
            reportToDeviceEntity.setDeviceEntity(deviceEntity.get());
            reportToDeviceEntity.setReportRequestEntity(entity);

            reportToDeviceRepository.save(reportToDeviceEntity);
        }

        syncFlespiProducer.send(entity.getId());

        return convertToResponse(entity);
    }

    @Override
    public List<ReportRequestResponse> getAllReportRequest() {
        User user = userContext.getCurrentLoggedInUser();
        List<ReportRequestEntity> generateReportEntitiList =
            reportRequestRepository.findAllByUserOrderBy(user);
        List<ReportRequestResponse> responseList = generateReportEntitiList.stream().map((gre) -> {
            ReportRequestResponse response = convertToResponse(gre);
            return response;
        }).collect(Collectors.toList());

        return responseList;
    }

    @Override
    public ReportRequestResponse getById(Long id) {
        User user = userContext.getCurrentLoggedInUser();
        Optional<ReportRequestEntity> entity = reportRequestRepository.findByIdAndUser(id,user);
        if (!entity.isPresent())
            throw new ServiceException("This ID : " + id + " not found!",
                ServiceException.NOT_FOUND_STATUS_CODE);

        return convertToResponse(entity.get());
    }

    @Override
    public ReportRequestResponse updateReportRequest(Long id, ReportReqRequest request) {
        System.out.println(request.getReportName());
        User user = userContext.getCurrentLoggedInUser();
        Optional<ReportRequestEntity> getEntity = reportRequestRepository.findByIdAndUser(id,user);
        if (!getEntity.isPresent())
            throw new ServiceException("This ID : " + id + " not found!",
                ServiceException.NOT_FOUND_STATUS_CODE);

        ReportRequestEntity entity = getEntity.get();
        entity.setReportName(
            request.getReportName() != null ? request.getReportName() : entity.getReportName());
        entity.setRequestType(request.getRequestType());

        if (request.getStartDateTime() != null) {
            String startDate =
                TimeUtil.convertLocalDateTime("dd MMM YYYY", request.getStartDateTime());
            String startTime =
                TimeUtil.convertLocalDateTime("HH:mm:ss", request.getStartDateTime());

            entity.setStartDate(startDate);
            entity.setStartTime(startTime);
        }

        if (request.getEndDateTime() != null) {
            String endDate = TimeUtil.convertLocalDateTime("dd MMM YYYY", request.getEndDateTime());
            String endTime = TimeUtil.convertLocalDateTime("HH:mm:ss", request.getEndDateTime());

            entity.setEndDate(endDate);
            entity.setEndTime(endTime);
        }
        entity.setFlespiSyncStatus(false);

        reportRequestRepository.save(entity);
        if (!request.getDeviceId().isEmpty()) {
            for (Long idDevice : request.getDeviceId()) {

                Optional<DeviceEntity> deviceEntity = deviceRepository.findById(idDevice);
                if (!deviceEntity.isPresent())
                    throw new ServiceException("Device ID : " + idDevice + " Not Found!",
                        ServiceException.NOT_FOUND_STATUS_CODE);

                if (!user.getGroupAccess().getName().equalsIgnoreCase("ADMIN") && deviceEntity.get()
                    .getGroupAccess() != user.getGroupAccess())
                    throw new ServiceException("This ID : " + id + " Not Your Group!",
                        ServiceException.BAD_REQUEST_STATUS_CODE);

                Optional<ReportToDeviceEntity> deviceGenerateEntity =
                    reportToDeviceRepository.findByDeviceAndReportRequest(deviceEntity.get().getId(),
                        entity);
                if (!deviceGenerateEntity.isPresent()) {
                    ReportToDeviceEntity reportToDeviceEntityNew = new ReportToDeviceEntity();
                    reportToDeviceEntityNew.setDeviceEntity(deviceEntity.get());
                    reportToDeviceEntityNew.setReportRequestEntity(entity);

                    reportToDeviceRepository.save(reportToDeviceEntityNew);
                }
            }
            reportToDeviceRepository.deleteNotInId(entity, request.getDeviceId());
        }

        syncFlespiProducer.send(entity.getId());

        return convertToResponse(entity);
    }

    @Override
    public String deleteById(Long id) {
        User user = userContext.getCurrentLoggedInUser();
        Optional<ReportRequestEntity> getEntity = reportRequestRepository.findByIdAndUser(id,user);
        if (!getEntity.isPresent())
            throw new ServiceException("This ID : " + id + " not found!",
                ServiceException.NOT_FOUND_STATUS_CODE);

        reportToDeviceRepository.deleteByReportRequestEntity(getEntity.get());
        reportRequestRepository.deleteById(id);

        return "This ID : " + id + " Success Delete!";
    }

    @Scheduled(cron = "${app.cron.delete-report}", zone = "GMT+7")
    public void weeklyDeleteReportRequest() {
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        List<ReportRequestEntity> getRequestEntities =
            reportRequestRepository.findAllBeforeDateTime(weekAgo);
        List<Long> listId = new ArrayList<>();
        for (ReportRequestEntity entity : getRequestEntities) {
            listId.add(entity.getId());
            reportToDeviceRepository.deleteByReportRequestEntity(entity);
            reportRequestRepository.deleteById(entity.getId());
        }
        log.info("Weekly job, Success deleted request report with ID : " + listId);
    }

    private ReportRequestResponse convertToResponse(ReportRequestEntity entity) {
        ReportRequestResponse response = new ReportRequestResponse();
        BeanUtils.copyProperties(entity, response);

        List<DeviceResponse> deviceResponseList = new ArrayList<>();
        List<ReportToDeviceEntity> deviceGenerateEntities =
            reportToDeviceRepository.findByReportRequest(entity);
        if (!deviceGenerateEntities.isEmpty()) {
            for (ReportToDeviceEntity reportToDeviceEntity : deviceGenerateEntities) {
                DeviceResponse deviceResponse = new DeviceResponse();
                BeanUtils.copyProperties(reportToDeviceEntity.getDeviceEntity(), deviceResponse);

                deviceResponse.setDeviceIdFlespi(
                    reportToDeviceEntity.getDeviceEntity().getDeviceId());
                deviceResponse.setGroupAccessName(
                    reportToDeviceEntity.getDeviceEntity().getGroupAccess().getName());
                deviceResponseList.add(deviceResponse);
            }
            response.setDeviceList(deviceResponseList);
        }

        return response;
    }
}
