package io.lacak.kobexindoreportingservice.service.impl;

import io.lacak.kobexindoreportingservice.entity.User;
import io.lacak.kobexindoreportingservice.enums.RequestType;
import io.lacak.kobexindoreportingservice.exception.ServiceException;
import io.lacak.kobexindoreportingservice.entity.DeviceEntity;
import io.lacak.kobexindoreportingservice.model.response.DeviceResponse;
import io.lacak.kobexindoreportingservice.repository.DeviceRepository;
import io.lacak.kobexindoreportingservice.security.AuthenticationContext;
import io.lacak.kobexindoreportingservice.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {
    private final DeviceRepository deviceRepository;
    private final AuthenticationContext authContext;
    private static final String CK_GROUP = "CK";
    private static final String CK_EXCA_GROUP = "CK EXCA";
    private static final String ADMIN_GROUP = "ADMIN";
    private static final String CK_OHT_GROUP = "CK OHT";

    @Override
    public List<DeviceResponse> getAllDevice() {
        User currentUser = authContext.getCurrentLoggedInUser();
        List<DeviceEntity> deviceEntityList = deviceRepository.findAll();
        List<DeviceResponse> responses = new ArrayList<>();
        for (DeviceEntity entity : deviceEntityList) {
            DeviceResponse deviceResponse = this.convertToResponse(entity);
            if (currentUser.getGroupAccess().getName().equalsIgnoreCase(ADMIN_GROUP))
                responses.add(deviceResponse);

            if (currentUser.getGroupAccess() == entity.getGroupAccess())
                responses.add(deviceResponse);
        }

        return responses;
    }

    @Override
    public DeviceResponse getDevice(Long id) {
        User currentUser = authContext.getCurrentLoggedInUser();
        Optional<DeviceEntity> entity = deviceRepository.findById(id);
        if (!entity.isPresent())
            throw new ServiceException("This ID cannot find!",
                ServiceException.NOT_FOUND_STATUS_CODE);
        DeviceResponse deviceResponse = this.convertToResponse(entity.get());

        if (currentUser.getGroupAccess().getName().equalsIgnoreCase(ADMIN_GROUP))
            return deviceResponse;

        if (currentUser.getGroupAccess() != entity.get().getGroupAccess())
            throw new ServiceException("This ID is not your group!",
                ServiceException.BAD_REQUEST_STATUS_CODE);

        return deviceResponse;
    }

    @Override
    public List<DeviceResponse> getAllDeviceByRequestType(RequestType q) {
        User currentUser = authContext.getCurrentLoggedInUser();
        List<DeviceEntity> deviceEntityList;
        List<DeviceResponse> deviceResponses = new ArrayList<>();
        if (currentUser.getGroupAccess().getName().equalsIgnoreCase(ADMIN_GROUP)){
            deviceEntityList = deviceRepository.findAll();
            deviceResponses = deviceEntityList.stream().map(de->{
                return this.convertToResponse(de);
            }).collect(Collectors.toList());
        } else {
            if (currentUser.getGroupAccess().getName().equalsIgnoreCase(CK_GROUP) ||
                currentUser.getGroupAccess().getName().equalsIgnoreCase(CK_EXCA_GROUP)) {
                if (q.equals(RequestType.PLM)){
                    deviceEntityList = deviceRepository.findByGroupAccess(CK_GROUP);
                    deviceResponses = deviceEntityList.stream().map(de->{
                        return this.convertToResponse(de);
                    }).collect(Collectors.toList());
                } else if (q.equals(RequestType.PLM_OHT)) {
                    deviceEntityList = deviceRepository.findByGroupAccess(CK_OHT_GROUP);
                    deviceResponses = deviceEntityList.stream().map(de->{
                        return this.convertToResponse(de);
                    }).collect(Collectors.toList());
                } else {
                    deviceEntityList = deviceRepository.findByGroupAccess(CK_EXCA_GROUP);
                    deviceResponses = deviceEntityList.stream().map(de->{
                        return this.convertToResponse(de);
                    }).collect(Collectors.toList());
                }
            } else {
                if (q.equals(RequestType.PLM)){
                    deviceEntityList = deviceRepository.findByGroupAccess(currentUser.getGroupAccess().getName());
                    deviceResponses = deviceEntityList.stream().map(de->{
                        return this.convertToResponse(de);
                    }).collect(Collectors.toList());
                }
            }
        }

        return deviceResponses;
    }

    private DeviceResponse convertToResponse(DeviceEntity entity) {
        DeviceResponse deviceResponse = new DeviceResponse();
        BeanUtils.copyProperties(entity, deviceResponse);
        deviceResponse.setDeviceIdFlespi(entity.getDeviceId());
        deviceResponse.setGroupAccessName(entity.getGroupAccess().getName());

        return deviceResponse;
    }
}
