package kr.rsss.parking.iam.domain.user.repository;

import kr.rsss.parking.iam.domain.user.demand.UserCreateDemand;
import kr.rsss.parking.iam.domain.user.demand.UserListDemand;
import kr.rsss.parking.iam.domain.user.dto.UserDto;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.global.result.data.PageData;

import java.util.Optional;

public interface UserRepository {
    Optional<UserDto> findByUserId(String username);

    Optional<UserDto> findUserByUserId(Integer userId);

    PageData<UserEntity> listUsers(UserListDemand demand);

    UserDto createUser(UserCreateDemand demand);
}
