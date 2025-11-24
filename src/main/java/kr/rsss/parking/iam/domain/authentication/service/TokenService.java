package kr.rsss.parking.iam.domain.authentication.service;

import kr.rsss.parking.iam.domain.authentication.demand.TokenResponse;
import kr.rsss.parking.iam.domain.global.utils.JwtUtils;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    public TokenResponse createToken(String username, String role, String uid) {
        return new TokenResponse(uid,
                username,
                JwtUtils.createAccessToken(username, role));
    }
}
