package io.lacak.kobexindoreportingservice.model.response;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Builder
public class JWTResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = -8308335093425111761L;
    private String accessToken;
}
