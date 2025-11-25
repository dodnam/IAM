package kr.rsss.parking.iam.domain.authentication.repository;


import kr.rsss.parking.iam.domain.authentication.model.UserAccessEntity;
import kr.rsss.parking.iam.jooq.generated.iam.tables.UserAccess;

public interface UserAccessRepository {
    void saveUserAccess(UserAccessEntity userAccess);

    void logout(String token);
}
