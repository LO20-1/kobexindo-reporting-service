package io.lacak.kobexindoreportingservice.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRequest {
    @NotBlank(message = "name must be filled")
    private String name;
    @NotBlank(message = "email must be filled")
    private String email;
    @NotBlank(message = "password must be filled")
    private String password;
    @NotNull(message = "groupAccessId must be filled")
    private Long groupAccessId;
}
