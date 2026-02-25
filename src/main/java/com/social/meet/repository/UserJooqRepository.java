/*
package com.social.meet.repository;

import com.social.meet.models.Users;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDateTime;

import static com.social.meet.jooq.tables.Users.USERS;
import static com.social.meet.jooq.tables.UserLikes.USER_LIKES;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.field;

@Repository
@RequiredArgsConstructor
public class UserJooqRepository {

    private final DSLContext dsl;

    public Users findById(Integer userId) {
        return dsl.selectFrom(USERS)
                .where(USERS.ID.eq(userId))
                .fetchOneInto(Users.class);
    }

    public void save(Users user) {
        if (user.getId() == null) {
            dsl.insertInto(USERS)
                    .set(USERS.USERNAME, user.getUsername())
                    .set(USERS.NAME, user.getName())
                    .set(USERS.AGE, user.getAge())
                    .set(USERS.GENDER, user.getGender())
                    .set(USERS.SOCIAL_STATUS, user.getSocialStatus())
                    .set(USERS.IS_FRAUD, user.getIsFraud() != null ? user.getIsFraud() : false)
                    .execute();
        } else {
            dsl.update(USERS)
                    .set(USERS.USERNAME, user.getUsername())
                    .set(USERS.NAME, user.getName())
                    .set(USERS.AGE, user.getAge())
                    .set(USERS.GENDER, user.getGender())
                    .set(USERS.SOCIAL_STATUS, user.getSocialStatus())
                    .set(USERS.IS_FRAUD, user.getIsFraud() != null ? user.getIsFraud() : false)
                    .where(USERS.ID.eq(user.getId()))
                    .execute();
        }
    }

    public void batchInsertUsers(List<Users> users) {
        var batch = dsl.batch(
                users.stream()
                        .map(user ->
                            dsl.insertInto(USERS)
                                    .set(USERS.USERNAME, user.getUsername())
                                    .set(USERS.NAME, user.getName())
                                    .set(USERS.AGE, user.getAge())
                                    .set(USERS.GENDER, user.getGender())
                                    .set(USERS.SOCIAL_STATUS, user.getSocialStatus())
                                    .set(USERS.IS_FRAUD, user.getIsFraud() != null ? user.getIsFraud() : false)
                        )
                        .toList()
        );
        batch.execute();
    }

    public List<Users> findUsersActivityInWindow(int likeCount, int minutesWindow) {
        var threshold = field("DATEADD('MINUTE', {0}, CURRENT_TIMESTAMP)", LocalDateTime.class, -Math.abs(minutesWindow));
        return dsl.select(USERS.fields())
                .from(USERS)
                .innerJoin(USER_LIKES).on(USERS.ID.eq(USER_LIKES.USER_ID))
                .where(USER_LIKES.LIKED_AT.ge(threshold))
                .groupBy(USERS.fields())
                .having(count(USER_LIKES.ID).ge(likeCount))
                .fetchInto(Users.class);
    }
}
*/
