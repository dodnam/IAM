package kr.rsss.parking.iam.domain.user.controller;

import jakarta.validation.Valid;
import kr.rsss.parking.iam.domain.user.demand.UserListDemand;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.domain.user.service.UserService;
import kr.rsss.parking.iam.global.domain.security.Principal;
import kr.rsss.parking.iam.global.result.ResultPayload;
import kr.rsss.parking.iam.global.result.data.PageData;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 리스트 조회
    @GetMapping("")
    public ResultPayload<PageData<UserEntity>> listUsers(@AuthenticationPrincipal Principal principal,
                                                         @Valid UserListDemand demand) {
        PageData<UserEntity> result = userService.listUsers(demand);
        return ResultPayload.ok(result);
    }
    // 단건 조회

    // 유저 생성

    // 유저 수정

    // 유저 패스워드 변경

    // 유저 삭제

}
