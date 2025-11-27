package io.lacak.kobexindoreportingservice.mapper;

import io.lacak.kobexindoreportingservice.model.request.PathRequest;
import io.lacak.kobexindoreportingservice.model.response.ZonePointResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PathMapper {
    @Mapping(source = "lat",target = "lat")
    @Mapping(source = "lng",target = "lon")
    PathRequest mapToPath(ZonePointResponse zonePointResponse);
}
