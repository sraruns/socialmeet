package com.social.meet.service;

import com.social.meet.models.Users;
import com.social.meet.repository.LikeRepository;
import com.social.meet.repository.UserRepository;
import com.social.meet.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class FraudService {

    @Value("${fraud.threshold:100}")
    private int fraudThreshold;

    @Value("${fraud.time-window-minutes:10}")
    private int timeWindowMinutes;

    private final LikeRepository likeRepository;
    private final VisitorRepository visitorRepository;
    private final UserRepository userRepository;

    public void checkAndMarkFraud(Integer userId) {
        int likeCount = likeRepository.countLikesByUserInWindow(userId, timeWindowMinutes);
        int visitCount = visitorRepository.countVisitsByUserInWindow(userId, timeWindowMinutes);

        if (likeCount >= fraudThreshold && visitCount >= fraudThreshold) {
            Users user = userRepository.findById(userId);
            if (user != null && !Boolean.TRUE.equals(user.getIsFraud())) {
                user.setIsFraud(true);
                userRepository.save(user);
                log.warn("User {} flagged as fraud (likes={}, visits={} in {}min)",
                    userId, likeCount, visitCount, timeWindowMinutes);
            }
        }
    }
}
