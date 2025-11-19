package kr.rsss.parking.iam.domain.global.result.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.commons.lang.map.DataMap;
import kr.rsss.parking.iam.domain.global.commons.logging.ErrorLogger;
import kr.rsss.parking.iam.domain.global.result.EndResult;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.ResultPayload;
import kr.rsss.parking.iam.domain.global.validation.FieldBindingException;
import kr.rsss.parking.iam.domain.global.validation.FieldBindingFailure;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@code ExceptionHandlingControllerAdvise}는 애플리케이션에서 발생하는 다양한 예외를 처리하기 위한 글로벌 예외 처리 클래스이다.
 * <p>
 * 이 클래스는 스프링의 {@link RestControllerAdvice}를 확장해 구현되었으며, HTTP 요청 처리 중 발생할 수 있는 예외들을 처리하고, 표준화된 오류
 * 응답을 생성하여 클라이언트로 반환한다.
 * <p>
 * 주요 기능:
 * <ul>
 * <li>스프링 프레임워크에서 발생하는 Validation 관련 400 오류 처리</li>
 * <li>404, 405, 415와 같은 HTTP 오류 처리</li>
 * <li>커스텀 비즈니스 로직에서 발생하는 예외 처리</li>
 * <li>모든 기타 예외를 500 내부 서버 오류로 처리</li>
 * </ul>
 * <p>
 * 이 클래스는 로그를 통해 예외를 기록하며, 표준 형식의 오류 데이터를 클라이언트에 제공한다.
 * 클라이언트가 전달받은 오류 데이터를 통해 문제를 파악하고 해결할 수 있도록 돕는다.
 */
