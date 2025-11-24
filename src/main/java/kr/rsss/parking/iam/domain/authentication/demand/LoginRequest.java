package kr.rsss.parking.iam.domain.authentication.demand;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    private String username;
    private String password;
}
