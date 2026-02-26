package com.social.meet.controllers;

import com.social.meet.dto.PagedResponse;
import com.social.meet.dto.UserDto;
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
  @PostMapping("/{userId}/likes/{likedUserId}")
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

  @Operation(summary = "Get all visitors of a user")
  @ApiResponse(responseCode = "200", description = "Paginated list of visitors")
  @GetMapping("/{userId}/visitors")
  public ResponseEntity<PagedResponse<UserDto>> getVisitorsByUserId(
      @PathVariable("userId") Integer userId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(visitorService.getAllVisitors(userId, page, size));
  }

  @Operation(summary = "Register a new user")
  @ApiResponse(responseCode = "201", description = "User created")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public void registerUser(@Valid @RequestBody UserDto userDto) {
    userService.saveUser(userDto);
  }

  @Operation(summary = "Get all users")
  @ApiResponse(responseCode = "200", description = "Paginated list of users")
  @GetMapping
  public ResponseEntity<PagedResponse<UserDto>> getAllUsers(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(userService.getAllUsers(page, size));
  }
}
