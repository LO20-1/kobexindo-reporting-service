package io.lacak.kobexindoreportingservice.service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.lacak.kobexindoreportingservice.model.MailResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Slf4j
public class DailyReportService {

    private final ReportService reportService;

    private final MailService mailService;

    @Scheduled(cron = "${app.cron.daily-email}", zone = "GMT+7")
    private void sendDailyReport(){
        log.info("Execute daily report in UTC : "+ LocalDateTime.now()+" And in UTC+7 : "+LocalDateTime.now().plusHours(7));
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ObjectMapper objectMapper = new ObjectMapper();
        try(XSSFWorkbook workbook = reportService.createXLSXReport()){
            workbook.write(stream);
            MailResponse response = mailService.sendEmail(workbook);
            log.info("Sending email : "+objectMapper.writeValueAsString(response));
        }catch(Exception e){
            e.printStackTrace();
        }
    }
}
