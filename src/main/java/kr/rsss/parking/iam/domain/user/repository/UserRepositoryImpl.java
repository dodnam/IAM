package kr.rsss.parking.iam.domain.user.repository;

import kr.rsss.parking.iam.domain.user.dto.UserDto;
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
    public Optional<UserDto> findByUserId(String username) {
        Condition condition = u.USERNAME.eq(username);
        return dsl
                .selectFrom(u)
                .where(condition)
                .fetchOptionalInto(UserDto.class);
    }

    @Override
    public Optional<UserDto> findUserByUserId(Integer userId) {
        Condition condition = u.USER_ID.eq(userId);
        return dsl
                .selectFrom(u)
                .where(condition)
                .fetchOptionalInto(UserDto.class);
    }
}
