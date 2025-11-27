package io.lacak.kobexindoreportingservice.model.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GeofencesRequest {
    private String name;
    private List<PathRequest> path;
    private String type;
    private PathRequest center;
    private Double radius;
}
