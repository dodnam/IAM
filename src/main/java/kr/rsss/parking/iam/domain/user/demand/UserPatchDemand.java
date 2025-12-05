package kr.rsss.parking.iam.domain.user.demand;

import kr.rsss.parking.iam.domain.user.enums.UserRole;
import kr.rsss.parking.iam.domain.user.enums.UserStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserPatchDemand {
    private String name;
    private UserStatus status;
    private UserRole role;
}
