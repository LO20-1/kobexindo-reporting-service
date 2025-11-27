package io.lacak.kobexindoreportingservice.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.lacak.kobexindoreportingservice.config.prop.GsheetProperties;
import io.lacak.kobexindoreportingservice.constant.GsheetConst;
import io.lacak.kobexindoreportingservice.model.dto.MonitorDeviceDto;
import io.lacak.kobexindoreportingservice.model.dto.StateDto;
import io.lacak.kobexindoreportingservice.model.dto.TrackerDto;
import io.lacak.kobexindoreportingservice.service.GsheetIntegrationService;
import io.lacak.kobexindoreportingservice.service.LacakService;
import io.lacak.kobexindoreportingservice.util.GsheetIntegrationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.lang.reflect.Field;
import java.security.GeneralSecurityException;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class GsheetIntegrationServiceImpl implements GsheetIntegrationService {
    private final LacakService lacakService;
    private final GsheetProperties gsheetProperties;

    @Override
    public void syncStateIntegration() {
        List<TrackerDto> trackerDtos = lacakService.getTrackerList().getList();
        Map<Integer, String> deviceEntityMap = new HashMap<>();
        List<Integer> deviceIdList = new ArrayList<>();
        for (TrackerDto trackerDto : trackerDtos) {
            deviceIdList.add(trackerDto.getId());
            deviceEntityMap.put(trackerDto.getId(), trackerDto.getLabel());
        }

        Map<Integer, StateDto> getState = lacakService.getStateList(deviceIdList);
        List<MonitorDeviceDto> monitorDeviceDtoList = new ArrayList<>();
        for (Map.Entry<Integer, StateDto> state : getState.entrySet()) {
            MonitorDeviceDto monitorDeviceDto = this.toMonitorDeviceDto(state.getValue());
            monitorDeviceDto.setDeviceName(deviceEntityMap.get(state.getKey()));
            monitorDeviceDtoList.add(monitorDeviceDto);
        }

        this.addNewDataGpsSheet(monitorDeviceDtoList);
    }

    private void addNewDataGpsSheet(List<MonitorDeviceDto> requestList) {
        String column = GsheetConst.MONITOR_DEVICE + GsheetConst.MONITOR_DEVICE_FIRST_COL;

        List<List<Object>> valueList = new ArrayList<>();
        for (MonitorDeviceDto request : requestList) {
            List<Object> values = new ArrayList<>();
            Field[] fields = MonitorDeviceDto.class.getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                try {
                    Object value = field.get(request);
                    if (value == null)
                        values.add("-");
                    else
                        values.add(value);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }

            valueList.add(values);
        }

        //Data sebelumnya ditimpa dengan data terbaru
        try {
            GsheetIntegrationUtil.insertToLastCell(valueList, column,
                gsheetProperties.getId());
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private MonitorDeviceDto toMonitorDeviceDto(StateDto stateDto) {
        ObjectMapper objectMapper = new ObjectMapper();

        MonitorDeviceDto monitorDeviceDto = new MonitorDeviceDto();
        BeanUtils.copyProperties(stateDto, monitorDeviceDto);
        monitorDeviceDto.setGpsUpdated(stateDto.getGps().getUpdated());
        monitorDeviceDto.setGpsSignalLevel(stateDto.getGps().getSignalLevel());
        monitorDeviceDto.setGpsLocLat(stateDto.getGps().getLocation().getLat());
        monitorDeviceDto.setGpsLocLon(stateDto.getGps().getLocation().getLng());
        monitorDeviceDto.setGpsHeading(stateDto.getGps().getHeading());
        monitorDeviceDto.setGpsSpeed(stateDto.getGps().getSpeed());
        monitorDeviceDto.setGpsAlt(stateDto.getGps().getAlt());
        monitorDeviceDto.setGsmUpdated(stateDto.getGsm().getUpdated());
        monitorDeviceDto.setGsmRoaming(stateDto.getGsm().getRoaming());
        monitorDeviceDto.setGsmSignalLevel(stateDto.getGsm().getSignalLevel());
        monitorDeviceDto.setGsmNetworkName(stateDto.getGsm().getNetworkName());

        try {
            monitorDeviceDto.setInputs(objectMapper.writeValueAsString(stateDto.getInputs()));
            monitorDeviceDto.setOutputs(objectMapper.writeValueAsString(stateDto.getOutputs()));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        return monitorDeviceDto;
    }
}
