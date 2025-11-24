package kr.rsss.parking.iam.domain.authentication.repository;

import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;
import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.domain.utils.Password;
import kr.rsss.parking.iam.domain.global.repository.utils.ColumnCrypto;
import kr.rsss.parking.iam.domain.global.repository.utils.DataUpdater;
import kr.rsss.parking.iam.domain.global.utils.tag.ActionTag;
import kr.rsss.parking.iam.jooq.generated.iam.tables.User;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.jooq.Record;

import java.time.LocalDateTime;

@Repository
@RequiredArgsConstructor
public class UserCredentialsRepositoryImpl implements UserCredentialsRepository {

    private static final User u = User.USER;
    private final DSLContext dsl;
    private final ColumnCrypto cc;

    @Override
    public UserCredentials findUserCredentialsByUserId(Integer userId) {
        return dsl.select()
                .from(u)
                .where((u.USER_ID.eq(userId))
                                .and(u.REMOVED.ne(U.TRUE)))
                .fetchOptional()
                .map(this::toUserCredentials)
                .orElse(null);
    }

    @Override
    public UserCredentials findUserCredentialsByUsername(String username) {
        return dsl.select()
                .from(u)
                .where((u.USERNAME.eq(username))
                        .and(u.REMOVED.ne(U.TRUE)))
                .fetchOptional()
                .map(this::toUserCredentials)
                .orElse(null);
    }


    @Override
    public void changePassword(String username, Password password, UserCredentials credentials) {
        LocalDateTime now = LocalDateTime.now();

        dsl.update(u)
                .set(u.PASSWORD, password.getEncrypted())
                .set(u.SALT, password.getSalt())
                .set(u.PASSWORD_FAILED_ATTEMPTS, password.getMismatchingCount())
                .set(u.PASSWORD_CHANGED_AT, password.getLastChanged())
                .set(u.MODIFIED, now)
                .where(u.USERNAME.eq(username))
                .execute();
    }

    @Override
    public void patchCredentials(UserCredentials credentials) {
        if (credentials.isUnchanged()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        ActionTag modification = ActionTag.builder()
                .id(credentials.getId())
                .userId(credentials.getUserId())
                .acted(now)
                .build();

        DataUpdater.of(credentials, dsl, u)
                .set("mismatchingCount", sql -> sql.set(
                        u.PASSWORD_FAILED_ATTEMPTS, credentials.getMismatchingCount()))
                .set("lastChange", sql -> sql.set(
                        u.PASSWORD_CHANGED_AT, credentials.getLastChanged()))
                .where(u.USER_ID.eq(credentials.getUserId()))
                .update(modification);
    }

    private UserCredentials toUserCredentials(@NonNull final Record record) {
        return UserCredentials.builder()
                .id(record.get(u.ID))
                .username(record.get(u.USERNAME))
                .password(record.get(u.PASSWORD))
                .salt(record.get(u.SALT))
                .mismatchingCount(record.get(u.PASSWORD_FAILED_ATTEMPTS))
                .lastChanged(record.get(u.PASSWORD_CHANGED_AT))
                .modified(record.get(u.MODIFIED))
                .build();
    }
}
