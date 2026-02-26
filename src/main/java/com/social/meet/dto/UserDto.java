package com.social.meet.dto;

import com.social.meet.models.Users;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserDto(
    Integer id,
    @NotBlank(message = "Username is mandatory and cannot be empty") String username,
    @NotBlank(message = "Name is mandatory") String name,
    @NotNull(message = "Age is mandatory") Integer age,
    String gender,
    String socialStatus) {

  public UserDto(Users users) {
    this(users.getId(), users.getUsername(), users.getName(), users.getAge(), users.getGender(), users.getSocialStatus());
  }
}
