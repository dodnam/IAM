package kr.rsss.parking.iam.domain.global.domain.utils;

import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.exception.ResultException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.security.InvalidKeyException;
import java.time.LocalDateTime;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class Password {

    private final String encrypted;
    private final String salt;
    private final int mismatchingCount;
    private final LocalDateTime lastChanged;

    public static Password of(String plain, String key) {
        return of(plain, LocalDateTime.now(), key);
    }

    public static Password of(String plain, LocalDateTime created, String key) {
        String salt = TokenGenerator.salt(); // TODO: 삭제해야함
        String encrypted = encrypt(plain, key);
        return new Password(encrypted, salt, 0, created);
    }

    public static String encrypt(
            @NonNull final String plainPassword, @NonNull final String key)
            throws ResultException {
        try {
            return U.encryptAria256(plainPassword, key);
        } catch (InvalidKeyException e) {
            throw new ResultException(EndResults.ENCRYPT_ERROR, e);
        }
    }

    public static boolean isNotMismatched(
            @NonNull final String plainPassword, @NonNull final String encryptedPassword,
            @NonNull final String salt) {
        try {
            return U.isBlank(plainPassword)
                    || U.ne(encryptedPassword, encrypt(plainPassword, salt));
        } catch (ResultException e) {
            return true;
        }
    }

    public static boolean isMatched(@NonNull final String plainPassword, @NonNull final String encryptedPassword) {
        AriaPasswordEncoder passwordEncoder = new AriaPasswordEncoder();
        return !U.isBlank(plainPassword) && passwordEncoder.matches(plainPassword, encryptedPassword);
    }
}

