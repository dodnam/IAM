package kr.rsss.parking.iam.domain.authentication.setting.demand;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.rsss.parking.iam.domain.global.utils.tag.ActionTag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@EqualsAndHashCode(callSuper=false)
@Schema(description = "앱 설정 정보 업데이트 요청")
public class AppSettingUpdateDemand {
    @Schema(description = "값")
    private String value;

    @Schema(description = "변동 정보")
    private ActionTag modification;
}
