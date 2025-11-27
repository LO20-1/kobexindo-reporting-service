package io.lacak.kobexindoreportingservice.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.lacak.kobexindoreportingservice.model.dto.StateDto;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class LacakResponse<K extends Serializable> implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("list")
    private List<K> list;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonProperty("user_time")
    private Date userTime;

    private Map<Integer, StateDto> states;

    private boolean success;
}
