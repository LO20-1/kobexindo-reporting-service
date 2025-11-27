package io.lacak.kobexindoreportingservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {
    private final FlespiSyncService flespiSyncService;
    private final LacakService lacakService;
    private final GsheetIntegrationService gsheetIntegrationService;

    @Scheduled(cron = "${app.cron.flespi-plugin-oht}", zone = "GMT+7")
    public void syncGeofenceFlespiOht(){
        log.info("Sync geofence plugin OHT Device at {}",new Date());
        flespiSyncService.syncGeofencePluginOht();
        log.info("Finish update plugin geofence OHT Device");
    }
    @Scheduled(cron = "${app.cron.flespi-plugin-dt}", zone = "GMT+7")
    public void syncGeofenceFlespiDt(){
        log.info("Sync geofence plugin DT Device at {}",new Date());
        flespiSyncService.syncGeofencePluginDt(lacakService.updateGeofenceZone());
        log.info("Finish update plugin geofence DT Device");
    }
    @Scheduled(cron = "${app.cron.gsheet.monitor-device}", zone = "GMT+7")
    public void syncGsheetMonitorDeviceCK(){
        log.info("Sync Gsheet monitor device state {}",new Date());
        gsheetIntegrationService.syncStateIntegration();
        log.info("Finish Sync Gsheet monitor device state");
    }
}
