package kr.rsss.parking.iam.domain.authentication.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.time.LocalDateTime;

@Builder
@EqualsAndHashCode
@Getter
@Schema(description = "발급 토큰 정보")
public class UserAccessEntity {

    @NonNull
    @Schema(description = "사용자 접근 인증 토큰", example = "20250120153801Gwks89fajw0wa9fawj")
    private String accessToken;

    @NonNull
    @Schema(description = "사용자 식별자", example = "usr-20250120153801Gwks89fajw0wa9fawj")
    private Integer userId;

    @NonNull
    @Schema(description = "사용자 아이디", example = "ksks001")
    private String username;

    @NonNull
    @Schema(description = "클라이언트 아이디", example = "MMS")
    private String clientId;

    @NonNull
    @Schema(description = "접속 아이피", example = "127.0.0.1")
    private String userIp;

    @NonNull
    @Schema(description = "토큰 발급 일시", example = "2025-11-24 01:34:00")
    private LocalDateTime accessIssuedAt;

    @NonNull
    @Schema(description = "토큰 만료 일시", example = "2025-11-24 02:34:00")
    private LocalDateTime accessExpiredAt;

    @Schema(description = "무효화 여부(로그아웃)", example = "false")
    private boolean revoked;

}
