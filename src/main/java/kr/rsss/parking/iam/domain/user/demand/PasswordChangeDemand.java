package kr.rsss.parking.iam.domain.user.demand;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "비밀번호 변경 요청")
public class PasswordChangeDemand {

    @NonNull
    private Integer userId;

    @NotBlank
    private String username;

    @NotBlank
    @NonNull
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*()_+])[A-Za-z\\d!@#$%^&*()_+]{8,}$",
            message = "비밀번호는 영문, 숫자, 특수문자를 포함해야 하며 최소 8자 이상이어야 합니다."
    )
    @Schema(description = "새 비밀번호", example = "<NEW PASSWORD>")
    private String passwordNew;

    @NotBlank
    @NonNull
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*()_+])[A-Za-z\\d!@#$%^&*()_+]{8,}$",
            message = "비밀번호는 영문, 숫자, 특수문자를 포함해야 하며 최소 8자 이상이어야 합니다."
    )
    @Schema(description = "새 비밀번호 확인", example = "<NEW PASSWORD>")
    private String passwordNewConfirm;

    @Schema(description = "현 비밀번호(자신의 비밀번호를 변경할 때는 필수)", example = "<CURRENT PASSWORD>")
    private String passwordNow;
}
