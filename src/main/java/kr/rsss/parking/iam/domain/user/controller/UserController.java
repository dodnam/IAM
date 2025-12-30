package kr.rsss.parking.iam.domain.user.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import kr.rsss.parking.iam.domain.user.demand.UserCreateDemand;
import kr.rsss.parking.iam.domain.user.demand.UserListDemand;
import kr.rsss.parking.iam.domain.user.demand.UserPatchDemand;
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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResultPayload<PageData<UserEntity>> listUsers(@AuthenticationPrincipal Principal principal,
                                                         @Valid UserListDemand demand) {
        PageData<UserEntity> result = userService.listUsers(demand);
        return ResultPayload.ok(result);
    }

    @GetMapping("/{id}")
    public ResultPayload<UserEntity> findUser(@AuthenticationPrincipal Principal principal,
                                                         @PathVariable String id) {
        UserEntity result = userService.findUserById(id).orElseThrow(() -> new ResultException(EndResults.ID_NOT_EXISTED));
        return ResultPayload.ok(result);
    }

    @PostMapping
    public ResultPayload<UserDto> createUser(@AuthenticationPrincipal Principal principal,
                                             HttpServletResponse response,
                                            @RequestBody @Valid UserCreateDemand demand) {
        UserDto result = userService.createUser(demand);
        return ResultPayload.created(response, "/api/v1/users/" + result.getId(), result);
    }

    @PatchMapping("/{id}")
    public ResultPayload<UserEntity> patchUser(@AuthenticationPrincipal Principal principal,
                                            @RequestBody @Valid UserPatchDemand demand,
                                            @PathVariable String id) {
        UserEntity result = userService.patchUser(demand, id).orElseThrow(() -> new ResultException(EndResults.ID_NOT_EXISTED));
        return ResultPayload.updated(result);
    }

    @DeleteMapping("/{id}")
    public ResultPayload<Object> deleteUser(@AuthenticationPrincipal Principal principal,
                                             @PathVariable String id) {
        userService.deleteUser(id);
        return ResultPayload.deleted();
    }
}
