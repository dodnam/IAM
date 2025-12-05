package kr.rsss.parking.iam.domain.user.controller;

import jakarta.validation.Valid;
import kr.rsss.parking.iam.domain.user.demand.UserCreateDemand;
import kr.rsss.parking.iam.domain.user.demand.UserListDemand;
import kr.rsss.parking.iam.domain.user.dto.UserDto;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.domain.user.service.UserService;
import kr.rsss.parking.iam.global.domain.security.Principal;
import kr.rsss.parking.iam.global.result.EndResults;
import kr.rsss.parking.iam.global.result.ResultPayload;
import kr.rsss.parking.iam.global.result.data.PageData;
import kr.rsss.parking.iam.global.result.exception.ResultException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    @GetMapping("/{userId}")
    public ResultPayload<UserDto> findUser(@AuthenticationPrincipal Principal principal,
                                                         @RequestParam Integer userId) {
        UserDto result = userService.findUserByUserId(userId).orElseThrow(() -> new ResultException(EndResults.ID_NOT_EXISTED));
        return ResultPayload.ok(result);
    }
    // 유저 생성
    public ResultPayload<UserDto> createUser(@AuthenticationPrincipal Principal principal,
                                                        @Valid UserCreateDemand demand) {
        UserDto result = userService.createUser(demand);
        return ResultPayload.ok();
    }

    // 유저 수정

    // 유저 패스워드 변경

    // 유저 삭제

}
