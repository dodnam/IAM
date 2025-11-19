package kr.rsss.parking.iam.domain.global.domain.utils;

import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.exception.ResultException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.InvalidKeyException;

public class AriaPasswordEncoder implements PasswordEncoder {

    // FIXME: 삭제해야함
    private static final String ARIA_KEY = "2sMPFQ7hIK34fZoB4vPSHEZqGjDitwuO4Y04gehcUnjnOtQBAuQXMQG2L4yp7oDu";

    @Override
    public String encode(CharSequence rawPassword) {
        try {
            return U.encryptAria256(rawPassword.toString(), ARIA_KEY);
        } catch (InvalidKeyException e) {
            throw new ResultException(EndResults.ENCRYPT_ERROR, e);
        }
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        try {
            return U.decryptAria256(encodedPassword, ARIA_KEY).contentEquals(rawPassword);
        } catch (InvalidKeyException e) {
            throw new RuntimeException(e);
        }
    }
}
