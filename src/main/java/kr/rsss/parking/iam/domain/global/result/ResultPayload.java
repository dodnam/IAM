package kr.rsss.parking.iam.domain.global.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
@Schema(description = "응답 객체")
public class ResultPayload<T> {/**
 * API 호출에 대한 결과를 나타내는 코드.
 *
 * <p>서버에서 반환되는 고유한 숫자 코드를 통해 호출의 성공 또는 실패 상태를 나타냄.</p>
 *
 * <ul>
 *   <li>200000: 성공</li>
 *   <li>다른 코드 값은 에러 또는 기타 상태를 나타낼 수 있음</li>
 * </ul>
 */
@JsonProperty(required = true)
@Schema(description = "결과 코드", example = "200000")
private final int code;

    /**
     * API 호출 결과에 대한 메시지를 나타냄.
     *
     * <p>결과 메시지는 호출 성공 또는 실패에 대한 설명을 포함하며,
     * 클라이언트가 서버 응답의 상태를 이해할 수 있도록 도움을 줌.</p>
     *
     * <p>예를 들어, 성공적인 처리 결과에 대해 "성공했습니다."와 같은 메시지가 전달될 수 있음.</p>
     */
    @NonNull
    @Schema(description = "결과 메시지", example = "성공했습니다.")
    private final String message;

    /**
     * API 응답의 결과 데이터를 나타내는 필드.
     *
     * <p>API 호출 성공 시 반환되는 데이터가 이 필드에 저장됨.
     * 데이터가 없는 경우에는 null로 설정될 수 있음.</p>
     *
     * <p>제네릭 타입 <code>T</code>로 정의되며, 다양한 타입의 데이터를 지원할 수 있음.
     * 클라이언트 요청 또는 서버 비즈니스 로직에 따라 동적으로 데이터 타입이 변경될 수 있음.</p>
     *
     * <p>JSON 직렬화 시, 데이터가 null인 경우 해당 필드는 응답에서 제외됨.</p>
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "결과 데이터")
    private final T data;

    /**
     * Result 객체를 기반으로 ResultPayload를 생성하는 생성자.
     *
     * @param result 생성자의 기반이 되는 Result 객체. 이 객체는 결과 코드와 메시지를 제공한다.
     */
    public ResultPayload(@NonNull final Result result) {
        this(result.getCode(), result.getMessage(), null);
    }

    /**
     * Result 객체와 추가 데이터를 기반으로 ResultPayload를 생성하는 생성자.
     *
     * @param result 생성자의 기반이 되는 Result 객체. 이 객체는 결과 코드와 메시지를 제공한다.
     * @param data 추가 데이터를 나타내는 제네릭 타입 객체.
     */
    public ResultPayload(@NonNull final Result result, final T data) {
        this(result.getCode(), result.getMessage(), data);
    }

