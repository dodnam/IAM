package kr.rsss.parking.iam.domain.user.repository;

import kr.rsss.parking.iam.domain.user.demand.UserCreateDemand;
import kr.rsss.parking.iam.domain.user.demand.UserListDemand;
import kr.rsss.parking.iam.domain.user.demand.UserPatchDemand;
import kr.rsss.parking.iam.domain.user.dto.UserDto;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.global.result.data.PageData;

import java.util.Optional;

public interface UserRepository {
    Optional<UserEntity> findByUsername(String username);

    Optional<UserDto> findByUserId(Integer userId);

    PageData<UserEntity> listUsers(UserListDemand demand);

    UserDto createUser(UserCreateDemand demand);

    Optional<UserEntity> patchUser(UserPatchDemand demand, String id);

    Optional<UserEntity> findUserById(String id);

    void deleteUserById(String id);

    boolean isUsernameDuplicated(String username);
}
