package kr.rsss.parking.iam.domain.user.demand;

import kr.rsss.parking.iam.domain.user.enums.UserRole;
import kr.rsss.parking.iam.domain.user.enums.UserStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCreateDemand {
    private String username;
    private String password;
    private String name;
    private UserRole role;

}
