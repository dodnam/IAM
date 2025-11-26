package kr.rsss.parking.iam.domain.authentication.repository;

import kr.rsss.parking.iam.domain.authentication.model.UserAccessEntity;
import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.jooq.generated.iam.tables.UserAccess;
import kr.rsss.parking.iam.jooq.generated.iam.tables.User;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
@RequiredArgsConstructor
public class UserAccessRepositoryImpl implements UserAccessRepository {
    private static final UserAccess ua = UserAccess.USER_ACCESS;
    private static final User u = User.USER;

    private final DSLContext dsl;
    public void saveUserAccess(UserAccessEntity userAccess) {
        LocalDateTime now = LocalDateTime.now();
        dsl.newRecord(ua)
                .setAccessToken(userAccess.getAccessToken())
                .setUserId(userAccess.getUserId())
                .setUsername(userAccess.getUsername())
                .setUserIp(userAccess.getUserIp())
                .setClientId(userAccess.getClientId() == null ? "MMS" : userAccess.getClientId()) // TODO: 고치기
                .setAccessIssuedAt(userAccess.getAccessIssuedAt())
                .setAccessExpiredAt(userAccess.getAccessExpiredAt())
                .setCreated(now)
                .setModified(now)
                .store();
    }

    @Override
    public void logout(String token) {
        dsl.update(ua)
                .set(ua.ACCESS_EXPIRED_AT, LocalDateTime.now())
                .set(ua.REVOKED, U.TRUE)
                .set(ua.MODIFIED, LocalDateTime.now())
                .where(ua.ACCESS_TOKEN.eq(token))
                .execute();
    }

}
