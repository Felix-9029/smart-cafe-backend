package de.felix.smartcafe.mapper;

import de.felix.smartcafe.domain.UserRole;
import de.felix.smartcafe.dto.UserSignUpDto;
import de.felix.smartcafe.security.Roles;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;
import de.felix.smartcafe.domain.User;

import java.util.HashSet;
import java.util.Set;

@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    @Mapping(target = "userRolesSet", source = "roles", qualifiedByName = "roleToUserRoleSet")
    @Mapping(target = "password", ignore = true)
    User userSignUpDtoToUser(UserSignUpDto userSignUpDto);

    @Named("roleToUserRoleSet")
    default Set<UserRole> roleToUserRoleSet(Set<Roles> roleSet) {
        if (roleSet == null) {
            return null;
        }

        var userRoleSet = new HashSet<UserRole>();
        for (var roles : roleSet) {
            var userRole = new UserRole();
            userRole.setRole(roles);
            userRoleSet.add(userRole);
        }
        return userRoleSet;
    }
}
