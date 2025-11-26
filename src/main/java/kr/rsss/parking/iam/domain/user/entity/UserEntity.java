package kr.rsss.parking.iam.domain.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import kr.rsss.parking.iam.domain.global.domain.security.PasswordMismatchingCountable;
import kr.rsss.parking.iam.domain.global.utils.ChangeAwareEntity;
import kr.rsss.parking.iam.domain.user.enums.UserStatus;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.time.LocalDateTime;

@Builder(toBuilder = true)
@EqualsAndHashCode(callSuper = false)
@Getter
@Schema(description = "사용자")
public class UserEntity extends ChangeAwareEntity implements PasswordMismatchingCountable {

    @NonNull
    @Schema(description = "식별자")
    private String id;

    @Schema(description = "사용자 아이디")
    private String username;

    @Schema(description = "비밀번호")
    private String password;

    @Schema(description = "비밀번호 암호화")
    private String salt;

    @Schema(description = "이름")
    private String name;

    @Schema(description = "상태")
    private UserStatus status;

    @Schema(description = "비밀번호 변경일시")
    private LocalDateTime passwordChangedAt;

    @Schema(description = "비밀번호 오류 횟수")
    private int passwordFailedAttempts;

    @Schema(description = "비밀번호 잠금일시")
    private LocalDateTime lock;

    @Schema(description = "생성일시")
    private LocalDateTime created;

    @Schema(description = "변경일시")
    private LocalDateTime modified;

    @Schema(description = "삭제여부")
    @JsonIgnore
    private boolean removed;

}
