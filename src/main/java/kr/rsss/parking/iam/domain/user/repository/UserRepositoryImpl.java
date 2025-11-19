package kr.rsss.parking.iam.domain.user.repository;

import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.jooq.generated.iam.tables.User;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private static final User u = User.USER;
    private final DSLContext dsl;

    @Override
    public Optional<UserEntity> findByUsername(String username) {
        Condition condition = u.USERNAME.eq(username);
        return dsl
                .selectFrom(u)
                .where(condition)
                .fetchOptionalInto(UserEntity.class);
    }
}
