package kr.rsss.parking.iam.domain.apiAccessLog.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ApiAccessLogEntity {

    @NotNull
    @Schema(description = "식별자")
    private String id;

    @NotNull
    @Schema(description = "유저 식별자")
    private Integer userId;

    @NotNull
    @Schema(description = "메소드")
    private String method;

    @NotNull
    @Schema(description = "uri")
    private String uri;

    @NotNull
    @Schema(description = "상태")
    private Integer status;

    @Schema(description = "ip")
    private String ip;

    @Schema(description = "응답시간")
    private Long elapsedMs;

    @NotNull
    @Schema(description = "생성일시")
    private LocalDateTime created;


}
