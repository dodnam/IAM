package kr.rsss.parking.iam.domain.global;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.validation.FieldError;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class U {

    /* Object *****************************************************************/

    /**
     * 주어진 값이 null인지 확인하고, null일 경우 대체 값을 반환합니다.
     *
     * @param <T>    반환 값의 유형
     * @param value  검사할 값. null일 경우 {@code ifNull} 값을 반환합니다.
     * @param ifNull {@code value}가 null일 때 반환되는 대체 값입니다.
     * @return {@code value}가 null이 아니면 해당 값을 반환하고, null이면 {@code ifNull} 값을 반환합니다.
     */

    /**
     * 두 객체가 동일한지 비교합니다.
     *
     * @param obj1 비교할 첫 번째 객체입니다.
     * @param obj2 비교할 두 번째 객체입니다.
     * @return 두 객체가 동일하면 {@code true}, 그렇지 않으면 {@code false}를 반환합니다. 둘 중 하나가 null이면 {@code false}를
     * 반환합니다.
     */
    public static boolean eq(final Object obj1, final Object obj2) {
        return obj1 != null && obj1.equals(obj2);
    }

    /**
     * 두 객체가 동일하지 않은지 확인합니다. 비교는 첫 번째 객체가 null인지 여부를 확인하고, 첫 번째 객체가 null이 아니면 equals 메서드를 통해 두 객체가
     * 동일한지 판단합니다.
     *
     * @param obj1 비교할 첫 번째 객체입니다.
     * @param obj2 비교할 두 번째 객체입니다.
     * @return 두 객체가 동일하지 않으면 {@code true}를 반환하고, 동일하면 {@code false}를 반환합니다. 둘 중 하나가 null이면
     * {@code true}를 반환합니다.
     */
    public static boolean ne(final Object obj1, final Object obj2) {
        return obj1 == null || !obj1.equals(obj2);
    }

    /* Byte *******************************************************************/

    /**
     * 참을 나타내는 상수입니다. 이 변수는 {@code byte} 형식으로 정의되며, 값은 1입니다. 주로 논리적 참 여부를 확인하거나 이에 따라 동작을 수행할 때
     * 사용됩니다.
     */
    public static final byte TRUE = 1;

    /**
     * FALSE를 나타내는 상수를 정의합니다. 이 상수는 논리적 의미로 "거짓"을 표현하는 데 사용됩니다.
     *
     * <p>내부적으로는 값이 {@code 0}으로 설정된 {@code byte} 타입으로 정의됩니다.
     * 주로 {@link #isFalse(byte)} 메서드 등과 같은 논리 연산에서 활용됩니다.
     */
    public static final byte FALSE = 0;

    /**
     * 주어진 byte 값이 TRUE 상수와 동일한지 여부를 확인합니다.
     *
     * @param value 검사할 byte 값입니다.
     * @return {@code value}가 TRUE와 같으면 {@code true}, 그렇지 않으면 {@code false}를 반환합니다.
     */
    public static boolean isTrue(final byte value) {
        return value == TRUE;
    }

    /**
     * 주어진 byte 값이 FALSE 상수와 동일한지 여부를 확인합니다.
     *
     * @param value 검사할 byte 값입니다.
     * @return {@code value}가 FALSE와 같으면 {@code true}, 그렇지 않으면 {@code false}를 반환합니다.
     */
    public static boolean isFalse(final byte value) {
        return value == FALSE;
    }

    /**
     * 주어진 boolean 값을 byte 값으로 변환한다.
     *
     * @param value 변환할 boolean 값
     * @return 입력된 boolean 값에 따라 true인 경우 1, false인 경우 0으로 변환된 byte 값
     */
    public static byte toByte(final boolean value) {
        return value ? TRUE : FALSE;
    }

    /* String *****************************************************************/

    public static String removeSpace(String str) {
        return str.replace(" ", "");
    }

    /**
     * 주어진 문자열이 비어 있거나 공백 문자로만 이루어져 있는지 확인합니다.
     *
     * @param txt 검사할 문자열입니다. null 또는 공백 문자로만 이루어진 경우 true를 반환합니다.
     * @return 문자열이 null이거나 공백 문자로만 이루어져 있으면 {@code true}, 그렇지 않으면 {@code false}를 반환합니다.
     */
    public static boolean isBlank(final String txt) {
        return txt == null || txt.trim().isEmpty();
    }

    /**
     * 주어진 문자열이 null이 아니며 공백 문자로만 이루어져 있지 않은지 확인합니다.
     *
     * @param txt 검사할 문자열입니다. null이거나 공백 문자로만 이루어진 경우 {@code false}를 반환합니다.
     * @return 문자열이 null이 아니고 공백 문자로만 이루어져 있지 않으면 {@code true}, 그렇지 않으면 {@code false}를 반환합니다.
     */
    public static boolean isNotBlank(final String txt) {
        return txt != null && !txt.trim().isEmpty();
    }

    /**
     * 주어진 객체들을 문자열로 연결하여 반환합니다. 각 객체는 문자열 표현으로 변환된 후 순서대로 연결되며, 변환된 결과가 null인 경우 빈 문자열을 반환합니다.
     *
     * @param objects 연결할 객체 배열입니다. 객체 배열은 가변 인자로 전달됩니다. 객체 배열이 null이거나 요소가 없는 경우 빈 문자열이 반환됩니다.
     * @return 연결된 문자열입니다. 변환된 결과가 null인 경우 빈 문자열을 반환합니다.
     */
    public static String concat(final Object... objects) {
        String txt = StringUtils.join(objects);
        return txt == null ? "" : txt;
    }

    /**
     * 주어진 구분자와 객체 배열을 사용하여 하나의 문자열로 연결합니다. 객체 배열의 각 요소를 문자열로 변환한 후 지정된 구분자를 사이에 두고 순서대로 이어붙이며, 객체
     * 배열이 비어 있거나 null인 경우 빈 문자열을 반환합니다.
     *
     * @param sep     각 객체 사이에 삽입할 구분자입니다. null일 경우 빈 문자열로 간주됩니다.
     * @param objects 연결할 객체 배열입니다. null이거나 비어 있을 경우 빈 문자열이 반환됩니다.
     * @return 구분자가 삽입된 연결된 문자열입니다. 객체 배열이 null이거나 비어 있을 경우 빈 문자열을 반환합니다.
     */
    public static String join(final String sep, final Object... objects) {
        return StringUtils.joinWith(sep, objects);
    }

    /**
     * 문자열을 특정 구분자로 분할하여 배열로 반환하는 메서드.
     *
     * @param txt 분할할 문자열
     * @param sep 분할에 사용할 구분자
     * @return 분할된 문자열 배열. 입력 문자열이 null이거나 분할 결과가 비어 있는 경우, 빈 배열을 반환
     */
    public static String[] split(final String txt, final String sep) {
        String[] result = StringUtils.split(txt, sep);
        return result == null ? new String[0] : result;
    }

    /**
     * 주어진 텍스트를 UTF-8로 URL 인코딩한 문자열을 반환한다. 공백 문자는 '+' 대신 '%20'로 대체된다.
     *
     * @param txt URL 인코딩할 텍스트. null 값이 전달되면 빈 문자열을 반환한다.
     * @return UTF-8로 인코딩된 텍스트 문자열. 공백 문자는 '%20'로 대체된다.
     */
    public static String encodeUrl(final String txt) {
        if (txt == null) {
            return "";
        }
        return URLEncoder.encode(txt, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
    }

    /**
     * 주어진 문자열을 UTF-8 인코딩 방식으로 디코딩하여 반환한다.
     *
     * @param txt 디코딩할 URL 문자열. null 값이 전달되면 빈 문자열을 반환한다.
     * @return UTF-8 방식으로 디코딩된 문자열. 입력 값이 null인 경우 빈 문자열을 반환한다.
     */
    public static String decodeUrl(final String txt) {
        return txt == null ? "" : URLDecoder.decode(txt, StandardCharsets.UTF_8);
    }

    /**
     * 영문 알파벳 대문자(A부터 Z까지)로 구성된 문자열 상수. 대문자 알파벳이 필요한 문자열 처리나 검증 로직에서 사용된다.
     */
    @SuppressWarnings("SpellCheckingInspection")
    public static final String TOKEN_STRAP_UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * TOKEN_STRAP_LOWER는 영어 소문자 알파벳(a부터 z까지)을 순서대로 나열한 문자열 상수이다. 이 상수는 주로 문자열 처리나 암호화, 토큰 생성 등의
     * 작업에서 소문자 알파벳 집합이 필요할 때 사용된다.
     */
    @SuppressWarnings("SpellCheckingInspection")
    public static final String TOKEN_STRAP_LOWER = "abcdefghijklmnopqrstuvwxyz";

    /**
     * 숫자 열 문자열을 상수로 제공하는 변수. 이 변수는 "0"부터 "9"까지의 모든 숫자를 포함한 문자열로 정의됨. 주로 문자열 처리나 숫자 검증 로직에서 사용될 수
     * 있음.
     */
    public static final String TOKEN_STRAP_NUMERIC = "0123456789";

    /**
     * 대문자 알파벳(A-Z)과 숫자(0-9)로 구성된 문자열 상수. 이 상수는 토큰 생성 혹은 문자열 구성과 같은 곳에서 문자 집합으로 활용될 수 있다.
     */
    @SuppressWarnings("SpellCheckingInspection")
    public static final String TOKEN_STRAP_UPPER_NUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    /**
     * 소문자 알파벳(a-z)과 숫자(0-9)로 구성된 문자열을 나타내는 상수. 이 상수는 특정한 문자열 패턴을 정의하거나, 소문자와 숫자만을 허용하는 작업에 사용할 수
     * 있다.
     */
    @SuppressWarnings("SpellCheckingInspection")
    public static final String TOKEN_STRAP_LOWER_NUMERIC = "abcdefghijklmnopqrstuvwxyz0123456789";

    /**
     * 무작위 문자열 생성을 위한 문자 집합을 나타내는 상수. 대문자 알파벳, 소문자 알파벳, 숫자로 구성된 모든 영숫자 문자를 포함한다. 이 상수는 일반적으로 토큰 생성,
     * 키 생성 등 무작위성이 요구되는 기능에서 사용된다.
     */
    @SuppressWarnings("SpellCheckingInspection")
    public static final String TOKEN_STRAP_FULL = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 주어진 문자열에서 지정된 길이만큼 무작위로 문자를 추출하여 새로운 문자열을 생성한다.
     *
     * @param src    원본 문자열로, 무작위 추출에 사용된다. null일 수 없다.
     * @param length 생성할 문자열의 길이. 양의 정수여야 한다.
     * @return 원본 문자열에서 무작위로 추출된 지정된 길이의 문자열.
     */

    /**
     * 주어진 컬렉션이 null이 아니고 비어 있지 않은지 검사한다.
     *
     * @param collection 검사할 컬렉션
     * @return 컬렉션이 null이 아니고 비어 있지 않으면 true, 그렇지 않으면 false
     */
    public static boolean isNotEmpty(final Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }

    /**
     * 주어진 컬렉션이 특정 객체를 포함하고 있는지 확인한다.
     *
     * @param collection 확인할 대상 컬렉션
     * @param object     컬렉션에 포함되어 있는지 확인할 객체
     * @return 컬렉션이 null이 아니고 주어진 객체를 포함하고 있으면 true, 그렇지 않으면 false
     */
    public static boolean contains(final Collection<?> collection, final Object object) {
        return collection != null && collection.contains(object);
    }

    /* Time *******************************************************************/

    /**
     * 날짜와 시간을 'yyyy-MM-dd HH:mm:ss' 형식으로 포맷팅하거나 파싱하기 위해 사용되는 {@link DateTimeFormatter} 객체.
     * <p>
     * 이 포매터는 정적(final) 필드로 선언되었으며, 일정한 포맷을 유지해야 하는 날짜 및 시간 처리 로직에서 일관되게 활용될 수 있도록 구성됨.
     * <p>
     * 'yyyy'는 4자리 연도로 표시되며, 'MM'은 2자리 월, 'dd'는 2자리 일, 'HH'는 24시간 형식의 시간, 'mm'은 분, 'ss'는 초를 의미.
     * <p>
     * {@link DateTimeFormatter}의 기능을 통해 입력 값의 유효성을 확인하거나, 특정 형식으로 출력할 때 사용 가능.
     */
    public static final DateTimeFormatter DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * "yyyy-MM-dd HH:mm:ss.SSS" 패턴을 사용하는 {@link DateTimeFormatter}. 날짜와 시간을 초 단위 이하로, 밀리초 단위까지 정밀하게
     * 표현하는 포맷터. {@link DateTimeFormatter#ofPattern(String)} 메서드를 사용하여 정의됨.
     */
    public static final DateTimeFormatter PRECISE_DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    /**
     * 날짜를 "yyyy-MM-dd" 형식으로 포맷하기 위한 DateTimeFormatter 상수. LocalDate 또는 LocalDateTime 객체를 지정된 형식의
     * 문자열로 변환하거나, 해당 형식의 문자열을 날짜 객체로 변환할 때 사용된다.
     */
    public static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 시간 형식을 나타내는 DateTimeFormatter 상수. "HH:mm:ss" 패턴을 사용하여 시간을 포맷하거나 파싱할 때 사용.
     */
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");


}