@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class ExceptionHandlingControllerAdvise {

    // 스프링 400 오류
    @ExceptionHandler({HttpMessageNotReadableException.class})
    public ResultPayload<DataMap> handle(
            @NonNull final HttpMessageNotReadableException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        Throwable cause = e.getCause();
        if (cause instanceof InvalidFormatException ie) {
            String name = extract(ie.getPathReference(), Pattern.compile("\\[\"(.*?)\"]"));
            String enums = extract(ie.getOriginalMessage(), Pattern.compile("\\[([^]]+)]"));

            if (U.isNotBlank(name) && U.isNotBlank(enums)) {
                FieldBindingFailure failure = new FieldBindingFailure(
                        name, ie.getValue(), enums + " 중 하나여야 합니다.");
                List<FieldBindingFailure> failures = List.of(failure);
                return handleBindingException(e, failures, request, response);
            }
        }
        return handleNotResultInternal(e, EndResults.BAD_REQUEST, request, response);
    }

    private String extract(@NonNull final String txt, @NonNull final Pattern pattern) {
        Matcher matcher = pattern.matcher(txt);
        return matcher.find() ? matcher.group(1) : null;
    }

    // 커스텀 400 Validation 오류
    @ExceptionHandler(FieldBindingException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final FieldBindingException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        ResultException result = new ResultException(EndResults.FIELD_BINDING_FAILED, e);
        result.addData("failures", e.getFailures());
        ErrorLogger.of(e).warn(log);
        return handleInternal(result, request, response);
    }

    // 스프링 400 Validation 오류
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final MissingServletRequestParameterException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        FieldBindingFailure failure = new FieldBindingFailure(
                e.getParameterName(), null, e.getMessage());
        List<FieldBindingFailure> failures = List.of(failure);
        return handleBindingException(e, failures, request, response);
    }

    // 스프링 400 Validation 오류
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final MethodArgumentTypeMismatchException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        FieldBindingFailure failure = new FieldBindingFailure(
                e.getName(), e.getValue(), e.getMostSpecificCause().getMessage());
        List<FieldBindingFailure> failures = List.of(failure);
        return handleBindingException(e, failures, request, response);
    }

    // 스프링 400 Validation 오류
    @ExceptionHandler(BindException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final BindException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        List<FieldBindingFailure> failures = buildFieldBindingFailures(e.getFieldErrors());
        return handleBindingException(e, failures, request, response);
    }

    // 스프링 400 Validation 오류
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final MethodArgumentNotValidException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        List<FieldBindingFailure> failures = buildFieldBindingFailures(e.getFieldErrors());
        return handleBindingException(e, failures, request, response);
    }

    private List<FieldBindingFailure> buildFieldBindingFailures(
            @NonNull final List<FieldError> errors) {
        List<FieldBindingFailure> failures = new ArrayList<>();
        for (FieldError error : errors) {
            failures.add(new FieldBindingFailure(error));
        }
        return failures;
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResultPayload<DataMap> handleHandlerMethodValidationException(
            @NonNull final HandlerMethodValidationException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        List<ParameterValidationResult> errors = e.getAllValidationResults();
        List<FieldBindingFailure> failures = buildRequestFieldValidateFailures(errors, request);
        return handleBindingException(e, failures, request, response);
    }

    private List<FieldBindingFailure> buildRequestFieldValidateFailures(
            @NonNull final List<ParameterValidationResult> results,
            @NonNull final HttpServletRequest request) {
        List<FieldBindingFailure> failures = new ArrayList<>();
        for (ParameterValidationResult result : results) {
            List<MessageSourceResolvable> errors = result.getResolvableErrors();
            for (MessageSourceResolvable error : errors) {
                if (error instanceof FieldError err) {
                    failures.add(new FieldBindingFailure(err));
                } else {
                    FieldBindingFailure failure = getFieldBindingFailure(result, error, request);
                    failures.add(failure);
                }
            }
        }
        return failures;
    }

    @NotNull
    private FieldBindingFailure getFieldBindingFailure(ParameterValidationResult result, MessageSourceResolvable error,
                                                       @NonNull final HttpServletRequest request) {
        String parameterName = Optional.ofNullable(result.getMethodParameter().getParameterName()).orElse("");
        Object rejectedValue  = Optional.ofNullable(result.getArgument()).orElse("");
        String defaultMessage = Optional.ofNullable(error.getDefaultMessage()).orElse("");

        if (parameterName.isEmpty()) {
            Map<String, String[]> parameterMap = request.getParameterMap();

            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                String[] values = entry.getValue();
                if (values != null) {
                    for (String value : values) {
                        if (rejectedValue.toString().equals(value)) {
                            parameterName = entry.getKey();
                            break;
                        }
                    }
                }
                if (!parameterName.isEmpty()) {
                    break;
                }
            }
        }

        FieldError fieldError = new FieldError("object Name", parameterName, rejectedValue, true, (String[])null, (Object[])null, defaultMessage);

        return new FieldBindingFailure(fieldError);
    }

    private ResultPayload<DataMap> handleBindingException(
            @NonNull final Exception e,
            @NonNull final List<FieldBindingFailure> failures,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        ResultException result = new ResultException(EndResults.FIELD_BINDING_FAILED, e);
        result.addData("failures", failures);
        ErrorLogger.of(e).debug(log);
        log.debug(failures.toString());
        return handleInternal(result, request, response);
    }

    // 스프링 404 오류
    @ExceptionHandler(NoResourceFoundException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final NoResourceFoundException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        return handleNotResultInternal(e, EndResults.NOT_FOUND, request, response);
    }

    // 스프링 405 오류
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final HttpRequestMethodNotSupportedException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        return handleNotResultInternal(e, EndResults.METHOD_NOT_ALLOWED, request, response);
    }

    // 스프링 415 오류
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final HttpMediaTypeNotSupportedException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        return handleNotResultInternal(e, EndResults.UNSUPPORTED_MEDIA_TYPE, request, response);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final DuplicateKeyException e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        return handleNotResultInternal(e, EndResults.KEY_DUPLICATED, request, response);
    }

    // 비지니스 로직에서 발생한 오류
    @ExceptionHandler(ResultException.class)
    public ResultPayload<DataMap> handle(
            @NonNull final ResultException result,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        ErrorLogger.of(result).log(log, result.getLevel());
        return handleInternal(result, request, response);
    }

    // 기타 모든 종류의 오류를 500으로 처리
    @ExceptionHandler(Exception.class)
    public ResultPayload<DataMap> handle(
            @NonNull final Exception e,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        return handleNotResultInternal(e, EndResults.INTERNAL_SERVER_ERROR, request, response);
    }

    private ResultPayload<DataMap> handleNotResultInternal(
            @NonNull final Exception e,
            @NonNull final EndResult endResult,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        ErrorLogger.of(e).log(log, endResult.getLevel());
        ResultException result = new ResultException(endResult, e);
        return handleInternal(result, request, response);
    }

    protected ResultPayload<DataMap> handleInternal(
            @NonNull final ResultException result,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) {
        response.setStatus(result.getHttpStatus());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        DataMap data = new DataMap();
        data.put("method", request.getMethod());
        data.put("endpoint", U.getRequestUriWithQueryString(request));
        data.put("err", result.getData());
        return new ResultPayload<>(result, data);
    }

    public static String handleCustomResultException(
            @NonNull final ResultException result,
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response) throws JsonProcessingException {

        response.setStatus(result.getHttpStatus());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        DataMap data = new DataMap();
        data.put("method", request.getMethod());
        data.put("endpoint", request.getRequestURI());
        data.put("err", result.getData());

        DataMap body = new DataMap();
        body.put("code", result.getCode());
        body.put("message", result.getMessage());
        body.put("data", data);

        ObjectMapper objectMapper = new ObjectMapper();

        return objectMapper.writeValueAsString(body);
    }
}
