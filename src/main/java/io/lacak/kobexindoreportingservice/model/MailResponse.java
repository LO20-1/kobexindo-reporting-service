package io.lacak.kobexindoreportingservice.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class MailResponse {
    
    Boolean success;
    List<String> sentTo;
}
