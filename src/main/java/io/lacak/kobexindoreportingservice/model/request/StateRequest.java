package io.lacak.kobexindoreportingservice.model.request;

import lombok.Data;

import java.util.List;

@Data
public class StateRequest {
private String hash;
private List<Integer> trackerId;
}
