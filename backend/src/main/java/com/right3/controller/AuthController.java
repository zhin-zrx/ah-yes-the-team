package com.right3.controller;

import com.right3.common.Result;
import com.right3.config.OpenApiConfig;
import com.right3.dto.LoginRequest;
import com.right3.dto.RegisterRequest;
import com.right3.security.AuthInterceptor;
import com.right3.service.UserService;
import com.right3.vo.LoginVO;
import com.right3.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证相关接口：注册、登录、获取当前用户。
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证", description = "注册、登录与当前用户")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** 用户注册，成功后返回用户信息（不含密码） */
    @Operation(summary = "用户注册", description = "注册新账号，成功后返回用户信息（不含密码）")
    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.ok(userService.register(request));
    }

    /** 用户登录，成功后返回 JWT 与当前用户信息 */
    @Operation(summary = "用户登录", description = "校验用户名密码，成功后返回 JWT 与当前用户信息")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(userService.login(request));
    }

    /**
     * 获取当前登录用户。
     * <p>用户 id 由 {@link AuthInterceptor} 校验 token 后写入 request attribute。
     */
    @Operation(summary = "获取当前用户", description = "根据请求头里的 token 返回当前登录用户")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @GetMapping("/me")
    public Result<UserVO> me(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId) {
        return Result.ok(userService.currentUser(userId));
    }
}
