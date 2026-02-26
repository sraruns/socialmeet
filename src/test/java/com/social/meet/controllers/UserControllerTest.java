package com.social.meet.controllers;

import com.social.meet.dto.PagedResponse;
import com.social.meet.dto.UserDto;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock private UserService userService;
    @Mock private UserCsvImportService csvImportService;
    @Mock private LikeService likeService;
    @Mock private VisitorService visitorService;

    @InjectMocks
    private UserController userController;

    @Test
    void likeUser() {
        userController.likeUser(1, 2);
        verify(likeService).likeUser(1, 2);
    }

    @Test
    void visitUser() {
        userController.visitUser(1, 2);
        verify(visitorService).visitUser(1, 2);
    }

    @Test
    void bulkLoadUsersFromCsv() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "users.csv", "text/csv", new byte[1]);
        userController.bulkLoadUsersFromCsv(file);
        verify(csvImportService).importFromCsv(file);
    }

    @Test
    void getVisitorsByUserId() {
        UserDto dto = new UserDto(2, "alice", "Alice", 25, "GENTLEMAN", "SOLO_EXPLORER");
        PagedResponse<UserDto> paged = new PagedResponse<>(List.of(dto), 0, 20, 1, 1);

        when(visitorService.getAllVisitors(1, 0, 20)).thenReturn(paged);

        var response = userController.getVisitorsByUserId(1, 0, 20);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().content()).hasSize(1);
    }

    @Test
    void registerUser() {
        UserDto dto = new UserDto(null, "john", "John", 25, "GENTLEMAN", "SOLO_EXPLORER");
        userController.registerUser(dto);
        verify(userService).saveUser(dto);
    }

    @Test
    void getAllUsers() {
        UserDto dto = new UserDto(null, "alice", "Alice", 30, "GENTLEMAN", "SOLO_EXPLORER");
        PagedResponse<UserDto> paged = new PagedResponse<>(List.of(dto), 0, 20, 1, 1);
        when(userService.getAllUsers(0, 20)).thenReturn(paged);

        var response = userController.getAllUsers(0, 20);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().content()).hasSize(1);
    }
}
