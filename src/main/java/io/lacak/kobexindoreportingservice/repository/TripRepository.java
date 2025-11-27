package io.lacak.kobexindoreportingservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import io.lacak.kobexindoreportingservice.entity.Trip;
import jakarta.transaction.Transactional;

@Component
public interface TripRepository extends JpaRepository<Trip, Long>{
    @Transactional
    @Modifying
    @Query(value = "INSERT INTO "+
            "trip(trip_id,begin_ts,end_ts,duration,trip_date,trip_time,trip_status,travel_time," +
            "payload,duration_time,stop_time,average_speed,max_speed,mileage,timestamp,device_id,empty_stop_time_engineoff,calc_device_unique) "+
        "VALUES "+
            "(:#{#trip.tripId},:#{#trip.begin},:#{#trip.end},:#{#trip.duration},:#{#trip.date},:#{#trip.time},:#{#trip.status.name()} " +
            ",:#{#trip.travelTime},:#{#trip.payload},:#{#trip.durationTime},:#{#trip.stopTime},:#{#trip.averageSpeed}," +
            ":#{#trip.maxSpeed},:#{#trip.mileage},:#{#trip.timestamp},:#{#trip.deviceId},:#{#trip.emptyStopTimeEngineOff},concat(:#{#trip.tripId},'-',:#{#trip.deviceId})) "+
        "ON DUPLICATE KEY UPDATE "+
            "trip_id = :#{#trip.tripId},"+
            "device_id = :#{#trip.deviceId},"+
            "begin_ts = :#{#trip.begin},"+
            "end_ts = :#{#trip.end},"+
            "duration = :#{#trip.duration},"+
            "trip_date = :#{#trip.date},"+
            "trip_time = :#{#trip.time},"+
            "trip_status = :#{#trip.status.name()} ,"+
            "travel_time = :#{#trip.travelTime},"+
            "payload = :#{#trip.payload},"+
            "duration_time = :#{#trip.durationTime},"+
            "stop_time = :#{#trip.stopTime},"+
            "average_speed = :#{#trip.averageSpeed},"+
            "max_speed = :#{#trip.maxSpeed},"+
            "mileage = :#{#trip.mileage},"+
            "timestamp = :#{#trip.timestamp}," +
            "empty_stop_time_engineoff = :#{#trip.emptyStopTimeEngineOff}," +
            "calc_device_unique = concat(:#{#trip.tripId},'-',:#{#trip.deviceId}) ;", nativeQuery = true)
    void injectTrips(@Param("trip") Trip trip);

    @Query(value = "select " +
            "   * " +
            "from " +
            "   trip " +
            "where " +
            "   (`trip_date` LIKE DATE_FORMAT(SUBDATE(current_date(), INTERVAL 1 DAY),'%d %b %Y') AND trip_time > '18:00') " +
            "    OR " +
            "   (`trip_date` LIKE DATE_FORMAT(SUBDATE(current_date(), INTERVAL 0 DAY),'%d %b %Y') AND trip_time < '06:00') ;", nativeQuery = true)
    List<Trip> getRawReportData();

    @Query(value = "select "+
            "    * " +
            "from " +
            "   trip "+
            "where " +
            "   str_to_date(concat(trip_date,' ',trip_time),'%d %b %Y %H:%i:%s') >= (select max(str_to_date(concat(trip_date,' ',trip_time),'%d %b %Y %H:%i:%s')) from trip where trip_status = 'LOAD' " +
            "   AND device_id = :deviceId " +
            "   AND str_to_date(concat(trip_date,' ',trip_time),'%d %b %Y %H:%i:%s') < (select max(str_to_date(concat(trip_date,' ',trip_time),'%d %b %Y %H:%i:%s')) from trip where trip_status = 'LOAD' AND device_id = :deviceId )) "+
            "   AND str_to_date(concat(trip_date,' ',trip_time),'%d %b %Y %H:%i:%s') < (select max(str_to_date(concat(trip_date,' ',trip_time),'%d %b %Y %H:%i:%s')) from trip where trip_status = 'LOAD' AND device_id = :deviceId ) "+
            "   AND device_id = :deviceId " +
            "order by str_to_date(concat(trip_date,' ',trip_time),'%d %b %Y %H:%i:%s') ASC;", nativeQuery = true)
    List<Trip> getLastTripCycle(@Param("deviceId") Long deviceId);
}
