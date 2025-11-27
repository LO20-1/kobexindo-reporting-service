package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.enums.RequestType;
import io.lacak.kobexindoreportingservice.model.response.DeviceResponse;

import java.util.List;

public interface DeviceService {
    List<DeviceResponse> getAllDevice();

    DeviceResponse getDevice(Long id);

    List<DeviceResponse> getAllDeviceByRequestType(RequestType q);
}
