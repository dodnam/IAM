package kr.rsss.parking.iam.domain.global.commons.demand;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.rsss.parking.iam.domain.global.commons.U;
import lombok.Getter;
import lombok.Setter;

/**
 * 다양한 요청 데이터를 담기 위한 기본 클래스.
 * <p>
 * 이 클래스는 주로 데이터 요청이나 명령을 표현하기 위한 객체의 부모 클래스로 사용된다.
 * 자식 클래스에서 특정 도메인에 필요한 속성과 제약 조건을 추가로 정의하여 활용된다.
 * <p>
 * 기본적으로 JSON 직렬화를 위해 `toString` 메서드가 오버라이드되어 있다.
 */
@Getter
@Setter
@Schema(description = "요청")
public class Demand {

    @Override
    public String toString() {
        return U.toFullJson(this);
    }
}
