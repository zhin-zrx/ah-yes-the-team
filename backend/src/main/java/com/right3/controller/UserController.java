package com.right3.controller;

import com.right3.common.Result;
import com.right3.config.OpenApiConfig;
import com.right3.dto.ChangePasswordRequest;
import com.right3.dto.UpdateProfileRequest;
import com.right3.security.AuthInterceptor;
import com.right3.service.UserService;
import com.right3.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前登录用户的个人资料与密码管理接口。
 * <p>用户 id 由 {@link AuthInterceptor} 校验 token 后写入 request attribute，接口不接受前端传入的用户 id。
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "用户", description = "当前登录用户的资料与密码管理")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 更新当前用户的昵称与头像，字段不传表示不修改 */
    @Operation(summary = "更新个人资料", description = "字段不传表示不修改，头像传空字符串表示清空")
    @PutMapping("/me")
    public Result<UserVO> updateProfile(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @Valid @RequestBody UpdateProfileRequest request) {
        return Result.ok(userService.updateProfile(userId, request));
    }

    /** 修改当前用户的密码，成功后原密码立即失效 */
    @Operation(summary = "修改密码", description = "校验原密码后写入新密码，成功后原密码立即失效")
    @PutMapping("/me/password")
    public Result<Void> changePassword(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(userId, request);
        return Result.ok();
    }
}
