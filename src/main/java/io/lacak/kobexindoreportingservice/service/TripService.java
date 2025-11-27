package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.entity.GroupAccess;
import io.lacak.kobexindoreportingservice.repository.DeviceRepository;
import io.lacak.kobexindoreportingservice.repository.GroupAccessRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import io.lacak.kobexindoreportingservice.enums.TripStatus;
import io.lacak.kobexindoreportingservice.mapper.TripMapper;
import io.lacak.kobexindoreportingservice.entity.Trip;
import io.lacak.kobexindoreportingservice.model.TripMessage;
import io.lacak.kobexindoreportingservice.repository.TripRepository;

import lombok.RequiredArgsConstructor;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripService {

    private final TripRepository tripRepository;

    private final ReportService reportService;

    private final TripMapper tripMapper;
    private final DeviceRepository deviceRepository;
    private final GroupAccessRepository groupAccessRepository;

    public Trip injectToDB(TripMessage tripMessage) {
        Trip trip = tripMapper.mapTripMessageToTrip(tripMessage);
        tripRepository.injectTrips(trip);
        log.info("Inject Trip to DB : {}", trip);

        if (trip.getStatus() == TripStatus.LOAD)
            reportService.createDailyReport(trip.getDeviceId());

        groupAccessRepository.insertOnKeyUpdate(tripMessage.getGroupId(),
            tripMessage.getGroupName());
        Optional<GroupAccess> groupAccessOptional =
            groupAccessRepository.findBygroupIdFlespi(tripMessage.getGroupId());
        Long groupId = 1L;
        if (groupAccessOptional.isPresent())
            groupId = groupAccessOptional.get().getId();

        deviceRepository.insertOnKeyUpdate(tripMessage.getDeviceName(), tripMessage.getDeviceId(),
            groupId);

        return trip;
    }

    public void injectTripOht(TripMessage tripMessage) {
        Trip trip = tripMapper.mapTripMessageToTrip(tripMessage);

        tripRepository.injectTrips(trip);
        log.info("Inject Trip OHT to DB : {}", trip);

        if (trip.getStatus() == TripStatus.LOAD)
            reportService.createDailyReportOht(trip.getDeviceId());

        groupAccessRepository.insertOnKeyUpdate(tripMessage.getGroupId(),
            tripMessage.getGroupName());
        Optional<GroupAccess> groupAccessOptional =
            groupAccessRepository.findBygroupIdFlespi(tripMessage.getGroupId());
        Long groupId = 1L;
        if (groupAccessOptional.isPresent())
            groupId = groupAccessOptional.get().getId();

        deviceRepository.insertOnKeyUpdate(tripMessage.getDeviceName(), tripMessage.getDeviceId(),
            groupId);
    }

}
