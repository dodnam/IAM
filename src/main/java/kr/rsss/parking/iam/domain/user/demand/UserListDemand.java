package kr.rsss.parking.iam.domain.user.demand;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import kr.rsss.parking.iam.domain.user.enums.UserStatus;
import kr.rsss.parking.iam.global.commons.page.PageDemand;
import kr.rsss.parking.iam.global.validation.patch.NotBlankIfInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "사용자 목록 조회 요청")
public class UserListDemand extends PageDemand {

    @NotBlankIfInclude(min = 2, message = "조회하실 경우 2글자 이상 입력해주세요.")
    @Schema(description = "이름", example = "홍길동")
    private String name;

    @NotBlankIfInclude(min = 2, message = "조회하실 경우 2글자 이상 입력해주세요.")
    @Schema(description = "사용자 아이디", example = "john")
    private String username;

    @Schema(description = "상태 (예: ACTIVE, INACTIVE)", example = "ACTIVE")
    private UserStatus status;

}
