package de.felix.smartcafe.dto;

import de.felix.smartcafe.security.Roles;
import de.felix.smartcafe.validation.ValidEnum;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class UserSignUpDto {
    private String firstName;
    private String lastName;
    private String email;
    private String password;

    @ValidEnum(enumClass = Roles.class)
    private Set<Roles> roles;
}
