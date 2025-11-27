package io.lacak.kobexindoreportingservice.controller;

import io.lacak.kobexindoreportingservice.enums.RequestType;
import io.lacak.kobexindoreportingservice.model.response.DeviceResponse;
import io.lacak.kobexindoreportingservice.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/device")
public class DeviceController {
    private final DeviceService deviceService;

    @Operation(summary = "Get All Device", operationId = "getAllDevice", description = "Get All Device")
    @GetMapping
    public ResponseEntity<List<DeviceResponse>> getAllDevice() {
        return ResponseEntity.status(HttpStatus.OK).body(deviceService.getAllDevice());
    }
    @Operation(summary = "Get Device", operationId = "getDeviceById", description = "Get device by id")
    @GetMapping("/{id}")
    public ResponseEntity<DeviceResponse> getdevice(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(deviceService.getDevice(id));
    }
    @Operation(summary = "Get All Device Sort By RequestType", operationId = "getAllByRequestType", description = "Get All Device Sort By RequestType")
    @GetMapping("/request-type")
    public ResponseEntity<List<DeviceResponse>> getAlldeviceByRequestType(@RequestParam("q") RequestType q) {
        return ResponseEntity.status(HttpStatus.OK).body(deviceService.getAllDeviceByRequestType(q));
    }
}
