package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.model.dto.StateDto;
import io.lacak.kobexindoreportingservice.model.dto.TrackerDto;
import io.lacak.kobexindoreportingservice.model.dto.ZoneDto;
import io.lacak.kobexindoreportingservice.model.request.ZoneUpdateRequest;
import io.lacak.kobexindoreportingservice.model.response.LacakResponse;
import io.lacak.kobexindoreportingservice.model.response.ZonePointResponse;

import java.util.List;
import java.util.Map;

public interface LacakService {
    LacakResponse<ZoneDto> getZoneList(Long tagId);

    LacakResponse<ZonePointResponse> getZonePoint(Long zoneId);

    Map<String,Boolean> updateGeofenceZone();

    LacakResponse zoneUpdate(ZoneUpdateRequest request);

    LacakResponse<TrackerDto> getTrackerList();

    Map<Integer, StateDto> getStateList(List<Integer> trackerId);
}
