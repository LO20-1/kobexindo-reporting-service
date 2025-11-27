package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.util.TimeUtil;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import io.lacak.kobexindoreportingservice.model.MailResponse;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender javaMailSender;

    @Value("#{'${email.to}'.split(',')}")
    List<String> to;
    @Value("${email.from}")
    String from;
    @Value("#{'${email.bcc}'.split(',')}")
    List<String> bcc;

    public List<String[]> bccSelector(){
        return getBcc(bcc);
    }

    public MailResponse sendEmail(XSSFWorkbook workbook) throws MessagingException{
        //Initialize date
        LocalDateTime firstDate = TimeUtil.getFirstDateOneDayPrevious();
        LocalDateTime endDate = TimeUtil.getEndDateOneDayPrevious();
        String periodeExcel = TimeUtil.convertLocalDateTime("yyyy-MM-dd HH:mm", firstDate)+
                " - "+TimeUtil.convertLocalDateTime("yyyy-MM-dd HH:mm", endDate);
        String createdDate = TimeUtil.convertLocalDateTime("yyyy-MM-dd", endDate)+", 06:00";

        MailResponse mailResponse = new MailResponse();
        mailResponse.setSuccess(true);
        mailResponse.setSentTo(to);

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            workbook.write(bos);
        }catch(Exception e){
            e.printStackTrace();
        }
        byte[] excelBytes = bos.toByteArray();

        ByteArrayResource resource = new ByteArrayResource(excelBytes);

        for(String[] thisBcc:bccSelector()) {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to.toArray(new String[to.size()]));
            helper.setBcc(thisBcc);
            helper.setFrom(from);
            helper.setSubject("Payload summary report for the period: "+periodeExcel);
            helper.setText("Payload summary report for the period: "+periodeExcel+
                    "<br>Attached report was created automatically at "+createdDate, true);

            helper.addAttachment("Daily_Report.xlsx", resource);

            message.addHeader("X-SES-CONFIGURATION-SET", "default-SES-configuration-set");              // header for AWS SES monitoring

          
            javaMailSender.send(message);
        }

        return mailResponse;
    }

    public List<String[]> getBcc(List<String> bcc){
        List<String[]> bbc= new ArrayList<>();
        bbc.add(bcc.toArray(new String[bcc.size()]));
        return bbc;
    }
}
