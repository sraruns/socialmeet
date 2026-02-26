package com.social.meet.service;

import com.social.meet.dto.PagedResponse;
import com.social.meet.dto.UserDto;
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
        visitorRepository.recordVisit(userId, visitorUserId);
        fraudService.checkAndMarkFraud(visitorUserId);

    }

    public PagedResponse<UserDto> getAllVisitors(Integer userId, int page, int size) {
        int total = visitorRepository.countAllVisitors(userId);
        List<UserDto> content = visitorRepository.findAllVisitors(userId, page, size).stream()
                .map(UserDto::new)
                .toList();
        int totalPages = size == 0 ? 1 : (int) Math.ceil((double) total / size);
        return new PagedResponse<>(content, page, size, total, totalPages);
    }
}
