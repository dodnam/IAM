package kr.rsss.parking.iam.global.commons;

import io.micrometer.common.lang.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;
import kr.rsss.parking.iam.global.commons.encrypt.AnsiX923Padding;
import kr.rsss.parking.iam.global.commons.encrypt.AriaEngine;
import kr.rsss.parking.iam.global.commons.lang.tostring.NoEscapeJsonToStringStyle;
import kr.rsss.parking.iam.global.result.EndResults;
import kr.rsss.parking.iam.global.result.exception.ResultException;
import kr.rsss.parking.iam.global.validation.FieldBindingException;
import kr.rsss.parking.iam.global.validation.FieldBindingFailure;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.validation.FieldError;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.InvalidKeyException;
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

/**
 * 다양한 유틸리티 함수를 제공하는 클래스.
 *
 * <p>이 클래스는 인스턴스화를 방지하도록 설계되었으며, <code>private</code> 기본 생성자를 가지고 있다.
 * 주로 문자열, 배열, 컬렉션, 날짜 및 시간, HTTP 요청, 파일 처리 등의 작업에 필요한 공통적인 유틸리티 메서드를 포함하고 있다. 이러한 메서드는 특정 데이터의 null
 * 검사, 변환, 처리 및 포매팅 등 다양한 작업을 수행할 수 있도록 설계되었다.</p>
 *
 * <p>제공되는 메서드는 정적(static) 메서드로 선언되어 있어 클래스의 인스턴스 생성 없이 사용할 수 있다.</p>
 */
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
    @Nullable
    public static <T> T orElse(final T value, final T ifNull) {
        return value == null ? ifNull : value;
    }

    /**
     * 주어진 객체를 JSON 문자열로 변환합니다. 변환은 객체의 모든 필드 정보를 포함하도록 설정된 `NoEscapeJsonToStringStyle` 스타일을 사용하여
     * 이루어집니다.
     *
     * @param object JSON 문자열로 변환할 객체입니다. 변환 대상이 null일 경우 기본값이나 처리되지 않은 상태로 반환됩니다.
     * @return 변환된 JSON 형식의 문자열입니다.
     */
    public static String toFullJson(final Object object) {
        return ToStringBuilder.reflectionToString(
                object, NoEscapeJsonToStringStyle.NO_ESCAPE_JSON_STYLE);
    }

    /**
     * 주어진 이름과 열거형 클래스를 사용하여 해당 이름에 해당하는 열거형 값을 반환합니다. 이름이 null이거나, 해당 이름에 해당하는 열거형 값이 존재하지 않는 경우
     * null을 반환합니다.
     *
     * @param <T>  열거형 클래스의 유형
     * @param name 찾고자 하는 열거형의 이름. null일 경우 null을 반환합니다.
     * @param type 열거형 클래스의 {@code Class} 객체. null이 될 수 없습니다.
     * @return 주어진 이름에 해당하는 열거형 값. 주어진 이름이나 클래스에 해당하는 값이 없거나 유효하지 않은 경우 null을 반환합니다.
     */
    @Nullable
    public static <T extends Enum<T>> T enumOf(final String name, @NonNull final Class<T> type) {
        if (name == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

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
    public static String token(@NonNull final String src, final int length) {
        final StringBuilder builder = new StringBuilder();
        final int srcLen = src.length();
        for (int i = 0; i < length; i++) {
            builder.append(src.charAt(RANDOM.nextInt(srcLen)));
        }
        return builder.toString();
    }

    /**
     * 주어진 길이의 임의의 문자열 토큰을 생성한다.
     *
     * @param length 생성할 토큰의 길이
     * @return 생성된 임의 문자열 토큰
     */
    public static String token(final int length) {
        return token(TOKEN_STRAP_FULL, length);
    }

    public static String uuid(@Nullable int length) {
        return UUID.randomUUID().toString()
                .replaceAll("-", "")
                .substring(0, length);
    }

    /**
     * 날짜 및 시간을 "yyyyMMddHHmmss" 형식으로 변환하거나 파싱하기 위해 사용되는 불변(Immutable)한 {@link DateTimeFormatter}
     * 상수.
     * <p>
     * 이 포맷터는 4자리 연도, 2자리 월, 2자리 일, 2자리 시간, 2자리 분, 2자리 초로 구성된 시간 문자열을 처리하는 데 사용된다.
     */
    public static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 주어진 {@link LocalDateTime} 값을 타임스탬프 형식의 문자열로 변환한다.
     *
     * @param value 변환할 {@link LocalDateTime} 객체 (널이 아니어야 함)
     * @return 변환된 타임스탬프 형식의 문자열
     */
    public static String timestamp(@NonNull final LocalDateTime value) {
        return TIMESTAMP_FORMATTER.format(value);
    }

    /**
     * 현재 시간의 타임스탬프를 문자열로 반환한다.
     *
     * @return 현재 시간을 기반으로 생성된 타임스탬프 문자열
     */
    public static String timestamp() {
        return timestamp(LocalDateTime.now());
    }

    public static String last4(String txt) {
        if (txt == null) {
            return "";
        } else if (txt.length() <= 4) {
            return txt;
        } else {
            return txt.substring(txt.length() - 4);
        }
    }

    public static String createCheckMessageWithRow(String message, @Nullable Integer rowIndex) {
        return (rowIndex != null)
                ? message.concat(String.format(" %d번째 줄을 확인해주세요.", rowIndex + 1))
                : message;
    }

    /**
     * 주어진 LocalDate를 LocalDateTime으로 변환합니다. 시간은 00:00:00(자정)으로 설정됩니다.
     *
     * @param localDate 변환할 LocalDate. null일 경우 null을 반환합니다.
     * @return LocalDateTime으로 변환된 값. null 입력 시 null 반환.
     */
    @Nullable
    public static LocalDateTime toLocalDateTime(@Nullable final LocalDate localDate) {
        return localDate != null ? localDate.atStartOfDay() : null;
    }

    /**
     * 모든 공백문자를 정확하게 검사 (유니코드 공백문자 포함)
     */
    public static boolean containsWhitespace(String str) {
        if (str == null) return false;
        for (int i = 0; i < str.length(); i++) {
            if (Character.isWhitespace(str.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /* Array ******************************************************************/

    /**
     * 주어진 배열이 비어 있는지 확인한다.
     *
     * @param array 확인할 배열 객체
     * @return 배열이 null이거나 길이가 0인 경우 true를 반환하며, 그렇지 않으면 false를 반환
     */
    public static boolean isEmpty(final Object[] array) {
        return array == null || array.length == 0;
    }

    /**
     * 주어진 배열이 null이 아니고 비어 있지 않은지 확인한다.
     *
     * @param array 검사할 배열
     * @return 배열이 null이 아니고 빈 배열이 아닐 경우 true를 반환, 그렇지 않으면 false를 반환
     */
    public static boolean isNotEmpty(final Object[] array) {
        return array != null && array.length > 0;
    }

    /**
     * 주어진 배열(array)이 특정 객체(object)를 포함하고 있는지 확인한다.
     *
     * @param array  검색 대상이 되는 객체 배열
     * @param object 배열 내에서 검색할 객체
     * @return 배열이 객체를 포함하고 있으면 true, 그렇지 않으면 false
     */
    public static boolean contains(final Object[] array, final Object object) {
        return ArrayUtils.contains(array, object);
    }

    /**
     * 주어진 배열의 첫 번째 요소를 반환한다. 만약 배열이 비어 있으면 null을 반환한다.
     *
     * @param <T> 배열 요소의 타입
     * @param arr 입력 배열
     * @return 배열의 첫 번째 요소, 배열이 비어 있으면 null
     */
    public static <T> T first(final T[] arr) {
        return isNotEmpty(arr) ? arr[0] : null;
    }

    /**
     * 주어진 배열에서 마지막 요소를 반환한다.
     *
     * @param <T> 배열의 요소 타입
     * @param arr 마지막 요소를 찾고자 하는 배열
     * @return 배열의 마지막 요소를 반환하며, 배열이 비어있는 경우 null을 반환
     */
    public static <T> T last(final T[] arr) {
        return isNotEmpty(arr) ? arr[arr.length - 1] : null;
    }

    /* Collection *************************************************************/

    /**
     * 주어진 컬렉션이 비어 있는지 확인한다.
     *
     * @param collection 체크 대상 컬렉션
     * @return 컬렉션이 null이거나 비어 있으면 true를 반환하고, 그렇지 않으면 false를 반환
     */
    public static boolean isEmpty(final Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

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

    /**
     * LocalDateTime 객체를 문자열로 변환한다.
     *
     * @param value 변환할 LocalDateTime 객체. 값이 null이면 빈 문자열을 반환한다.
     * @return 포맷팅된 문자열 또는 값이 null일 경우 빈 문자열.
     */
    public static String toString(final LocalDateTime value) {
        return value == null ? "" : DATETIME_FORMATTER.format(value);
    }

    /**
     * 정확한 형식의 문자열로 LocalDateTime 값을 변환한다.
     *
     * @param value 변환할 LocalDateTime 객체, null일 경우 빈 문자열을 반환
     * @return 변환된 정확한 형식의 문자열, 값이 null이라면 빈 문자열
     */
    public static String toPreciseString(final LocalDateTime value) {
        return value == null ? "" : PRECISE_DATETIME_FORMATTER.format(value);
    }

    /**
     * LocalDate 객체를 문자열로 변환한다.
     *
     * @param value 변환할 LocalDate 객체
     * @return 변환된 문자열. 입력 값이 null인 경우 빈 문자열을 반환.
     */
    public static String toString(final LocalDate value) {
        return value == null ? "" : DATE_FORMATTER.format(value);
    }

    /**
     * LocalTime 객체를 지정된 형식의 문자열로 변환한다.
     *
     * @param value 변환할 LocalTime 객체. null일 경우 빈 문자열("")을 반환한다.
     * @return 변환된 LocalTime 객체의 문자열 표현. value가 null이면 빈 문자열("")을 반환한다.
     */
    public static String toString(final LocalTime value) {
        return value == null ? "" : TIME_FORMATTER.format(value);
    }

    /**
     * 주어진 문자열을 LocalDateTime 객체로 변환한다. 문자열이 null이면 null을 반환한다.
     *
     * @param txt 날짜 및 시간 형식을 가진 문자열. null이 허용된다.
     * @return 변환된 LocalDateTime 객체. 입력이 null이면 null을 반환한다.
     */
    @Nullable
    public static LocalDateTime parseDateTime(final String txt) {
        return txt == null ? null : LocalDateTime.parse(txt, DATETIME_FORMATTER);
    }

    /**
     * 주어진 문자열을 정확한 형식의 날짜 및 시간(LocalDateTime)으로 변환한다.
     *
     * @param txt 변환할 날짜 및 시간 문자열. 입력 값이 null이면 null을 반환한다.
     * @return 변환된 LocalDateTime 객체 또는 입력 값이 null일 경우 null.
     */
    @Nullable
    public static LocalDateTime parsePreciseDateTime(final String txt) {
        return txt == null ? null : LocalDateTime.parse(txt, PRECISE_DATETIME_FORMATTER);
    }

    /**
     * 주어진 문자열을 파싱하여 LocalDate 객체로 변환한다.
     *
     * @param txt 변환할 날짜 문자열. null일 경우 null을 반환한다.
     * @return 파싱된 LocalDate 객체를 반환하거나, 입력이 null일 경우 null을 반환한다.
     */
    @Nullable
    public static LocalDate parseDate(final String txt) {
        return txt == null ? null : LocalDate.parse(txt, DATE_FORMATTER);
    }

    /**
     * 문자열을 파싱하여 LocalTime 객체로 변환한다. 입력된 문자열이 null이면 null을 반환한다.
     *
     * @param txt 파싱할 시간 형식의 문자열. null일 경우 null을 반환한다.
     * @return 파싱된 LocalTime 객체를 반환하거나, 입력이 null일 경우 null을 반환한다.
     */
    @Nullable
    public static LocalTime parseTime(final String txt) {
        return txt == null ? null : LocalTime.parse(txt, TIME_FORMATTER);
    }

    /**
     * 밀리초를 분으로 변환한다.
     *
     * @param milliseconds 변환할 밀리초 값
     * @return 분 단위로 변환된 값
     */
    public static long millisToMinutes(final long milliseconds) {
        return TimeUnit.MILLISECONDS.toMinutes(milliseconds);
    }

    public static boolean bytesToBoolean(Byte b) {
        return b == null ? Boolean.FALSE : b == U.TRUE;
    }

    public static Byte booleanToByte(boolean bool) {
        return bool? U.TRUE : U.FALSE;
    }

    public static <T extends Enum<T>, D extends Enum<D>> D toJooqEnum(Class<D> jooqEnumClass, T type) {
        return Enum.valueOf(jooqEnumClass, type.name());
    }

    public static <T extends Enum<T>, D extends Enum<D>> T toJavaEnum(Class<T> javaEnumClass, D jooqEnum) {
        return Enum.valueOf(javaEnumClass, jooqEnum.name());
    }

    /* HTTP Request ***********************************************************/

    public static final String[] ALLOWED_HTTP_HEADERS = {
            "Authorization",
            "Content-Type",
            "Accept",
            "Origin",
            // for IP Detecting
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA"
    };
    private static final int HTTP_HEADER_IP_DETECT_BEGIN = 4;
    private static final String CLIENT_IP_UNKNOWN = "Unknown";

    /**
     * 클라이언트의 IP 주소를 가져오는 메서드.
     * <p>
     * 요청 헤더를 확인하여 클라이언트의 IP를 추출하며, X-Forwarded-For 헤더를 우선적으로 고려함. 만약 유효하지 않은 IP 또는 헤더에 IP 정보가 없을
     * 경우, 기본적으로 RemoteAddr의 값을 반환.
     *
     * @param request 클라이언트로부터의 HTTP 요청 객체. null일 경우 기본 IP를 반환.
     * @return 클라이언트의 IP 주소를 문자열로 반환. IP를 확인할 수 없는 경우 "UNKNOWN" 문자열 반환.
     */
    public static String getClientIp(final HttpServletRequest request) {
        if (request == null) {
            return CLIENT_IP_UNKNOWN;
        }
        String ip = request.getHeader(ALLOWED_HTTP_HEADERS[HTTP_HEADER_IP_DETECT_BEGIN]);

        if (isValidIp(ip)) {
            return getClientIpOrLocalhost(ip.split(",")[0].trim());
        }
        for (int i = HTTP_HEADER_IP_DETECT_BEGIN + 1; i < ALLOWED_HTTP_HEADERS.length; i++) {
            ip = request.getHeader(ALLOWED_HTTP_HEADERS[i]);

            if (isValidIp(ip)) {
                return getClientIpOrLocalhost(ip);
            }
        }
        return getClientIpOrLocalhost(request.getRemoteAddr());
    }

    private static boolean isValidIp(final String ip) {
        return isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip);
    }

    private static String getClientIpOrLocalhost(final String ip) {
        return "0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : orElse(ip, CLIENT_IP_UNKNOWN);
    }

    /**
     * HttpServletRequest 객체에서 URI와 쿼리 문자열을 결합하여 반환한다.
     *
     * @param request 요청 URI와 쿼리 문자열 정보를 포함하는 {@link HttpServletRequest} 객체
     * @return 요청 URI와 쿼리 문자열이 결합된 문자열
     */
    public static String getRequestUriWithQueryString(@NonNull final HttpServletRequest request) {
        String uri = request.getRequestURI();
        StringBuilder builder = new StringBuilder(uri);

        String queryString = request.getQueryString();
        if (isNotBlank(queryString)) {
            builder.append("?").append(queryString);
        }
        return builder.toString();
    }

    /* File *******************************************************************/

    /**
     * 주어진 경로가 존재하는지 확인한다.
     *
     * @param path    확인할 파일 또는 디렉토리의 경로
     * @param options 파일 존재 여부를 결정할 때 사용할 선택적 옵션
     * @return 경로가 존재하면 true, 그렇지 않으면 false
     */
    public static boolean exists(final Path path, final LinkOption... options) {
        if (path == null) {
            return false;
        }
        return isEmpty(options) ? Files.exists(path) : Files.exists(path, options);
    }

    /**
     * 지정된 경로가 존재하지 않는지 확인하는 메서드.
     *
     * @param path    확인하려는 파일 또는 디렉터리의 경로. null일 경우 true를 반환.
     * @param options 파일 위치 옵션으로, 추가적인 파일 속성 확인 조건을 지정.
     * @return 경로가 존재하지 않으면 true를 반환하고, 경로가 존재하면 false를 반환.
     */
    public static boolean notExists(final Path path, final LinkOption... options) {
        if (path == null) {
            return true;
        }
        return isEmpty(options) ? Files.notExists(path) : Files.notExists(path, options);
    }

    /**
     * 주어진 파일 경로에서 모든 바이트 데이터를 읽어와 바이트 배열로 반환한다.
     *
     * @param path 파일의 경로를 나타내는 {@link Path} 객체. {@code null} 값을 허용하지 않음.
     * @return 파일에서 읽은 바이트 배열.
     * @throws IOException 파일을 읽는 동안 입출력 오류가 발생할 경우 발생.
     */
    public static byte[] readAsBlob(@NonNull final Path path) throws IOException {
        return Files.readAllBytes(path);
    }

    /* Encrypt ****************************************************************/

    /**
     * 입력 문자열을 SHA-256 알고리즘으로 암호화하여 16진수 문자열로 변환하는 메서드.
     *
     * @param plain 암호화할 입력 문자열. null이 아닌 값을 입력해야 함.
     * @return SHA-256 암호화가 적용된 16진수 문자열.
     * @throws NoSuchAlgorithmException SHA-256 알고리즘을 지원하지 않을 경우 발생.
     */
    public static String encryptSha256(@NonNull final String plain)
            throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] encodedHash = digest.digest(plain.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : encodedHash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * SHA-256 알고리즘을 사용하여 입력 문자열과 추가된 솔트를 암호화한 값을 반환합니다.
     *
     * @param plain 암호화할 원본 문자열
     * @param salt  추가로 사용하는 솔트 문자열
     * @return SHA-256 알고리즘을 통해 암호화된 문자열
     * @throws NoSuchAlgorithmException 지원되지 않는 알고리즘을 사용할 경우 발생
     */
    public static String encryptSha256(@NonNull final String plain, @NonNull final String salt)
            throws NoSuchAlgorithmException {
        return encryptSha256(plain + salt);
    }

    /**
     * 주어진 평문 문자열을 ARIA256 알고리즘으로 암호화한 문자열을 반환한다.
     *
     * @param plain 암호화할 평문 문자열 (널이 아니어야 함)
     * @param key   암호화에 사용할 키 문자열 (널이 아니어야 함)
     * @return ARIA256 알고리즘으로 암호화된 문자열 (Base64 인코딩 형식)
     * @throws InvalidKeyException 키가 유효하지 않을 경우 발생
     */
    public static String encryptAria256(@NonNull final String plain, @NonNull final String key)
            throws InvalidKeyException {
        AnsiX923Padding padding = new AnsiX923Padding();
        byte[] masterKey = padding.removePadding(key.getBytes(), 32);
        byte[] valueByte = plain.getBytes(StandardCharsets.UTF_8);

        AriaEngine engine = new AriaEngine(256);
        byte[] encrypted = engine.encrypt(valueByte, masterKey);
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * ARIA-256 알고리즘을 사용하여 암호화된 문자열을 복호화하는 메서드.
     *
     * @param value Base64로 인코딩된 암호화된 문자열
     * @param key   복호화 작업에 사용될 키 문자열
     * @return 복호화된 결과 문자열
     * @throws InvalidKeyException 제공된 키가 알고리즘에 유효하지 않은 경우 발생
     */
    public static String decryptAria256(@NonNull final String value, @NonNull final String key)
            throws InvalidKeyException {
        AnsiX923Padding padding = new AnsiX923Padding();
        byte[] masterKey = padding.addPadding(key.getBytes(), 32);
        byte[] encrypted = Base64.getDecoder().decode(value.getBytes());

        AriaEngine engine = new AriaEngine(256);
        return new String(engine.decrypt(encrypted, masterKey), StandardCharsets.UTF_8);
    }

    /* MISC *******************************************************************/

    public static int parseInt(final String value, final int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /* QUERY *******************************************************************/

    @NotNull
    public static String toLikePattern(String demand) {
        return "%" + demand + "%";
    }

    /**
     * unique한 값(예: PK)으로 하나의 정보를 조회하여 결과를 가져온다
     * @param records 조회 결과
     * @return
     * <p>조회 결과가 없는 경우 {@code null} 반환한다</p>
     * <p>조회 결과가 1개 이상인 경우 예외를 던진다</p>
     * <p>조회 결과가 1개인 경우만 Record를 반환한다</p>
     */
    @Nullable
    public static Record fetchUniqueRecord(List<Record> records) {
        if (records.isEmpty()) {
            return null;
        }

        if (records.size() > 1) {
            throw new ResultException(EndResults.UNPROCESSABLE_ENTITY);
        }

        return records.getFirst();
    }

    /* Exception *******************************************************************/

    @NotNull
    public static FieldBindingException getFieldBindingException(String fieldName, String rejectedValue, String duplicateMessage) {
        FieldBindingException fieldBindingException = new FieldBindingException();
        FieldError error = new FieldError("object Name", fieldName, rejectedValue, false, (String[])null, (Object[])null, duplicateMessage);
        FieldBindingFailure failure = new FieldBindingFailure(error);
        fieldBindingException.addFailure(failure);

        return fieldBindingException;
    }

}
