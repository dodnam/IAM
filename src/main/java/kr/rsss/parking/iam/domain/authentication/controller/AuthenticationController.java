package kr.rsss.parking.iam.domain.authentication.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import kr.rsss.parking.iam.domain.authentication.demand.LoginRequest;
import kr.rsss.parking.iam.domain.authentication.demand.TokenResponse;
import kr.rsss.parking.iam.domain.authentication.model.UserAccessEntity;
import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;
import kr.rsss.parking.iam.domain.authentication.service.AuthenticationService;
import kr.rsss.parking.iam.domain.authentication.service.TokenService;
import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.domain.security.Principal;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.ResultPayload;
import kr.rsss.parking.iam.domain.global.result.exception.ResultException;
import kr.rsss.parking.iam.domain.global.utils.JwtUtils;
import kr.rsss.parking.iam.domain.user.demand.PasswordChangeDemand;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.domain.user.repository.UserRepository;
import kr.rsss.parking.iam.domain.user.service.UserService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/sso")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResultPayload<TokenResponse> login(@NonNull HttpServletRequest request, @RequestBody LoginRequest req) {
        // 비밀번호 불일치 횟수 확인
        UserCredentials credentials = authenticationService.findUserCredentialsByUsername(req.getUsername());

        if (authenticationService.isMismatchingCountExceeded(credentials)) {
            return new ResultPayload<>(EndResults.PASSWORD_MISMATCHING_COUNT_EXCEEDED);
        }

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword());

        Authentication authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = JwtUtils.createAccessToken(authentication.getName(), authentication.getAuthorities().toString());

        UserAccessEntity userAccess = authenticationService.buildAndSaveAuthorization(credentials, token, U.getClientIp(request));

        return ResultPayload.ok(new TokenResponse(authentication.getName(),
                                                    userAccess.getUsername(),
                                                    token));
    }

    @PostMapping("/logout")
    public ResultPayload<Object> logout(@RequestHeader("Authorization") String token) {
        authenticationService.logout(token.replace("Bearer ", ""));
        return ResultPayload.ok();
    }


    @PostMapping("/password")
    public ResultPayload<?> changePassword(Principal securityPrincipal,
                                           @RequestHeader("Authorization") String token,
                                           @RequestBody @Valid PasswordChangeDemand demand) {
        UserCredentials credentials = authenticationService.findUserCredentialsByUserId(securityPrincipal.getUserId());
        userService.changePassword(credentials, demand);

        authenticationService.logout(token.replace("Bearer ", ""));

        return ResultPayload.ok();
    }
}
