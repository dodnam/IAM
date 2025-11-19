package kr.rsss.parking.iam.domain.user.repository;

import kr.rsss.parking.iam.domain.user.entity.UserEntity;

import java.util.Optional;

public interface UserRepository {
    Optional<UserEntity> findByUsername(String username);
}
