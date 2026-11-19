package com.right3.controller;

import com.right3.common.Result;
import com.right3.dto.DropBottleRequest;
import com.right3.dto.ReplyBottleRequest;
import com.right3.security.AuthInterceptor;
import com.right3.service.BottleService;
import com.right3.vo.BottleReplyVO;
import com.right3.vo.BottleVO;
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
 * 音瓶接口。
 * <p>用户 id 由 {@link AuthInterceptor} 校验 token 后写入 request attribute，接口不接受前端传入的用户 id。
 */
@CrossOrigin
@RestController
@RequestMapping("/api/bottles")
public class BottleController {

    private final BottleService bottleService;

    public BottleController(BottleService bottleService) {
        this.bottleService = bottleService;
    }

    /** 投递匿名音瓶 */
    @PostMapping("/drop")
    public Result<Void> dropBottle(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @Valid @RequestBody DropBottleRequest request) {
        bottleService.dropBottle(userId, request);
        return Result.ok("投递成功", null);
    }

    /** 随机捞取一个不属于自己的未捞音瓶 */
    @GetMapping("/draw")
    public Result<BottleVO> drawBottle(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId) {
        return Result.ok(bottleService.drawBottle(userId));
    }

    /** 回复一条捞到的音瓶，写回原瓶作者 */
    @PostMapping("/reply")
    public Result<Void> replyBottle(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @Valid @RequestBody ReplyBottleRequest request) {
        bottleService.replyBottle(userId, request);
        return Result.ok("回复成功", null);
    }

    /** 查看自己投递的音瓶收到的回复 */
    @GetMapping("/replies")
    public Result<List<BottleReplyVO>> listMyReplies(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId) {
        return Result.ok(bottleService.listMyReplies(userId));
    }
}
