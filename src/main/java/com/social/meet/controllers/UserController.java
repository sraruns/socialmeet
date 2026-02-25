package com.social.meet.controllers;

import com.social.meet.dto.UserDto;
import com.social.meet.models.Users;
import com.social.meet.service.LikeService;
import com.social.meet.service.UserCsvImportService;
import com.social.meet.service.UserService;
import com.social.meet.service.VisitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management APIs")
public class UserController {

  private final UserService userService;
  private final UserCsvImportService csvImportService;
  private final LikeService likeService;
  private final VisitorService visitorService;

  @Operation(summary = "Like a user")
  @ApiResponse(responseCode = "204", description = "Liked successfully")
  @PutMapping("/{userId}/likes/{likedUserId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void likeUser(@PathVariable Integer userId, @PathVariable Integer likedUserId) {
    likeService.likeUser(userId, likedUserId);
  }

  @Operation(summary = "Record a profile visit")
  @ApiResponse(responseCode = "204", description = "Visit recorded")
  @PostMapping("/{userId}/visits/{visitorUserId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void visitUser(@PathVariable Integer userId, @PathVariable Integer visitorUserId) {
    visitorService.visitUser(userId, visitorUserId);
  }

  @Operation(summary = "Bulk load users from CSV")
  @ApiResponse(responseCode = "201", description = "Users imported")
  @PostMapping("/bulk/csv")
  @ResponseStatus(HttpStatus.CREATED)
  public void bulkLoadUsersFromCsv(@RequestParam("file") MultipartFile file) throws IOException {
    csvImportService.importFromCsv(file);
  }

  @Operation(summary = "Get recent visitors of a user")
  @ApiResponse(responseCode = "200", description = "List of visitors")
  @GetMapping("/{userId}/visitors")
  public ResponseEntity<List<UserDto>> getVisitorsByUserId(@PathVariable("userId") Integer userId) {
    List<Users> visitors = visitorService.getVisitorsInWindow(userId, 10);
    List<UserDto> visitorDtos = visitors.stream().map(UserDto::new).toList();
    return ResponseEntity.ok(visitorDtos);
  }

  @Operation(summary = "Register a new user")
  @ApiResponse(responseCode = "201", description = "User created")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public void registerUser(@Valid @RequestBody UserDto userDto) {
    userService.saveUser(userDto);
  }

  @Operation(summary = "Get all users")
  @ApiResponse(responseCode = "200", description = "List of users")
  @GetMapping
  public ResponseEntity<List<UserDto>> getAllUsers() {
    List<UserDto> usersDto = userService.getAllUsers();
    return ResponseEntity.ok(usersDto);
  }
}
