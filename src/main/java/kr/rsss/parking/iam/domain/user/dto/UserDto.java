package kr.rsss.parking.iam.domain.user.dto;

import kr.rsss.parking.iam.domain.user.enums.UserStatus;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class UserDto {
    private String id;
    private String userId;
    private String username;
    private String password;
    private String salt;
    private String name;
    private UserStatus status;
    private LocalDateTime passwordChangedAt;
    private int passwordFailedAttempts;
    private LocalDateTime lock;
    private LocalDateTime created;
    private LocalDateTime modified;
    private boolean removed;
}