    /**
     * 요청이 성공적으로 처리되었음을 나타내는 `ResultPayload` 객체를 생성한다.
     *
     * @return 성공 상태를 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> ok() {
        return new ResultPayload<>(EndResults.OK);
    }

    /**
     * 주어진 데이터와 함께 성공 상태를 나타내는 `ResultPayload` 객체를 생성한다.
     *
     * @param <T> 반환 데이터의 타입
     * @param data 요청 처리 결과에 포함될 데이터
     * @return 성공 상태를 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> ok(final T data) {
        return new ResultPayload<>(EndResults.OK, data);
    }

    public static <T> ResultPayload<T> fail(@NonNull final Result result, final T data) {
        return new ResultPayload<>(result, data);
    }

    public static <T> ResultPayload<T> fail(@NonNull final Result result) {
        return new ResultPayload<>(result);
    }

    /**
     * 요청이 성공적으로 수정되었음을 나타내는 `ResultPayload` 객체를 생성한다.
     *
     * @param <T> 반환 데이터의 타입
     * @return 수정 상태를 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> updated() {
        return new ResultPayload<>(EndResults.UPDATED);
    }

    /**
     * 데이터가 포함된 요청이 성공적으로 수정되었음을 나타내는 `ResultPayload` 객체를 생성한다.
     *
     * @param <T> 반환 데이터의 타입
     * @param data 요청 처리 결과에 포함될 데이터
     * @return 수정 상태를 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> updated(T data) {
        return new ResultPayload<>(EndResults.UPDATED, data);
    }

    /**
     * 요청이 성공적으로 삭제되었음을 나타내는 `ResultPayload` 객체를 생성한다.
     *
     * @param <T> 반환 데이터의 타입
     * @return 삭제 상태를 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> deleted() {
        return new ResultPayload<>(EndResults.DELETED);
    }

    /**
     * 요청 데이터가 성공적으로 삭제되었음을 나타내는 `ResultPayload` 객체를 생성한다.
     *
     * @param <T> 반환 데이터의 타입
     * @param data 요청 처리 결과에 포함될 데이터
     * @return 삭제 상태를 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> deleted(T data) {
        return new ResultPayload<>(EndResults.DELETED, data);
    }

    /**
     * 존재하지 않는 리소스를 나타내는 `ResultPayload` 객체를 생성한다.
     *
     * @param <T> 반환 데이터의 타입
     * @return 리소스가 없음을 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> noResource() {
        return new ResultPayload<>(EndResults.NO_RESOURCE);
    }

    /**
     * 주어진 데이터를 포함하며 존재하지 않는 리소스를 나타내는 `ResultPayload` 객체를 생성한다.
     *
     * @param <T> 반환 데이터의 타입
     * @param data 요청 처리 결과에 포함될 데이터
     * @return 리소스가 없음을 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> noResource(final T data) {
        return new ResultPayload<>(EndResults.NO_RESOURCE, data);
    }

    /**
     * 요청이 성공적으로 생성되었음을 나타내는 `ResultPayload` 객체를 생성한다.
     * HTTP 응답 상태 코드를 201(CREATED)로 설정한다.
     *
     * @param <T> 반환 데이터의 타입
     * @param response HTTP 응답 객체, 상태 코드를 설정하는 데 사용된다.
     * @return 생성 상태를 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> created(@NonNull final HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_CREATED);
        return new ResultPayload<>(EndResults.CREATED);
    }

    /**
     * 요청이 성공적으로 생성되었음을 나타내는 `ResultPayload` 객체를 생성한다.
     * HTTP 응답 상태 코드를 201(CREATED)로 설정하고, 응답 헤더에 "Location" 값을 추가로 설정한다.
     *
     * @param <T> 반환 데이터의 타입
     * @param response HTTP 응답 객체, 상태 코드와 헤더를 설정하는 데 사용된다.
     * @param location 생성된 리소스의 위치를 나타내는 URL 또는 경로 문자열
     * @return 생성 상태를 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> created(
            @NonNull final HttpServletResponse response, final String location) {
        response.setStatus(HttpServletResponse.SC_CREATED);
        response.setHeader("Location", location);
        return new ResultPayload<>(EndResults.CREATED);
    }

    /**
     * HTTP 응답 상태를 201(CREATED)로 설정하고, 응답 헤더에 "Location" 값을 추가하며 데이터가 포함된 생성 상태를 나타내는 `ResultPayload` 객체를 생성한다.
     *
     * @param <T> 반환 데이터의 타입
     * @param response HTTP 응답 객체, 상태 코드와 헤더를 설정하는 데 사용된다.
     * @param location 생성된 리소스의 위치를 나타내는 URL 또는 경로 문자열
     * @param data 요청 처리 결과에 포함될 데이터
     * @return 생성 상태를 나타내는 `ResultPayload` 객체
     */
    public static <T> ResultPayload<T> created(
            @NonNull final HttpServletResponse response, final String location, final T data) {
        response.setStatus(HttpServletResponse.SC_CREATED);
        response.setHeader("Location", location);
        return new ResultPayload<>(EndResults.CREATED, data);
    }
}
