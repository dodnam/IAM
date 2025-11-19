package kr.rsss.parking.iam.domain.global.commons.easyupdate;

/**
 * 일괄 수정(Easy Update) 중 발생하는 예외
 */
public class EasyUpdateException extends RuntimeException {

    public EasyUpdateException(Throwable cause) {
        super(cause);
    }

    public EasyUpdateException(String message, Throwable cause) {
        super(message, cause);
    }
}
