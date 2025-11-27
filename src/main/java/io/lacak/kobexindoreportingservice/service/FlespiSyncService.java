package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.entity.DeviceEntity;
import io.lacak.kobexindoreportingservice.model.ExcaMessage;
import io.lacak.kobexindoreportingservice.model.TripMessage;
import io.lacak.kobexindoreportingservice.model.response.IntervalResponse;
import io.lacak.models.requests.DataRequest;

import java.util.Map;

public interface FlespiSyncService {
    void syncGeofencePluginOht();
    IntervalResponse<TripMessage> getPlmReportFromFlespi(DeviceEntity device, DataRequest request);
    IntervalResponse<ExcaMessage> getExcaProductionReportFromFlespi(DeviceEntity device, DataRequest request);
    void syncGeofencePluginDt(Map<String,Boolean> updateResults);
}
