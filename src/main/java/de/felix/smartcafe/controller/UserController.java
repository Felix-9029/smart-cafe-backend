package de.felix.smartcafe.controller;

import de.felix.smartcafe.domain.User;
import de.felix.smartcafe.dto.MessageDto;
import de.felix.smartcafe.dto.MessageType;
import de.felix.smartcafe.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.validation.SmartValidator;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/person")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping(value = "/{id}", produces = "application/json")
    public User getUserById(Long id) {
        return userService.getUserById(id);
    }

    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping(value = "/{id}", produces = "application/json")
    public String deleteUserById(@PathVariable Long id) {
        try {
            userService.deleteUserById(id);
            return new MessageDto(MessageType.SUCCESS, "User deleted successfully").toString();
        } catch (RuntimeException _) {
            return new MessageDto(MessageType.ERROR, "User not found").toString();
        }
    }
}
