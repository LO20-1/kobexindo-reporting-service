package io.lacak.kobexindoreportingservice.model.response;

import io.lacak.kobexindoreportingservice.entity.GroupAccess;
import lombok.Data;

@Data
public class DeviceResponse {
    private Long id;
    private String deviceName;
    private Long deviceIdFlespi;
    private String groupAccessName;
}
