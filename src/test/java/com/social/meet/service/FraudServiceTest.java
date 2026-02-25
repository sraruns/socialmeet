package com.social.meet.service;

import com.social.meet.models.Users;
import com.social.meet.repository.LikeRepository;
import com.social.meet.repository.UserRepository;
import com.social.meet.repository.VisitorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FraudServiceTest {

    @Mock LikeRepository likeRepository;
    @Mock VisitorRepository visitorRepository;
    @Mock UserRepository userRepository;

    @InjectMocks FraudService fraudService;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(fraudService, "fraudThreshold", 100);
        ReflectionTestUtils.setField(fraudService, "timeWindowMinutes", 10);
    }

    @Test
    void flagsFraudWhenBothLikesAndVisitsExceedThreshold() {
        Users user = new Users();
        user.setId(1);
        user.setIsFraud(false);

        when(likeRepository.countLikesByUserInWindow(1, 10)).thenReturn(100);
        when(visitorRepository.countVisitsByUserInWindow(1, 10)).thenReturn(100);
        when(userRepository.findById(1)).thenReturn(user);

        fraudService.checkAndMarkFraud(1);

        verify(userRepository).save(user);
        assert Boolean.TRUE.equals(user.getIsFraud());
    }

    @Test
    void flagsWhenOnlyLikesExceedThreshold() {
        Users user = new Users();
        user.setId(2);
        user.setIsFraud(false);

        when(likeRepository.countLikesByUserInWindow(2, 10)).thenReturn(200);
        when(visitorRepository.countVisitsByUserInWindow(2, 10)).thenReturn(5);
        when(userRepository.findById(2)).thenReturn(user);

        fraudService.checkAndMarkFraud(2);

        verify(userRepository).save(user);
        assert Boolean.TRUE.equals(user.getIsFraud());
    }

    @Test
    void doesNotFlagWhenNeitherExceedsThreshold() {
        when(likeRepository.countLikesByUserInWindow(4, 10)).thenReturn(50);
        when(visitorRepository.countVisitsByUserInWindow(4, 10)).thenReturn(50);

        fraudService.checkAndMarkFraud(4);

        verify(userRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void skipsAlreadyFlaggedUser() {
        Users user = new Users();
        user.setId(3);
        user.setIsFraud(true);

        when(likeRepository.countLikesByUserInWindow(3, 10)).thenReturn(200);
        when(visitorRepository.countVisitsByUserInWindow(3, 10)).thenReturn(200);
        when(userRepository.findById(3)).thenReturn(user);

        fraudService.checkAndMarkFraud(3);

        verify(userRepository, never()).save(any());
    }
}
