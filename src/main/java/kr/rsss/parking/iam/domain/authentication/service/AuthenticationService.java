package kr.rsss.parking.iam.domain.authentication.service;

import jakarta.validation.constraints.NotNull;
import kr.rsss.parking.iam.domain.authentication.model.UserAccessEntity;
import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;
import kr.rsss.parking.iam.domain.authentication.repository.UserAccessRepository;
import kr.rsss.parking.iam.domain.authentication.repository.UserCredentialsRepository;
import kr.rsss.parking.iam.domain.authentication.setting.model.AppSettingEntity;
import kr.rsss.parking.iam.domain.global.domain.utils.TokenGenerator;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.exception.ResultException;
import kr.rsss.parking.iam.domain.global.service.utils.SharedCache;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final SharedCache sharedCache;

    private final UserCredentialsRepository userCredentialsRepository;
    private final UserAccessRepository userAccessRepository;

    public UserCredentials findUserCredentialsByUserId(Integer id) {
        UserCredentials credentials = userCredentialsRepository.findUserCredentialsByUserId(id);
        if (credentials == null) {
            throw new ResultException(EndResults.ID_NOT_EXISTED);
        }

        return credentials;
    }

    @NotNull
    public UserCredentials findUserCredentialsByUsername(String username) {
        UserCredentials credentials = userCredentialsRepository.findUserCredentialsByUsername(username);
        if (credentials == null) {
            throw new ResultException(EndResults.ID_NOT_EXISTED);
        }

        return credentials;
    }

    public boolean isMismatchingCountExceeded(UserCredentials credentials) {
        int maxPasswordMatchingTryCount = sharedCache.loadSettingInt(
                AppSettingEntity.Code.MAX_PASSWORD_MATCHING_TRY_COUNT, Integer.MAX_VALUE);

        if (credentials.isMismatchingCountExceeded(maxPasswordMatchingTryCount)) {
            if (isThirtyMinutesPassed(credentials.getModified())) {
                resetMismatchingCount(credentials);

                return false;
            }

            throw new ResultException(EndResults.PASSWORD_MISMATCHING_COUNT_EXCEEDED);
        }

        return false;
    }

    private void resetMismatchingCount(UserCredentials credentials) {
        credentials.resetMismatchingCount();
        userCredentialsRepository.patchCredentials(credentials);
    }

    private boolean isThirtyMinutesPassed(LocalDateTime modified) {
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(modified, now);
        int lastLoginTryCount = sharedCache.loadSettingInt(AppSettingEntity.Code.LAST_LOGIN_TRY_MINUTES, Integer.MAX_VALUE);

        return duration.toMinutes() >= lastLoginTryCount;
    }

    public UserAccessEntity buildAndSaveAuthorization(UserCredentials credentials, String token, String userIp) {
        String accessToken = Optional.ofNullable(token).orElse(TokenGenerator.accessToken());
        LocalDateTime now = LocalDateTime.now();

        UserAccessEntity authorization = UserAccessEntity.builder()
                .accessToken(accessToken)
                .userId(credentials.getUserId())
                .username(credentials.getUsername())
                .userIp(userIp)
                .accessIssuedAt(now)
                .accessExpiredAt(now.plusDays(1)) // TODO : 만료시간 설정?
                .build();
        resetMismatchingCount(credentials);
        userAccessRepository.saveUserAccess(authorization);

        return authorization;
    }

    public void logout(@NonNull String token) {
        userAccessRepository.logout(token);
    }
}
