package com.right3.controller;

import com.right3.common.Result;
import com.right3.dto.CheckInRequest;
import com.right3.security.AuthInterceptor;
import com.right3.service.CheckInService;
import com.right3.vo.CheckInVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 打卡接口。
 * <p>用户 id 由 {@link AuthInterceptor} 校验 token 后写入 request attribute，接口不接受前端传入的用户 id。
 */
@CrossOrigin
@RestController
@RequestMapping("/api/checkin")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    /** 提交当天打卡 */
    @PostMapping("/submit")
    public Result<Void> submitCheckIn(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @Valid @RequestBody CheckInRequest request) {
        checkInService.submitCheckIn(userId, request);
        return Result.ok("打卡成功", null);
    }

    /** 获取自己的打卡列表，按日期倒序 */
    @GetMapping("/list")
    public Result<List<CheckInVO>> listCheckIns(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId) {
        return Result.ok(checkInService.listCheckIns(userId));
    }
}
