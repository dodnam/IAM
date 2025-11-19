package kr.rsss.parking.iam.domain.authentication.controller;

import jakarta.validation.Valid;
import kr.rsss.parking.iam.domain.authentication.dto.LoginRequest;
import kr.rsss.parking.iam.domain.authentication.dto.TokenResponse;
import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;
import kr.rsss.parking.iam.domain.authentication.service.AuthenticationService;
import kr.rsss.parking.iam.domain.authentication.service.TokenService;
import kr.rsss.parking.iam.domain.global.domain.security.Principal;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.ResultPayload;
import kr.rsss.parking.iam.domain.global.result.exception.ResultException;
import kr.rsss.parking.iam.domain.user.demand.PasswordChangeDemand;
import kr.rsss.parking.iam.domain.user.repository.UserRepository;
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
    private final TokenService tokenService;
    private final UserRepository userRepository;
    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResultPayload<TokenResponse> login(@RequestBody LoginRequest req) {
        var userEntity = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new ResultException(EndResults.NOT_FOUND_USER));

        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword());

        Authentication authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        TokenResponse accessToken = tokenService.createToken(authentication.getName(),
                authentication.getAuthorities().toString(), userEntity.getUid());

        return ResultPayload.ok(accessToken);
    }

    // logout
    // logout은 필요없을 것 같은데... password 변경하는김에 같이 만들자


    @PostMapping("/password")
    public ResultPayload<?> changePassword(Principal securityPrincipal,
                                           @RequestHeader("Authorization") String token,
                                           @RequestBody @Valid PasswordChangeDemand demand) {
        UserCredentials credentials = authenticationService.findUserCredentialsByUserId(securityPrincipal.getId());
//        userService.changePassword(credentials, demand.getUsername(), demand);

//        if (credentials.getUserId().equals(userId)) {
//            authenticationService.logout(token.replace("Bearer ", ""));
//        } else {
//            authenticationService.logout(userId);
//        }


        return ResultPayload.ok();
    }
}
