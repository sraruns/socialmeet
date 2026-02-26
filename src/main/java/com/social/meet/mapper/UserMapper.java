package com.social.meet.mapper;

import com.social.meet.dto.UserDto;
import com.social.meet.models.Users;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDto toDto(Users user) {
        if (user == null) throw new IllegalArgumentException("user must not be null");
        return new UserDto(user);
    }

    public Users toEntity(UserDto dto) {
        if (dto == null) throw new IllegalArgumentException("dto must not be null");

        Users user = new Users();
        user.setId(dto.id());
        user.setUsername(dto.username());
        user.setName(dto.name());
        user.setAge(dto.age());
        user.setGender(dto.gender());
        user.setSocialStatus(dto.socialStatus());
        return user;
    }
}
