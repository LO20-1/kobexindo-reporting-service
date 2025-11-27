package io.lacak.kobexindoreportingservice.util;

import io.lacak.kobexindoreportingservice.enums.TimezoneEnum;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

public class TimeUtil {
    
    public static String convertSecondToTimeFormat(Double time){
        int seconds = time.intValue();
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;

        return String.format("%02d:%02d:%02d", h, m, s);
    }

    public static Instant convertStringToInstant(String timestamp){
        long milliseconds = new BigDecimal(timestamp).longValue();
        return Instant.ofEpochMilli(milliseconds*1000);
    }
    public static LocalDateTime getFirstDateOneDayPrevious(){
        LocalDateTime getNowDate = LocalDateTime.now().plusHours(7);
        return getNowDate.minus(1, ChronoUnit.DAYS)
                .withHour(6)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
    }

    public static LocalDateTime getEndDateOneDayPrevious(){
        LocalDateTime getNowDate = LocalDateTime.now().plusHours(7);
        return getNowDate
                .withHour(5)
                .withMinute(59)
                .withSecond(59)
                .withNano(0);
    }
    public static String convertLocalDateTime(String pattern, LocalDateTime localDateTime){
        if (localDateTime == null)
            return null;

        return DateTimeFormatter.ofPattern(pattern).format(localDateTime);
    }

    private TimeUtil(){}
    public static LocalDateTime convertLocalDateTimeFromString(String pattern, String localDateTime){
        DateTimeFormatter format = DateTimeFormatter.ofPattern(pattern);
        return LocalDateTime.parse(localDateTime, format);
    }
    public static String convertFromSeconds(Double s){
        return String.format("%02d:%02d:%02d",
            TimeUnit.SECONDS.toHours(s.longValue()),
            TimeUnit.SECONDS.toMinutes(s.longValue()) -
                TimeUnit.HOURS.toMinutes(TimeUnit.SECONDS.toHours(s.longValue())), // The change is in this line
            TimeUnit.SECONDS.toSeconds(s.longValue()) -
                TimeUnit.MINUTES.toSeconds(TimeUnit.SECONDS.toMinutes(s.longValue())));
    }

    public static String getTimeFromInstant(Instant timeInstant){
        Long epochMili = timeInstant.toEpochMilli();
        Instant instant = Instant.ofEpochSecond(epochMili);
        return DateTimeFormatter.ofPattern("HH:mm:ss")
            .withZone(ZoneOffset.ofHours(7))
            .format(instant);
    }

    public static Long convertToEpochMili(Instant timeInstant){
        return timeInstant.toEpochMilli();
    }

    public static String convertLocaldatetimeToStringWithTimezone(TimezoneEnum zoneEnum,
        String pattern, String localDateTime) {
        String dateTimeRequest = convertLocalDateTime(pattern, getFromTimeZone(zoneEnum,
            convertLocalDateTimeFromString(pattern, localDateTime)));

        return dateTimeRequest;
    }
    public static LocalDateTime getFromTimeZone(TimezoneEnum zoneEnum, LocalDateTime dateTimeRequest){
        if (zoneEnum.equals(TimezoneEnum.GMT_8))
            return convertLocalDateWithTimeZone(dateTimeRequest, "GMT+8","GMT+7");

        if (zoneEnum.equals(TimezoneEnum.GMT_9))
            return convertLocalDateWithTimeZone(dateTimeRequest,"GMT+9","GMT+7");

        return dateTimeRequest;
    }

    public static LocalDateTime convertToTimeZoneFromGmt7(TimezoneEnum zoneEnum, LocalDateTime dateTimeRequest){
        if (zoneEnum.equals(TimezoneEnum.GMT_8))
            return convertLocalDateWithTimeZone(dateTimeRequest, "GMT+7","GMT+8");

        if (zoneEnum.equals(TimezoneEnum.GMT_9))
            return convertLocalDateWithTimeZone(dateTimeRequest,"GMT+7","GMT+9");

        return dateTimeRequest;
    }

    public static LocalDateTime convertLocalDateWithTimeZone(LocalDateTime oldDateTime, String timeZoneBefore, String timeZoneAfter ){
        LocalDateTime newDateTime = oldDateTime.atZone(ZoneId.of(timeZoneBefore)).
            withZoneSameInstant(ZoneId.of(timeZoneAfter)).toLocalDateTime();

        return newDateTime;
    }
    public static Long convertToEpochUtcWithTimeZone(TimezoneEnum zoneEnum,
        String pattern, String localDateTime){
        LocalDateTime getFromTimeZone = convertLocalDateTimeFromString(pattern, localDateTime);

        String offsetId = "+7";
        if (zoneEnum.equals(TimezoneEnum.GMT_8))
            offsetId = "+8";
        if (zoneEnum.equals(TimezoneEnum.GMT_9))
            offsetId = "+9";

        return getFromTimeZone.toEpochSecond(ZoneOffset.of(offsetId));
    }
}
