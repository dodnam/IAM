package kr.rsss.parking.iam.domain.user.repository;

import kr.rsss.parking.iam.domain.user.dto.UserDto;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;

import java.util.Optional;

public interface UserRepository {
    Optional<UserDto> findByUserId(String username);

    Optional<UserDto> findUserByUserId(Integer userId);
}
