package com.social.meet.service;

import com.social.meet.dto.PagedResponse;
import com.social.meet.dto.UserDto;
import com.social.meet.exception.UserExistsException;
import com.social.meet.mapper.UserMapper;
import com.social.meet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
  private final UserMapper userMapper;
  private final UserRepository userRepository;

  public void saveUser(UserDto userDto) {
    checkDuplicateUsername(userDto.username());

    try {
      userRepository.save(userMapper.toEntity(userDto));
    } catch (DataIntegrityViolationException e) {
      if (e.getMessage().contains("USERNAME")) {
        throw new UserExistsException(userDto.username(), true);
      }
      throw e;
    }
  }

  public PagedResponse<UserDto> getAllUsers(int page, int size) {
    int total = userRepository.countAllUsers();
    List<UserDto> content = userRepository.findAllUsers(page, size).stream()
        .map(userMapper::toDto)
        .toList();
    int totalPages = size == 0 ? 1 : (int) Math.ceil((double) total / size);
    return new PagedResponse<>(content, page, size, total, totalPages);
  }

  private void checkDuplicateUsername(String username) {
    if (userRepository.existsByUsername(username)) {
      throw new UserExistsException(username, true);
    }
  }
}
