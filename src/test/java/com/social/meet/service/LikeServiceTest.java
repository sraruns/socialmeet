package com.social.meet.service;

import com.social.meet.exception.FraudUserException;
import com.social.meet.models.Users;
import com.social.meet.repository.LikeRepository;
import com.social.meet.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LikeServiceTest {

    @Mock LikeRepository likeRepository;
    @Mock FraudService fraudService;
    @Mock UserRepository userRepository;

    @InjectMocks LikeService likeService;

    @Test
    void skipsSelfLike() {
        likeService.likeUser(1, 1);

        verifyNoInteractions(likeRepository, userRepository, fraudService);
    }

    @Test
    void blocksFraudUserFromLiking() {
        Users fraudUser = new Users();
        fraudUser.setId(2);
        fraudUser.setUsername("bad_actor");
        fraudUser.setIsFraud(true);

        when(userRepository.findById(2)).thenReturn(Optional.of(fraudUser));

        assertThatThrownBy(() -> likeService.likeUser(2, 5))
            .isInstanceOf(FraudUserException.class)
            .hasMessageContaining("bad_actor");

        verify(likeRepository, never()).recordLikes(any(), any());
    }

    @Test
    void recordsLikeAndChecksFraudForLegitUser() {
        Users user = new Users();
        user.setId(3);
        user.setIsFraud(false);

        when(userRepository.findById(3)).thenReturn(Optional.of(user));

        likeService.likeUser(3, 7);

        verify(likeRepository).recordLikes(3, 7);
        verify(fraudService).checkAndMarkFraud(3);
    }

    @Test
    void recordsLikeWhenUserNotInRepository() {
        when(userRepository.findById(4)).thenReturn(Optional.empty());

        likeService.likeUser(4, 8);

        verify(likeRepository).recordLikes(4, 8);
        verify(fraudService).checkAndMarkFraud(4);
    }
}
