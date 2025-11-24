package kr.rsss.parking.iam.domain.authentication.repository;

import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;
import kr.rsss.parking.iam.domain.global.domain.utils.Password;

public interface UserCredentialsRepository {
    UserCredentials findUserCredentialsByUserId(Integer userId);

    void changePassword(String username, Password password, UserCredentials credentials);

    void patchCredentials(UserCredentials credentials);

    UserCredentials findUserCredentialsByUsername(String username);
}
