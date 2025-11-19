package kr.rsss.parking.iam.domain.authentication.repository;

import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;

public interface UserCredentialsRepository {
    UserCredentials findUserCredentialsById(String id);
}
