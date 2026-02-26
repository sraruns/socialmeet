package com.social.meet.service;

import com.social.meet.exception.FraudUserException;
import com.social.meet.models.Users;
import com.social.meet.repository.UserRepository;
import com.social.meet.repository.VisitorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VisitorServiceTest {

    @Mock VisitorRepository visitorRepository;
    @Mock FraudService fraudService;
    @Mock UserRepository userRepository;

    @InjectMocks VisitorService visitorService;

    @Test
    void skipsSelfVisit() {
        visitorService.visitUser(1, 1);

        verifyNoInteractions(visitorRepository, userRepository, fraudService);
    }

    @Test
    void blocksFraudVisitor() {
        Users fraudUser = new Users();
        fraudUser.setId(2);
        fraudUser.setUsername("bot_visitor");
        fraudUser.setIsFraud(true);

        when(userRepository.findById(2)).thenReturn(Optional.of(fraudUser));

        assertThatThrownBy(() -> visitorService.visitUser(10, 2))
            .isInstanceOf(FraudUserException.class)
            .hasMessageContaining("bot_visitor");

        verify(visitorRepository, never()).recordVisit(any(), any());
    }

    @Test
    void recordsVisitAndChecksFraudForLegitVisitor() {
        Users visitor = new Users();
        visitor.setId(3);
        visitor.setIsFraud(false);

        when(userRepository.findById(3)).thenReturn(Optional.of(visitor));

        visitorService.visitUser(10, 3);

        verify(visitorRepository).recordVisit(10, 3);
        verify(fraudService).checkAndMarkFraud(3);
    }
}
