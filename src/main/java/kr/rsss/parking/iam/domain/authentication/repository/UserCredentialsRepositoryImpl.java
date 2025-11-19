package kr.rsss.parking.iam.domain.authentication.repository;

import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;
import kr.rsss.parking.iam.jooq.generated.iam.tables.User;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserCredentialsRepositoryImpl implements UserCredentialsRepository {

    private static final User u = User.USER;
    private final DSLContext dsl;


    @Override
    public UserCredentials findUserCredentialsById(String id) {
        return null;
    }
}
