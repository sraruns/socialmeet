package com.social.meet.repository;

import com.social.meet.models.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class VisitorRepository {

  private final JdbcTemplate jdbcTemplate;

  private static final String UPSERT_VISIT =
      "MERGE INTO profile_visits (user_id, visitor_user_id, visited_at) " +
      "KEY (user_id, visitor_user_id) VALUES (?, ?, CURRENT_TIMESTAMP)";

  private static final String COUNT_VISITS_IN_WINDOW =
      "SELECT COUNT(*) FROM profile_visits " +
      "WHERE user_id = ? AND visited_at >= DATEADD('MINUTE', ?, CURRENT_TIMESTAMP)";

  private static final String FIND_VISITORS_IN_WINDOW =
      "SELECT u.id, u.username, u.name, u.age, u.gender, u.social_status, u.is_fraud, u.created_at " +
      "FROM profile_visits pv " +
      "INNER JOIN users u ON pv.visitor_user_id = u.id " +
      "WHERE pv.user_id = ? AND pv.visited_at >= DATEADD('MINUTE', ?, CURRENT_TIMESTAMP)";

  private static final String FIND_ALL_VISITORS =
      "SELECT u.id, u.username, u.name, u.age, u.gender, u.social_status, u.is_fraud, u.created_at " +
      "FROM profile_visits pv " +
      "INNER JOIN users u ON pv.visitor_user_id = u.id " +
      "WHERE pv.user_id = ? ORDER BY pv.visited_at DESC LIMIT ? OFFSET ?";

  private static final String COUNT_ALL_VISITORS =
      "SELECT COUNT(*) FROM profile_visits WHERE user_id = ?";

  public void recordVisit(Integer userId, Integer visitorUserId) {
    jdbcTemplate.update(UPSERT_VISIT, userId, visitorUserId);
  }

  public int countVisitsByUserInWindow(Integer userId, int minutes) {
    Integer count = jdbcTemplate.queryForObject(
        COUNT_VISITS_IN_WINDOW,
        Integer.class,
        userId,
        -Math.abs(minutes)
    );
    return count != null ? count : 0;
  }

  public List<Users> findAllVisitors(Integer userId, int page, int size) {
    return jdbcTemplate.query(FIND_ALL_VISITORS, new UserRowMapper(), userId, size, (long) page * size);
  }

  public int countAllVisitors(Integer userId) {
    Integer count = jdbcTemplate.queryForObject(COUNT_ALL_VISITORS, Integer.class, userId);
    return count != null ? count : 0;
  }

  private static class UserRowMapper implements RowMapper<Users> {
    @Override
    public Users mapRow(ResultSet rs, int rowNum) throws SQLException {
      Users user = new Users();
      user.setId(rs.getInt("id"));
      user.setUsername(rs.getString("username"));
      user.setName(rs.getString("name"));
      user.setAge(rs.getInt("age"));
      user.setGender(rs.getString("gender"));
      user.setSocialStatus(rs.getString("social_status"));
      user.setIsFraud(rs.getBoolean("is_fraud"));

      Timestamp ts = rs.getTimestamp("created_at");
      if (ts != null) {
        user.setCreatedAt(ts.toLocalDateTime());
      }
      return user;
    }
  }
}
