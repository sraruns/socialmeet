package com.social.meet.mapper;

import com.social.meet.dto.UserDto;
import com.social.meet.models.Users;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    UserMapper mapper = new UserMapper();

    @Test
    void mapsEntityToDto() {
        Users user = new Users();
        user.setId(1);
        user.setUsername("alice");
        user.setName("Alice");
        user.setAge(25);
        user.setGender("FEMALE");
        user.setSocialStatus("SINGLE");

        UserDto dto = mapper.toDto(user);

        assertThat(dto.id()).isEqualTo(1);
        assertThat(dto.username()).isEqualTo("alice");
        assertThat(dto.age()).isEqualTo(25);
    }

    @Test
    void mapsDtoToEntity() {
        UserDto dto = new UserDto(null, "bob", "Bob", 30, "MALE", "MARRIED");

        Users user = mapper.toEntity(dto);

        assertThat(user.getUsername()).isEqualTo("bob");
        assertThat(user.getAge()).isEqualTo(30);
        assertThat(user.getIsFraud()).isNull();
    }
}
