package com.social.meet.controllers;

import com.social.meet.dto.UserDto;
import com.social.meet.exception.FraudUserException;
import com.social.meet.exception.InvalidUserDataException;
import com.social.meet.exception.UserExistsException;
import com.social.meet.models.Users;
import com.social.meet.service.LikeService;
import com.social.meet.service.UserCsvImportService;
import com.social.meet.service.UserService;
import com.social.meet.service.VisitorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private UserCsvImportService csvImportService;

    @Mock
    private LikeService likeService;

    @Mock
    private VisitorService visitorService;

    @InjectMocks
    private UserController userController;

    @Test
    void likeUser_success() {
        userController.likeUser(1, 2);
        verify(likeService).likeUser(1, 2);
    }

    @Test
    void likeUser_fraudUserThrowsException() {
        doThrow(new FraudUserException("fraudster"))
            .when(likeService).likeUser(1, 2);

        assertThatThrownBy(() -> userController.likeUser(1, 2))
            .isInstanceOf(FraudUserException.class);
    }

    @Test
    void visitUser_success() {
        userController.visitUser(1, 2);
        verify(visitorService).visitUser(1, 2);
    }

    @Test
    void visitUser_fraudUserThrowsException() {
        doThrow(new FraudUserException("fraudster"))
            .when(visitorService).visitUser(1, 2);

        assertThatThrownBy(() -> userController.visitUser(1, 2))
            .isInstanceOf(FraudUserException.class);
    }

    @Test
    void bulkLoadUsersFromCsv_success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "users.csv",
            "text/csv",
            "username,name,age,gender,social_status\njohn,John Doe,25,GENTLEMAN,SOLO_EXPLORER".getBytes()
        );

        userController.bulkLoadUsersFromCsv(file);
        verify(csvImportService).importFromCsv(file);
    }

    @Test
    void bulkLoadUsersFromCsv_emptyFileThrowsException() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "empty.csv", "text/csv", new byte[0]);

        doThrow(new InvalidUserDataException("CSV file is empty"))
            .when(csvImportService).importFromCsv(file);

        assertThatThrownBy(() -> userController.bulkLoadUsersFromCsv(file))
            .isInstanceOf(InvalidUserDataException.class);
    }

    @Test
    void bulkLoadUsersFromCsv_duplicateUserThrowsException() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", "users.csv", "text/csv",
            "username,name,age,gender,social_status\njohn,John Doe,25,GENTLEMAN,SOLO_EXPLORER".getBytes()
        );

        doThrow(new UserExistsException("One or more usernames already exist"))
            .when(csvImportService).importFromCsv(file);

        assertThatThrownBy(() -> userController.bulkLoadUsersFromCsv(file))
            .isInstanceOf(UserExistsException.class);
    }

    @Test
    void getVisitorsByUserId_returnsVisitors() {
        Users visitor1 = createUser(2, "alice", "Alice");
        Users visitor2 = createUser(3, "bob", "Bob");

        when(visitorService.getVisitorsInWindow(1, 10))
            .thenReturn(Arrays.asList(visitor1, visitor2));

        var response = userController.getVisitorsByUserId(1);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().get(0).username()).isEqualTo("alice");
    }

    @Test
    void registerUser_success() {
        UserDto userDto = createUserDto("john", "John Doe", 25);

        userController.registerUser(userDto);
        verify(userService).saveUser(userDto);
    }

    @Test
    void registerUser_duplicateUserThrowsException() {
        UserDto userDto = createUserDto("john", "John Doe", 25);

        doThrow(new UserExistsException("john"))
            .when(userService).saveUser(any(UserDto.class));

        assertThatThrownBy(() -> userController.registerUser(userDto))
            .isInstanceOf(UserExistsException.class);
    }

    @Test
    void getAllUsers_returnsUserList() {
        UserDto user1 = createUserDto("alice", "Alice", 30);
        UserDto user2 = createUserDto("bob", "Bob", 28);

        when(userService.getAllUsers()).thenReturn(Arrays.asList(user1, user2));

        var response = userController.getAllUsers();

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).hasSize(2);
    }

    @Test
    void getAllUsers_emptyList() {
        when(userService.getAllUsers()).thenReturn(List.of());

        var response = userController.getAllUsers();

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isEmpty();
    }

    private Users createUser(Integer id, String username, String name) {
        Users user = new Users();
        user.setId(id);
        user.setUsername(username);
        user.setName(name);
        user.setAge(25);
        user.setGender("GENTLEMAN");
        user.setSocialStatus("SOLO_EXPLORER");
        return user;
    }

    private UserDto createUserDto(String username, String name, int age) {
        return new UserDto(null, username, name, age, "GENTLEMAN", "SOLO_EXPLORER");
    }
}
