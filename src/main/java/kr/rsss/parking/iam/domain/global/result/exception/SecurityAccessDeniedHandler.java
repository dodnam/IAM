package kr.rsss.parking.iam.domain.global.result.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.rsss.parking.iam.domain.global.result.EndResult;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

public class SecurityAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        EndResult permissionDenied = EndResults.PERMISSION_DENIED;
        ResultException resultException = new ResultException(permissionDenied);

        String permissionDeniedJson = ExceptionHandlingControllerAdvise.handleCustomResultException(resultException, request, response);

        response.getWriter().write(permissionDeniedJson);
    }
}
