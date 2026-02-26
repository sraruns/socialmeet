package com.social.meet.repository;

import com.social.meet.models.Users;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

@Repository

public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String SELECT_COLUMNS = "id, username, name, age, gender, social_status, is_fraud, created_at";
    private static final String SELECT_ALL = "SELECT " + SELECT_COLUMNS + " FROM users";
    private static final String SELECT_ALL_PAGED = SELECT_ALL + " LIMIT ? OFFSET ?";
    private static final String COUNT_ALL = "SELECT COUNT(*) FROM users";
    private static final String SELECT_BY_ID = SELECT_ALL + " WHERE id = ?";
    private static final String INSERT_USER = "INSERT INTO users (username, name, age, gender, social_status, is_fraud) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_USER = "UPDATE users SET username=?, name=?, age=?, gender=?, social_status=?, is_fraud=? WHERE id=?";

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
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

    public Users findById(Integer usersId) {
        try {
            return jdbcTemplate.queryForObject(SELECT_BY_ID, new UserRowMapper(), usersId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Users> findAllUsers(int page, int size) {
        return jdbcTemplate.query(SELECT_ALL_PAGED, new UserRowMapper(), size, (long) page * size);
    }

    public int countAllUsers() {
        Integer count = jdbcTemplate.queryForObject(COUNT_ALL, Integer.class);
        return count != null ? count : 0;
    }

    public void save(Users user) {
        if (user.getId() == null) {
            jdbcTemplate.update(INSERT_USER,
                user.getUsername(),
                user.getName(),
                user.getAge(),
                user.getGender(),
                user.getSocialStatus(),
                user.getIsFraud() != null ? user.getIsFraud() : false);
        } else {
            jdbcTemplate.update(UPDATE_USER,
                user.getUsername(),
                user.getName(),
                user.getAge(),
                user.getGender(),
                user.getSocialStatus(),
                user.getIsFraud() != null ? user.getIsFraud() : false,
                user.getId());
        }
    }

    public void batchInsertUsers(List<Users> users) {
        jdbcTemplate.batchUpdate(INSERT_USER, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                Users user = users.get(i);
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getName());
                ps.setInt(3, user.getAge());
                ps.setString(4, user.getGender());
                ps.setString(5, user.getSocialStatus());
                ps.setBoolean(6, user.getIsFraud() != null ? user.getIsFraud() : false);
            }

            @Override
            public int getBatchSize() {
                return users.size();
            }
        });
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }
}
