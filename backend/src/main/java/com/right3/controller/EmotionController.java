package com.right3.controller;

import com.right3.common.Result;
import com.right3.dto.CheckInRequest;
import com.right3.dto.DropBottleRequest;
import com.right3.dto.ReplyBottleRequest;
import com.right3.security.AuthInterceptor;
import com.right3.service.EmotionService;
import com.right3.vo.BottleReplyVO;
import com.right3.vo.BottleVO;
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
 * 打卡与音瓶接口。
 * <p>用户 id 由 {@link AuthInterceptor} 校验 token 后写入 request attribute，接口不接受前端传入的用户 id。
 */
@CrossOrigin
@RestController
@RequestMapping("/api/checkin")
public class EmotionController {

    private final EmotionService emotionService;

    public EmotionController(EmotionService emotionService) {
        this.emotionService = emotionService;
    }

    /** 提交当天打卡 */
    @PostMapping("/submit")
    public Result<Void> submitCheckIn(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @Valid @RequestBody CheckInRequest request) {
        emotionService.submitCheckIn(userId, request);
        return Result.ok("打卡成功", null);
    }

    /** 获取自己的打卡列表，按日期倒序 */
    @GetMapping("/list")
    public Result<List<CheckInVO>> listCheckIns(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId) {
        return Result.ok(emotionService.listCheckIns(userId));
    }

    /** 投递匿名音瓶 */
    @PostMapping("/bottle/drop")
    public Result<Void> dropBottle(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @Valid @RequestBody DropBottleRequest request) {
        emotionService.dropBottle(userId, request);
        return Result.ok("投递成功", null);
    }

    /** 随机捞取一个不属于自己的未捞音瓶 */
    @GetMapping("/bottle/draw")
    public Result<BottleVO> drawBottle(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId) {
        return Result.ok(emotionService.drawBottle(userId));
    }

    /** 回复一条捞到的音瓶，写回原瓶作者 */
    @PostMapping("/bottle/reply")
    public Result<Void> replyBottle(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @Valid @RequestBody ReplyBottleRequest request) {
        emotionService.replyBottle(userId, request);
        return Result.ok("回复成功", null);
    }

    /** 查看自己投递的音瓶收到的回复 */
    @GetMapping("/bottle/replies")
    public Result<List<BottleReplyVO>> listMyReplies(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId) {
        return Result.ok(emotionService.listMyReplies(userId));
    }
}
