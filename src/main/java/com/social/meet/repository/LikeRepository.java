package com.social.meet.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;


@Repository
@RequiredArgsConstructor
public class LikeRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String INSERT_LIKE =
        "MERGE INTO user_likes (user_id, liked_user_id) KEY (user_id, liked_user_id) VALUES (?, ?)";

    private static final String COUNT_LIKES_IN_WINDOW =
        "SELECT COUNT(*) FROM user_likes " +
        "WHERE user_id = ? AND liked_at >= DATEADD('MINUTE', ?, CURRENT_TIMESTAMP)";

    public void recordLikes(Integer userId, Integer likedUserId) {
        jdbcTemplate.update(INSERT_LIKE, userId, likedUserId);
    }

    public int countLikesByUserInWindow(Integer userId, int minutes) {
        Integer count = jdbcTemplate.queryForObject(
            COUNT_LIKES_IN_WINDOW,
            Integer.class,
            userId,
            -Math.abs(minutes)
        );
        return count != null ? count : 0;
    }
}
