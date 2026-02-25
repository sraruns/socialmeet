package com.social.meet.service;

import com.social.meet.exception.FraudUserException;
import com.social.meet.models.Users;
import com.social.meet.repository.LikeRepository;
import com.social.meet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final FraudService fraudService;
    private final UserRepository userRepository;

    public void likeUser(Integer userId, Integer likedUserId) {
        if (userId.equals(likedUserId)) return;

        Users user = userRepository.findById(userId);
        if (user != null && Boolean.TRUE.equals(user.getIsFraud())) {
            log.warn("Blocked like from fraud user {}", userId);
            throw new FraudUserException(user.getUsername());
        }
        fraudService.checkAndMarkFraud(userId);
        likeRepository.recordLikes(userId, likedUserId);

    }

    public int getLikesCountInWindow(Integer userId, int minutes) {
        return likeRepository.countLikesByUserInWindow(userId, minutes);
    }
}
