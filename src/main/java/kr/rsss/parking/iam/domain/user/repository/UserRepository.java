package kr.rsss.parking.iam.domain.user.repository;

import kr.rsss.parking.iam.domain.user.entity.UserEntity;

import java.util.Optional;

public interface UserRepository {
    Optional<UserEntity> findByUserId(String username);

    Optional<UserEntity> findUserByUserId(Integer userId);
}
