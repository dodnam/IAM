package kr.rsss.parking.iam.domain.authentication.controller;

import kr.rsss.parking.iam.domain.authentication.LoginRequest;
import kr.rsss.parking.iam.domain.authentication.dto.TokenResponse;
import kr.rsss.parking.iam.domain.authentication.service.TokenService;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.ResultPayload;
import kr.rsss.parking.iam.domain.global.result.exception.ResultException;
import kr.rsss.parking.iam.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sso")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final UserRepository userRepository;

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

}
