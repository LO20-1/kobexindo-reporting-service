package io.lacak.kobexindoreportingservice.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.lacak.client.FlespiClient;
import io.lacak.kobexindoreportingservice.constant.FlespiPropConst;
import io.lacak.kobexindoreportingservice.constant.GeofenceType;
import io.lacak.kobexindoreportingservice.constant.LacakPropConst;
import io.lacak.kobexindoreportingservice.entity.DeviceEntity;
import io.lacak.kobexindoreportingservice.mapper.PathMapper;
import io.lacak.kobexindoreportingservice.model.ExcaMessage;
import io.lacak.kobexindoreportingservice.model.TripMessage;
import io.lacak.kobexindoreportingservice.model.dto.ZoneDto;
import io.lacak.kobexindoreportingservice.model.request.GeofencesRequest;
import io.lacak.kobexindoreportingservice.model.request.PathRequest;
import io.lacak.kobexindoreportingservice.model.response.IntervalResponse;
import io.lacak.kobexindoreportingservice.service.FlespiSyncService;
import io.lacak.kobexindoreportingservice.service.LacakService;
import io.lacak.models.requests.DataRequest;
import io.lacak.models.requests.PluginRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FlespiSyncServiceImpl implements FlespiSyncService {
    private final LacakService lacakService;
    private final PathMapper pathMapper;
    private final FlespiClient flespiClient;

    @Override
    public void syncGeofencePluginOht() {
        List<ZoneDto> zoneResponseList = lacakService.getZoneList(LacakPropConst.TAG_IDS_OHT).getList();
        List<GeofencesRequest> geofencesRequestList = new ArrayList<>();
        for (ZoneDto zone : zoneResponseList) {
            if (zone.getLabel().contains(LacakPropConst.PIT) || zone.getLabel().contains(LacakPropConst.PORT)) {
                GeofencesRequest geofencesRequest = new GeofencesRequest();
                List<PathRequest> pathRequests =
                    lacakService.getZonePoint(zone.getId()).getList().stream().map(p -> {
                        return pathMapper.mapToPath(p);
                    }).collect(Collectors.toList());
                geofencesRequest.setName(zone.getLabel());
                geofencesRequest.setType(GeofenceType.POLYGON);
                geofencesRequest.setPath(pathRequests);

                geofencesRequestList.add(geofencesRequest);
            }
        }
        Map<String, Object> configuration = new HashMap<>();
        configuration.put("geofences", geofencesRequestList);

        PluginRequest pluginRequest = new PluginRequest();
        pluginRequest.setConfiguration(configuration);

        flespiClient.updatePlugin(FlespiPropConst.PLUGIN_ID_OHT, pluginRequest);
    }

    @Override
    public void syncGeofencePluginDt(Map<String,Boolean> updateResults) {
        List<ZoneDto> zoneResponseList = lacakService.getZoneList(LacakPropConst.TAG_IDS_DT).getList();
        List<GeofencesRequest> geofencesRequestList = new ArrayList<>();
        for (ZoneDto zone : zoneResponseList) {
            GeofencesRequest geofencesRequest = new GeofencesRequest();
            if (zone.getLabel().contains(LacakPropConst.PIT) && updateResults.get(zone.getLabel())) {
                PathRequest pathRequest = new PathRequest();
                pathRequest.setLat(zone.getCenter().getLat());
                pathRequest.setLon(zone.getCenter().getLng());

                geofencesRequest.setName(zone.getLabel());
                geofencesRequest.setCenter(pathRequest);
                geofencesRequest.setRadius(zone.getRadius().doubleValue() / 1000);
                geofencesRequest.setType(GeofenceType.CIRCLE);

                geofencesRequestList.add(geofencesRequest);
            } else if (zone.getLabel().contains(LacakPropConst.CP)) {
                List<PathRequest> pathRequests =
                    lacakService.getZonePoint(zone.getId()).getList().stream().map(p -> {
                        return pathMapper.mapToPath(p);
                    }).collect(Collectors.toList());
                String regex = "(?i)CP";
                geofencesRequest.setName(zone.getLabel().replaceAll(regex, "PORT "));
                geofencesRequest.setType(GeofenceType.POLYGON);
                geofencesRequest.setPath(pathRequests);

                geofencesRequestList.add(geofencesRequest);
            }
        }
        Map<String, Object> configuration = new HashMap<>();
        configuration.put("geofences", geofencesRequestList);

        PluginRequest pluginRequest = new PluginRequest();
        pluginRequest.setConfiguration(configuration);

        flespiClient.updatePlugin(FlespiPropConst.PLUGIN_ID_DT, pluginRequest);
    }

    @Override
    public IntervalResponse<TripMessage> getPlmReportFromFlespi(DeviceEntity device,
        DataRequest request) {

        String interval = null;
        if (device.getGroupAccess().getName().contains("CK OHT"))
            interval = flespiClient.getCalculatedIntervalWithSpecifiedData(FlespiPropConst.OHT_PLM_CALC_ID,
            device.getDeviceId().toString(), FlespiPropConst.INTERVAL, request);
        else
            interval = flespiClient.getCalculatedIntervalWithSpecifiedData(FlespiPropConst.DT_PLM_CALC_ID,
                device.getDeviceId().toString(), FlespiPropConst.INTERVAL, request);

        ObjectMapper mapper = new ObjectMapper();
        IntervalResponse<TripMessage> response = new IntervalResponse<>();
        try {
            response =
                mapper.readValue(interval, new TypeReference<IntervalResponse<TripMessage>>() {
                });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return response;
    }

    @Override
    public IntervalResponse<ExcaMessage> getExcaProductionReportFromFlespi(DeviceEntity device,
        DataRequest request) {
        String interval = null;
        interval = flespiClient.getCalculatedIntervalWithSpecifiedData(FlespiPropConst.EXCA_PROD_CALC_ID,
            device.getDeviceId().toString(), FlespiPropConst.INTERVAL, request);

        ObjectMapper mapper = new ObjectMapper();
        IntervalResponse<ExcaMessage> response = new IntervalResponse<>();
        try {
            response =
                mapper.readValue(interval, new TypeReference<IntervalResponse<ExcaMessage>>() {
                });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return response;
    }
}
