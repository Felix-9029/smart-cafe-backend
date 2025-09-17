package de.felix.smartcafe.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import de.felix.smartcafe.security.Roles;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@IdClass(UserRoleId.class)
@Entity(name = "UserRole")
@Table(name = "user_roles")
@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class UserRole {
    @Id
    @ManyToOne
    @JoinColumn(name = "user_id_fk")
    @JsonBackReference
    @JsonIgnore
    @ToString.Exclude
    private User user;

    @Id
    @NotNull
    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    private Roles role;
}
