package de.felix.smartcafe.controller;

import de.felix.smartcafe.dto.MessageDto;
import de.felix.smartcafe.dto.MessageType;
import de.felix.smartcafe.dto.UserSignInDto;
import de.felix.smartcafe.dto.UserSignUpDto;
import de.felix.smartcafe.mapper.UserMapper;
import de.felix.smartcafe.security.JwtUtil;
import de.felix.smartcafe.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtils;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, JwtUtil jwtUtils, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.userService = userService;
    }

    @PostMapping("/signin")
    public String authenticateUser(@RequestBody UserSignInDto userSignInDto) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        userSignInDto.getEmail(),
                        userSignInDto.getPassword()
                )
        );
        var principal = (UserDetails) authentication.getPrincipal();
        // Hole die User-ID aus deiner User-Entity
        var userId = userService.getUserByEmail(principal.getUsername()).getId();
        return jwtUtils.generateToken(userId);
    }


    @PostMapping(value = "/signup", produces = "application/json")
    public String registerUser(@RequestBody @Valid UserSignUpDto userSignUpDto) {
        if (userService.existsEmail(userSignUpDto.getEmail())) {
            return new MessageDto(MessageType.ERROR, "Error: Email is already in use!").toString();
        }
        var newUser = UserMapper.INSTANCE.userSignUpDtoToUser(userSignUpDto);
        newUser.setPassword(passwordEncoder.encode(userSignUpDto.getPassword()));
        userService.saveUser(newUser);
        return new MessageDto(MessageType.SUCCESS, "User registered successfully!").toString();
    }
}
