package kr.rsss.parking.iam.domain.global.repository.utils;

import kr.rsss.parking.iam.domain.authentication.setting.model.AppSettingEntity;
import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.exception.ResultException;
import kr.rsss.parking.iam.domain.global.service.utils.SharedCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.InvalidKeyException;
import java.util.Base64;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
@Slf4j
public class ColumnCrypto {

    private final SharedCache sharedCache;

    public String e(String value) {
        String key = getKey();
        if (key == null) {
            return value;
        }
        try {
            return isBase64(value) ? value : U.encryptAria256(value, key);
        } catch (InvalidKeyException e) {
            throw new ResultException(EndResults.ENCRYPT_ERROR, e);
        }
    }

    public String getKey() {
        return sharedCache.loadSetting(AppSettingEntity.Code.ARIA_KEY, null);
    }

    /**
     * Base64 문자열 여부 확인
     * @param str 확인하려는 문자열
     * @return 암호화된 경우 - {@code true}
     * <p>일반 문자열인 경우 - {@code false}</p>
     */
    private static boolean isBase64(String str) {
        if (str == null || str.length() % 4 != 0) {
            return false;
        }

        // Base64 문자 집합 확인 (A-Z, a-z, 0-9, +, /, =)
        if (!Pattern.matches("^[A-Za-z0-9+/=]+$", str)) {
            return false;
        }

        // 3의 배수가 아닌 경우에만 패딩 `=` 문자가 있어야 함
        // 패딩 `=` 문자는 문자열 끝에만 있고, 최대 2개일 수 있음
        if (str.length() % 3 != 0) {
            int paddingCount = 0;
            for (int i = str.length() - 1; i >= 0; i--) {
                if (str.charAt(i) == '=') {
                    paddingCount++;
                } else {
                    break;
                }
            }

            // 패딩이 없으면 false 반환 (길이가 3의 배수가 아니면 패딩 문자가 있어야 함)
            if (paddingCount == 0) {
                return false;
            }

            // 패딩이 1개 또는 2개일 때만 유효
            if (paddingCount > 2) {
                return false;
            }
        }

        try {
            byte[] decoded = Base64.getDecoder().decode(str);
            // 디코딩된 바이트 배열을 Base64로 다시 인코딩하여 원본 문자열과 비교
            String reEncoded = Base64.getEncoder().encodeToString(decoded);
            return reEncoded.equals(str);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
