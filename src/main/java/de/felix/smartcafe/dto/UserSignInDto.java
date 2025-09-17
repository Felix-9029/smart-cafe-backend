package de.felix.smartcafe.dto;
import lombok.*;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class UserSignInDto {
    private String email;
    private String password;
}
