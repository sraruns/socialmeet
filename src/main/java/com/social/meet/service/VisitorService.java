package com.social.meet.service;

import com.social.meet.exception.FraudUserException;
import com.social.meet.models.Users;
import com.social.meet.repository.UserRepository;
import com.social.meet.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitorService {

    private final VisitorRepository visitorRepository;
    private final FraudService fraudService;
    private final UserRepository userRepository;

    public void visitUser(Integer userId, Integer visitorUserId) {
        if (userId.equals(visitorUserId)) return;

        Users visitor = userRepository.findById(visitorUserId);
        if (visitor != null && Boolean.TRUE.equals(visitor.getIsFraud())) {
            log.warn("Blocked visit from fraud user {}", visitorUserId);
            throw new FraudUserException(visitor.getUsername());
        }
        fraudService.checkAndMarkFraud(visitorUserId);
        visitorRepository.recordVisit(userId, visitorUserId);

    }

    public List<Users> getVisitorsInWindow(Integer userId, int minutes) {
        return visitorRepository.finaAllVisitsByUserInWindow(userId, minutes);
    }
}
