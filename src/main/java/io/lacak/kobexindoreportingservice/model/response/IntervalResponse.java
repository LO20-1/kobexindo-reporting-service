package io.lacak.kobexindoreportingservice.model.response;

import lombok.Data;

import java.util.List;

@Data
public class IntervalResponse<K> {
    private List<K> result;
}
