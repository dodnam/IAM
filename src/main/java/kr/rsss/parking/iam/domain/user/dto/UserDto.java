package kr.rsss.parking.iam.domain.user.dto;

import kr.rsss.parking.iam.domain.user.enums.UserStatus;

import java.time.LocalDateTime;

public record UserDto(
        String id,
        String userId,
        String username,
        String password,
        String salt,
        String name,
        UserStatus status,
        LocalDateTime passwordChangedAt,
        int passwordFailedAttempts,
        LocalDateTime lock,
        LocalDateTime created,
        LocalDateTime modified,
        boolean removed
) {}
