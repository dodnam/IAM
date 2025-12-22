package kr.rsss.parking.iam.domain.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import kr.rsss.parking.iam.domain.user.demand.UserCreateDemand;
import kr.rsss.parking.iam.domain.user.demand.UserPatchDemand;
import kr.rsss.parking.iam.domain.user.enums.UserRole;
import kr.rsss.parking.iam.global.domain.security.PasswordMismatchingCountable;
import kr.rsss.parking.iam.global.domain.utils.Password;
import kr.rsss.parking.iam.global.domain.utils.TokenGenerator;
import kr.rsss.parking.iam.global.utils.ChangeAwareEntity;
import kr.rsss.parking.iam.domain.user.enums.UserStatus;
import kr.rsss.parking.iam.global.utils.PatchUtils;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter(AccessLevel.PRIVATE)
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity extends ChangeAwareEntity implements PasswordMismatchingCountable {

    public static final String UID_PREFIX = "usr";

    @Schema(description = "식별자")
    private String id;

    @Schema(description = "식별자")
    private Integer userId;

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

    @Schema(description = "권한")
    private UserRole role;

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

    public UserEntity(UserCreateDemand demand, Password password) {
        LocalDateTime now = LocalDateTime.now();
        this.id = TokenGenerator.uid(UID_PREFIX, now);
        this.username = demand.getUsername();
        this.password = password.getEncrypted();
        this.salt = password.getSalt();
        this.name = demand.getName();
        this.status = UserStatus.ACTIVE;
        this.created = now;
        this.modified = now;
    }

    public void update(UserPatchDemand demand) {
        LocalDateTime now = LocalDateTime.now();
        PatchUtils.updateIfValidAndDifferent(() -> this.status, v -> this.status = v, demand.getStatus());
        PatchUtils.updateIfValidAndDifferent(() -> this.role, v -> this.role = v, demand.getRole());
        PatchUtils.updateIfValidAndDifferent(() -> this.name, v -> this.name = v, demand.getName());
        this.modified = now;
    }

    public void delete() {
        this.removed = true;
        this.modified = LocalDateTime.now();
    }
}
