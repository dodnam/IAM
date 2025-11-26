package kr.rsss.parking.iam.domain.authentication.demand;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {
    private Integer userId;
    private String username;
    private String accessToken;   // JWT Access Token
}
