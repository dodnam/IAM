package kr.rsss.parking.iam.domain.global.utils.tag;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.exception.ResultException;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.security.Principal;
import java.time.LocalDateTime;

@Builder
@EqualsAndHashCode
@Getter
@Schema(description = "작업 정보")
public class ActionTag {

    @Schema(description = "작업자 식별자", example = "usr-20250109142918-kwe89w3fawa8f")
    private final String uid;

    @NonNull
    @Schema(description = "식별자", example = "1")
    private final Integer id;

    @Nullable
    @Schema(description = "작업자", example = "홍길동")
    private final String name;

    @NonNull
    @Schema(description = "작업 시각", example = "2025-01-14 11:29:32")
    private final LocalDateTime acted;

    @Override
    public String toString() {
        return U.toFullJson(this);
    }

//    public static ActionTag createActionTag(Principal principal, LocalDateTime now) {
//        if (principal == null) {
//            throw new ResultException(EndResults.UNAUTHENTICATED);
//        }
//
//        return principal.toActionTag(now);
//    }

    public static ActionTag createActionTag(LocalDateTime now) {
        return ActionTag.builder().id(0).acted(now).build();
    }
}

