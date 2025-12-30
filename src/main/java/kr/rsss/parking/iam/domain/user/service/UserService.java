package kr.rsss.parking.iam.domain.user.service;

import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;
import kr.rsss.parking.iam.domain.authentication.repository.UserCredentialsRepository;
import kr.rsss.parking.iam.domain.user.demand.UserCreateDemand;
import kr.rsss.parking.iam.domain.user.demand.UserListDemand;
import kr.rsss.parking.iam.domain.user.demand.UserPatchDemand;
import kr.rsss.parking.iam.domain.user.dto.CustomUserDetails;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.global.domain.utils.Password;
import kr.rsss.parking.iam.global.repository.utils.ColumnCrypto;
import kr.rsss.parking.iam.global.result.EndResults;
import kr.rsss.parking.iam.global.result.data.PageData;
import kr.rsss.parking.iam.global.result.exception.ResultException;
import kr.rsss.parking.iam.domain.user.demand.PasswordChangeDemand;
import kr.rsss.parking.iam.domain.user.dto.UserDto;
import kr.rsss.parking.iam.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {
    private final ColumnCrypto cc;

    private final UserValidator userValidator;
    private final UserRepository userRepository;
    private final UserCredentialsRepository userCredentialsRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new CustomUserDetails(
                user.getUserId(),
                user.getUsername(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(user.getRole().name()))
        );
    }

    public void changePassword(UserCredentials credentials, PasswordChangeDemand demand) {
        userValidator.validateMyPassword(demand.getUsername(), demand.getPasswordNow(), credentials);

        if (!demand.getPasswordNew().equals(demand.getPasswordNewConfirm())) {
            throw new ResultException(EndResults.PASSWORD_CONFIRM_MISMATCHED);
        }

        changePasswordInternal(demand, credentials);
    }

    private void changePasswordInternal(PasswordChangeDemand demand, UserCredentials credentials) {
        Password password = Password.of(demand.getPasswordNew(), cc.getKey());
        userCredentialsRepository.changePassword(demand.getUsername(), password, credentials);
    }

    public Optional<UserDto> findUserByUserId(Integer userId) {
        return userRepository.findByUserId(userId);
    }

    public PageData<UserEntity> listUsers(UserListDemand demand) {
        return userRepository.listUsers(demand);
    }

    @Transactional
    public UserDto createUser(UserCreateDemand demand) {
        checkDuplicateUsername(demand);
        return userRepository.createUser(demand);
    }

    private void checkDuplicateUsername(UserCreateDemand demand) {
        userValidator.checkDuplicateUsername(demand.getUsername());
    }

    @Transactional
    public Optional<UserEntity> patchUser(UserPatchDemand demand, String id) {
        return userRepository.patchUser(demand, id);
    }

    public Optional<UserEntity> findUserById(String id) {
        return userRepository.findUserById(id);
    }

    @Transactional
    public void deleteUser(String id) {
        userRepository.deleteUserById(id);
    }
}
