package de.felix.smartcafe.service;

import de.felix.smartcafe.domain.User;
import de.felix.smartcafe.dto.UserEdit;
import de.felix.smartcafe.dto.UserNew;
import de.felix.smartcafe.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.SimpleErrors;
import org.springframework.validation.SmartValidator;

import java.util.Collections;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final SmartValidator smartValidator;

    public UserService(UserRepository userRepository, SmartValidator smartValidator) {
        this.userRepository = userRepository;
        this.smartValidator = smartValidator;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public String getUserSerializedById(Long id) {
        try {
            return getUserById(id).toString();
        } catch (RuntimeException _) {
            return "{\"Error\": \"User not found\"}";
        }
    }

    public boolean existsEmail(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var personOptional = userRepository.findByEmail(email);
        if (personOptional.isEmpty()) {
            throw new UsernameNotFoundException("User Not Found with email: " + email);
        }
        var person = personOptional.get();
        return new org.springframework.security.core.userdetails.User(
                person.getEmail(),
                person.getPassword(),
                Collections.emptyList()
        );
    }

    public User saveUser(User user) {
        var group = (user.getId() == null) ? UserNew.class : UserEdit.class;
        var errors = new SimpleErrors(user);
        smartValidator.validate(user, errors, group);
        if (errors.hasErrors()) {
            throw new IllegalArgumentException(errors.getAllErrors().toString());
        }
        for (var userRole : user.getUserRolesSet()) {
            userRole.setUser(user);
        }
        return userRepository.save(user);
    }

    public void deleteUserById(Long id) {
        var user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        userRepository.delete(user);
    }
}
