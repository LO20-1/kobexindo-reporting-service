package io.lacak.kobexindoreportingservice.converter;

import io.lacak.kobexindoreportingservice.enums.TimezoneEnum;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class TimezoneEnumConverter implements AttributeConverter<TimezoneEnum, String> {

    @Override
    public String convertToDatabaseColumn(TimezoneEnum timezoneEnum) {
        if (timezoneEnum.equals(TimezoneEnum.GMT_7))
            return "GMT+7";

        if (timezoneEnum.equals(TimezoneEnum.GMT_8))
            return "GMT+8";

        if (timezoneEnum.equals(TimezoneEnum.GMT_9))
            return "GMT+9";

        return "GMT+7";
    }

    @Override
    public TimezoneEnum convertToEntityAttribute(String s) {
        if (s.equalsIgnoreCase("GMT+7"))
            return TimezoneEnum.GMT_7;

        if (s.equalsIgnoreCase("GMT+8"))
            return TimezoneEnum.GMT_8;

        if (s.equalsIgnoreCase("GMT+9"))
            return TimezoneEnum.GMT_9;

        return TimezoneEnum.GMT_7;
    }
}
