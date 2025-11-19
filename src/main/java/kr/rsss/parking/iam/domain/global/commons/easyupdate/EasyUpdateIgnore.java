package kr.rsss.parking.iam.domain.global.commons.easyupdate;

import kr.rsss.parking.iam.domain.global.commons.demand.Demand;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Reflection을 이용한 일괄 수정(Easy Update)를 하지 않도록 하는 어노테이션
 * <p>
 * {@link Demand} 객체 또는 도메인 객체의 필드에 지정된다.
 * <p>
 * 단, 도메인 객체의 경우 이름이 {@code uid}, {@code creation}, {@code modification}인 필드는 이 어노테이션의 지정이 없어도 일괄
 * 업데이트 되지 않는다.
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface EasyUpdateIgnore {

}
