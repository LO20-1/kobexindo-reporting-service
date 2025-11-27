package io.lacak.kobexindoreportingservice.repository;

import java.util.List;

import io.lacak.kobexindoreportingservice.entity.ReportRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import io.lacak.kobexindoreportingservice.entity.Report;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public interface ReportRepository extends JpaRepository<Report, Long>{
    
    @Query(value = "select " +
            "   * " +
            "from " +
            "   report " +
            "where " +
            "   (`report_date` LIKE '%' :startDate '%' AND report_time > '05:59') " +
            "    OR " +
            "   (`report_date` LIKE '%' :endDate '%' AND report_time < '06:00') ;", nativeQuery = true)
    List<Report> getCurrentReportData(String startDate, String endDate);

    @Query(value = "select "+
            "   * "+
            "from "+
            "   report "+
            "where "+
            "   device_id = :deviceId "+
            "AND "+
            "   report_date = DATE_FORMAT( :date ,'%d %b %Y') ;", nativeQuery = true)
    List<Report> getReportByDateAndDevice(@Param("deviceId") Long deviceId, @Param("date") String date);

    @Query(value = "select " +
            "   * " +
            "from " +
            "   (select *,str_to_date(concat(report_date,' ',report_time),'%d %b %Y %H:%i:%s') as dateTime from report) as dt " +
            "where " +
            "   (dt.dateTime >= str_to_date(concat(:startDateTime),'%d %b %Y %H:%i:%s') " +
            "and " +
            "   dt.dateTime <= str_to_date(concat(:endDateTime),'%d %b %Y %H:%i:%s')) " +
            "and " +
            "   dt.device_id in :deviceId " +
            "order by dt.device_id asc, dt.dateTime asc ", nativeQuery = true)
    List<Report> getReportByRequestParam(@Param("startDateTime") String startDateTime, @Param("endDateTime") String endDateTime, @Param("deviceId") List<Long> deviceId);
    @Query(value = "select " +
            "   * " +
            "from " +
            "   (select *,str_to_date(concat(report_date,' ',report_time),'%d %b %Y %H:%i:%s') as dateTime from report) as dt " +
            "where " +
            "   (dt.dateTime >= str_to_date(concat(:startDateTime),'%d %b %Y %H:%i:%s') " +
            "and " +
            "   dt.dateTime <= str_to_date(concat(:endDateTime),'%d %b %Y %H:%i:%s')) " +
            "and " +
            "   dt.device_id = :deviceId " +
            "order by dt.dateTime ASC ", nativeQuery = true)
    List<Report> getReportByRequestAndDevice(@Param("startDateTime") String startDateTime, @Param("endDateTime") String endDateTime, @Param("deviceId") Long deviceId);

    @Modifying
    @Query(value = "INSERT INTO report " +
                "(report_date," +
                "report_time," +
                "payload," +
                "loading_time," +
                "loading_travel_time," +
                "loading_stop_time," +
                "max_loaded_speed," +
                "average_loaded_speed," +
                "loaded_distance," +
                "dumping_time," +
                "time_end_dump," +
                "empty_travel_time," +
                "empty_stop_time," +
                "average_empty_speed," +
                "empty_distance," +
                "total_time," +
                "total_distance," +
                "max_empty_speed," +
                "device_id," +
                "report_id," +
                "empty_stop_time_engineoff) " +
            "VALUES" +
                "(:#{#report.date}," +
                ":#{#report.time}," +
                ":#{#report.payload}," +
                ":#{#report.loadingTime}," +
                ":#{#report.loadingTravelTime}," +
                ":#{#report.loadingStopTime}," +
                ":#{#report.maxLoadedSpeed}," +
                ":#{#report.averageLoadedSpeed}," +
                ":#{#report.loadedDistance}," +
                ":#{#report.dumpingTime}," +
                ":#{#report.timeEndDump}," +
                ":#{#report.emptyTravelTime}," +
                ":#{#report.emptyStopTime}," +
                ":#{#report.averageEmptySpeed}," +
                ":#{#report.emptyDistance}," +
                ":#{#report.totalTime}," +
                ":#{#report.totalDistance}," +
                ":#{#report.maxEmptySpeed}," +
                ":#{#report.deviceId}," +
                ":#{#report.reportId}," +
                ":#{#report.emptyStopTimeEngineOff}) " +
            " ON DUPLICATE KEY UPDATE " +
                "report_date = :#{#report.date}," +
                "report_time = :#{#report.time}," +
                "payload = :#{#report.payload}," +
                "loading_time = :#{#report.loadingTime}," +
                "loading_travel_time = :#{#report.loadingTravelTime}," +
                "loading_stop_time = :#{#report.loadingStopTime}," +
                "max_loaded_speed = :#{#report.maxLoadedSpeed}," +
                "average_loaded_speed = :#{#report.averageLoadedSpeed}," +
                "loaded_distance = :#{#report.loadedDistance}," +
                "dumping_time = :#{#report.dumpingTime}," +
                "time_end_dump = :#{#report.timeEndDump}," +
                "empty_travel_time = :#{#report.emptyTravelTime}," +
                "empty_stop_time = :#{#report.emptyStopTime}," +
                "average_empty_speed = :#{#report.averageEmptySpeed}," +
                "empty_distance = :#{#report.emptyDistance}," +
                "total_time = :#{#report.totalTime}," +
                "total_distance = :#{#report.totalDistance}," +
                "max_empty_speed = :#{#report.maxEmptySpeed}," +
                "device_id = :#{#report.deviceId}," +
                "report_id = :#{#report.reportId}," +
                "empty_stop_time_engineoff = :#{#report.emptyStopTimeEngineOff}", nativeQuery = true)
    void insertOnKeyUpdate(@Param("report") Report report);
}
