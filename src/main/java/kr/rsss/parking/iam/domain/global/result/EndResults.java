package kr.rsss.parking.iam.domain.global.result;

import kr.rsss.parking.iam.domain.global.commons.logging.ErrorLogger;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EndResults {

    /*
     * 200/201
     */
    public static final EndResult OK = new EndResult(
            200000, "성공했습니다.", ErrorLogger.Level.NONE);
    public static final EndResult AVAILABLE = new EndResult(
            200001, "사용 가능합니다.", ErrorLogger.Level.NONE);
    public static final String AVAILABLE_WITH_NAME = "사용 가능한 %s입니다.";
    public static final EndResult UPDATED = new EndResult(
            200700, "수정했습니다.", ErrorLogger.Level.NONE);
    public static final EndResult DELETED = new EndResult(
            200900, "삭제했습니다.", ErrorLogger.Level.NONE);
    // 삭제를 시도했으나 대상 자원이 없는 경우. 404도 가능하지만 정책적으로 성공으로 응답한다.
    public static final EndResult NO_RESOURCE = new EndResult(
            200910, "삭제했습니다.", ErrorLogger.Level.NONE);
    public static final EndResult CREATED = new EndResult(
            201000, "등록했습니다.", ErrorLogger.Level.NONE);

    /*
     * 400
     */
    public static final EndResult BAD_REQUEST = new EndResult(
            400000, "잘못된 요청입니다.", ErrorLogger.Level.DEBUG);
    public static final EndResult BAD_REQUEST_FIND_DELETED = new EndResult(
            400000, "잘못된 요청입니다. 이미 삭제되었습니다.", ErrorLogger.Level.DEBUG);
    public static final String BAD_REQUEST_NOT_FOUND = "일치하는 요청 정보를 찾을 수 없습니다. %s: %s";
    public static final String BAD_REQUEST_INVALID = "조건에 맞지 않습니다.";
    public static final String BAD_REQUEST_DELETE_MYSELF = "본인 계정은 삭제할 수 없습니다.";
    public static final String BAD_REQUEST_NOT_DELETABLE = "삭제할 수 없는 값입니다.";
    public static final String USER_ALREADY_DELETED_MESSAGE = "선택한 사용자는 이미 삭제되었습니다.";
    public static final String PARKING_LOT_ALREADY_DELETED_MESSAGE = "선택한 주차장은 이미 삭제되었습니다.";
    public static final String SERVER_ALREADY_DELETED_MESSAGE = "선택한 원격 정보는 이미 삭제되었습니다.";
    public static final String VOC_DELETED_MESSAGE = "선택한 VoC 접수 내용는 이미 삭제되었습니다.";
    public static final String OUT_OF_STOCK_MESSAGE = "재고가 부족합니다 (남은 재고: %d 개)";
    public static final String IMAGE_UPLOAD_LIMIT = "이미지는 %d개 이상 등록 할 수 없습니다.";
    public static final String BAD_REQUEST_VOC_ONLINE_PARKINGLOT = "입력한 현장 정보와 온라인 문의로 등록된 현장 정보가 다릅니다.";
    public static final String BAD_REQUEST_VOC_ONLINE_CONTEXT = "온라인 문의 내용과 동일해야 합니다.";
    public static final String BAD_REQUEST_NO_COMPANY = "소속(회사)을 선택해야 합니다.";

    public static final String BAD_REQUEST_NOTIFICATION_INACTIVE = "사용자의 알림이 비활성되어 있습니다.(사용자 아이디: %s)";

    public static final EndResult FIELD_BINDING_FAILED = new EndResult(
            400100, "잘못된 매개변수입니다.", ErrorLogger.Level.DEBUG);
    public static final String DOWNLOAD_PASSWORD_INVALID = "비밀번호 형식이 잘못되었습니다.";
    public static final String USER_ACTIVATION_FAILED = "다음 필수 정보가 누락되어 활성화 할 수 없습니다.";

    public static final EndResult BAD_REQUEST_PERMISSION_NAME = new EndResult(
            400200, "입력하신 권한 명이 잘못됐습니다. 다시 확인해주세요.", ErrorLogger.Level.DEBUG);
    public static final EndResult BAD_REQUEST_NOTIFICATION_TYPE_DUPLICATE = new EndResult(
            400202, "이미 등록된 알림 방식입니다. 다시 확인해주세요.", ErrorLogger.Level.DEBUG);

    public static final EndResult RULE_VIOLATED = new EndResult(
            400600, "규칙에 위반된 요청입니다.", ErrorLogger.Level.DEBUG);
    public static final String RULE_VIOLATED_NOT_PERMITTED = "관리자 또는 매니저는 변경할 수 없습니다.";

    public static final EndResult RULE_VIOLATED_VOC = new EndResult(
            400601, "규칙에 위반된 요청입니다.", ErrorLogger.Level.DEBUG);
    public static final String RULE_VIOLATED_VOC_TYPE = "VoC 접수 등록 구분이 실제 접수 방식과 다릅니다.";
    public static final EndResult VIOLATED_TEMPLATE = new EndResult(
            400701, "양식이 잘못됐습니다.", ErrorLogger.Level.DEBUG);

    /*
     * 401
     */
    public static final EndResult UNAUTHENTICATED = new EndResult(
            401000, "로그인이 필요합니다.", ErrorLogger.Level.DEBUG);
    public static final EndResult INVALID_TOKEN = new EndResult(
            401100, "인증 토큰이 유효하지 않습니다.", ErrorLogger.Level.DEBUG);
    public static final EndResult EXPIRED_TOKEN = new EndResult(
            401100, "인증 토큰이 만료되었습니다.", ErrorLogger.Level.DEBUG);
    public static final EndResult USER_NOT_EXISTED = new EndResult(
            401200, "사용자가 없습니다.", ErrorLogger.Level.DEBUG);
    public static final EndResult ID_NOT_EXISTED = new EndResult(
            401200, "아이디가 존재하지 않습니다. 아이디를 확인해주세요.", ErrorLogger.Level.DEBUG);
    public static final EndResult PASSWORD_MISMATCHED = new EndResult(
            401300, "비밀번호가 일치하지 않습니다.", ErrorLogger.Level.DEBUG);
    public static final EndResult PASSWORD_CONFIRM_MISMATCHED = new EndResult(
            401301, "비밀번호 입력 값이 다릅니다.", ErrorLogger.Level.DEBUG);
    public static final EndResult PASSWORD_EMPTY_MY = new EndResult(
            401302, "본인의 비밀번호를 변경하는 경우 반드시 현재 비밀번호를 입력해야 합니다.", ErrorLogger.Level.DEBUG);
    public static final EndResult PASSWORD_MISMATCHING_COUNT_EXCEEDED = new EndResult(
            401350, "비밀번호 입력 횟수를 초과했습니다.\n잠시 후 이용해주세요.", ErrorLogger.Level.DEBUG);
    public static final EndResult TFA_NOT_VERIFIED = new EndResult(
            401400, "2차 인증이 필요합니다.", ErrorLogger.Level.DEBUG);
    public static final EndResult TFA_CODE_MISMATCHED = new EndResult(
            401450, "2차 인증 코드가 틀렸습니다.", ErrorLogger.Level.DEBUG);

    /*
     * 403
     */
    public static final EndResult FORBIDDEN = new EndResult(
            403000, "금지된 접근입니다.", ErrorLogger.Level.DEBUG);
    public static final String FORBIDDEN_INACTIVE = "현재 계정은 접근이 제한되었습니다. 관리자에게 문의해주세요.";
    public static final EndResult PERMISSION_DENIED = new EndResult(
            403500, "권한이 없습니다.", ErrorLogger.Level.DEBUG);

    /*
     * 404
     */
    public static final EndResult NOT_FOUND = new EndResult(
            404000, "자료를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_USER = new EndResult(
            404001, "사용자를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_PERMISSION = new EndResult(
            404002, "권한을 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_NOTIFICATION = new EndResult(
            404003, "사용자 알림 정보를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_COMPANY = new EndResult(
            404004, "소속(회사)을 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_CATEGORY = new EndResult(
            404005, "분류를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final String NO_REGISTERED_CATEGORY_MESSAGE = "등록된 카테고리가 없습니다.";
    public static final String CATEGORY_ITEM_NOT_FOUND_MESSAGE = "%s 카테고리에 '%s'가 존재하지 않습니다.";
    public static final String NO_MAIN_USER_FROM_GROUP = "%s에는 사용자가 없습니다.";

    public static final EndResult NOT_FOUND_PARKINGLOT = new EndResult(
            404006, "현장을 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_FILE = new EndResult(
            404007, "문서를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final String NOT_SAME_COMPANY = "로그인한 사용자와 같은 소속(회사)을 요청해야 합니다.";

    public static final EndResult NOT_FOUND_SERVER = new EndResult(
            404008, "서버 정보를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_VEHICLE = new EndResult(
            404009, "차량을 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_VEHICLE_DETAIL = new EndResult(
            404010, "정산 중인 차량 정보를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_SEASONAL = new EndResult(
            404011, "정기권 정보를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_REQUEST_MACHINE_CONTROL = new EndResult(
            404012, "명령을 전달하지 못했습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_PROCESS_ALIVE = new EndResult(
            404013, "ALIVE 정보를 처리하지 못했습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_PROCESS_STATUS = new EndResult(
            404014, "STATUS 정보를 처리하지 못했습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_VISIT_COUPON_TEMPLATE = new EndResult(
            404015, "할인권 정보를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_FEE_RULES = new EndResult(
            404016, "요금제 정보를 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_SUPPLIES = new EndResult(
            404017, "소모품을 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_VOC_TIMELINE = new EndResult(
            404018, "VoC 조치사항을 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_VOC = new EndResult(
            404019, "VoC 내용을 찾을 수 없습니다.", ErrorLogger.Level.NONE);
    public static final EndResult NOT_FOUND_VOC_ONLINE = new EndResult(
            404020, "문의 내용을 찾을 수 없습니다.", ErrorLogger.Level.NONE);

    /*
     * 405
     */
    public static final EndResult METHOD_NOT_ALLOWED = new EndResult(
            405000, "허용되지 않는 메소드입니다.", ErrorLogger.Level.NONE);

    public static final EndResult RESOURCE_CONFLICT = new EndResult(
            405100, "동일한 값이 존재합니다.", ErrorLogger.Level.DEBUG);
    public static final String RESOURCE_CONFLICT_VALUE = "이미 사용된 '%s'가 있습니다.\n확인 후 다시 입력해주세요.";
    public static final String RESOURCE_CONFLICT_REGISTER = "이미 등록되었습니다.(중복된 내용: %s)";

    /*
     * 409
     */
    public static final EndResult RESOURCE_IN_USE = new EndResult(
            409000, "사용 중인 데이터는 삭제할 수 없습니다.", ErrorLogger.Level.NONE);
    public static final String SUPPLIES_IN_USE = "사용 중인 소모품이 있는 경우 삭제할 수 없습니다.";
    public static final String PARKING_LOT_CATEGORY_IN_USE = "해당 항목으로 분류된 현장이 있어 삭제 할 수 없습니다. 확인 후 다시 시도해주세요";
    public static final String VOC_CATEGORY_IN_USE = "해당 항목으로 분류된 VoC 문의 내용이 있어 삭제 할 수 없습니다. 확인 후 다시 시도해주세요";

    /*
     * 415
     */
    public static final EndResult UNSUPPORTED_MEDIA_TYPE = new EndResult(
            415000, "지원되지 않는 미디어 타입입니다.", ErrorLogger.Level.NONE);

    /**
     * 422
     */
    public static final EndResult UNPROCESSABLE_ENTITY = new EndResult(
            422000, "데이터 조회 과정에서 오류가 발생했습니다.", ErrorLogger.Level.NONE);

    /*
     * 500
     */
    public static final EndResult INTERNAL_SERVER_ERROR = new EndResult(
            500000, "요청 처리 중 오류가 발생했습니다.", ErrorLogger.Level.ERROR);
    public static final EndResult IO_ERROR = new EndResult(
            500100, "파일 등 입출력 과정에서 오류가 발생했습니다.", ErrorLogger.Level.ERROR);
    public static final EndResult REQUIRED_DATA_NOT_FOUND = new EndResult(
            500100, "작업에 필요한 자료를 찾을 수 없습니다.", ErrorLogger.Level.ERROR);
    public static final EndResult ENCRYPT_ERROR = new EndResult(
            500500, "암호-복화화 과정에서 오류가 발생했습니다.", ErrorLogger.Level.ERROR);
    public static final EndResult DATA_INTEGRITY_VIOLATION_ERROR = new EndResult(
            500600, "데이터가 정합하지 않습니다. ", ErrorLogger.Level.ERROR);
    public static final EndResult KEY_DUPLICATED = new EndResult(
            500700, "키 값이 중복되었습니다.", ErrorLogger.Level.ERROR);

    /*
     * 501
     */
    public static final EndResult NOT_IMPLEMENTED = new EndResult(
            501000, "구현되지 않은 서비스입니다.", ErrorLogger.Level.DEBUG);

    /*
     * 503
     */
    public static final EndResult SERVICE_UNAVAILABLE = new EndResult(
            503000, "서비스를 이용할 수 없습니다.", ErrorLogger.Level.DEBUG);

    /*
     * 504
     */
    public static final EndResult TOO_MANY_REQUEST = new EndResult(
            504000, "요청이 너무 빈번합니다. 5초 후에 다시 시도해주세요.", ErrorLogger.Level.DEBUG);
}
