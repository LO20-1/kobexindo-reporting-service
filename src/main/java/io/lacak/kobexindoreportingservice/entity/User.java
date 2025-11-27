package io.lacak.kobexindoreportingservice.entity;

import io.lacak.kobexindoreportingservice.enums.TimezoneEnum;
import io.lacak.kobexindoreportingservice.converter.TimezoneEnumConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "users")
public class User extends AbstractAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", length = 255)
    private String name;

    @Column(name = "email", length = 255, unique = true)
    private String email;

    @Column(name = "password", length = 255)
    private String password;
    @ManyToOne()
    @JoinColumn(name = "group_access_id", referencedColumnName = "id")
    private GroupAccess groupAccess;
    @NotNull
    @Column(name = "timezone")
    @Convert(converter = TimezoneEnumConverter.class)
    private TimezoneEnum timezone = TimezoneEnum.GMT_7;
}
