package com.social.meet.service;

import com.social.meet.dto.UserDto;
import com.social.meet.exception.InvalidUserDataException;
import com.social.meet.exception.UserExistsException;
import com.social.meet.mapper.UserMapper;
import com.social.meet.models.Gender;
import com.social.meet.models.SocialStatus;
import com.social.meet.models.Users;
import com.social.meet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserCsvImportService {

  private final UserMapper userMapper;
  private final UserRepository userRepository;

  public void importFromCsv(MultipartFile file) throws IOException {
    if (file.isEmpty()) throw new InvalidUserDataException("CSV file is empty");

    CSVFormat format = CSVFormat.DEFAULT.builder()
        .setHeader()
        .setSkipHeaderRecord(true)
        .setTrim(true)
        .setIgnoreEmptyLines(true)
        .build();

    List<Users> users = new ArrayList<>();
    try (CSVParser parser = CSVParser.parse(new InputStreamReader(file.getInputStream()), format)) {
      int lineNum = 1;
      for (CSVRecord record : parser) {
        lineNum++;
        users.add(parseRecord(record, lineNum));
      }
    }

    log.info("Bulk inserting {} users from CSV", users.size());
    try {
      userRepository.batchInsertUsers(users);
    } catch (DataIntegrityViolationException e) {
      if (e.getMessage().contains("USERNAME"))
        throw new UserExistsException("One or more usernames already exist");
      throw e;
    }
  }

  private Users parseRecord(CSVRecord record, int lineNum) {
    String username = record.get("username");
    String name     = record.get("name");
    int age         = parseAge(record.get("age"), lineNum);
    String gender   = validateEnum(Gender.class, record.get("gender"), "gender", lineNum);
    String status   = validateEnum(SocialStatus.class, record.get("social_status"), "social_status", lineNum);
    return userMapper.toEntity(new UserDto(null, username, name, age, gender, status));
  }

  private int parseAge(String raw, int lineNum) {
    try { return Integer.parseInt(raw); }
    catch (NumberFormatException e) {
      throw new InvalidUserDataException("Invalid age at line " + lineNum);
    }
  }

  private <E extends Enum<E>> String validateEnum(Class<E> type, String value, String field, int lineNum) {
    try { Enum.valueOf(type, value); return value; }
    catch (IllegalArgumentException e) {
      throw new InvalidUserDataException("Invalid " + field + " '" + value + "' at line " + lineNum);
    }
  }
}
