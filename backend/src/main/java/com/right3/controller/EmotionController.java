package com.right3.controller;

import com.right3.common.Result;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.LocalDate;

@CrossOrigin // 解决跨域
@RestController
@RequestMapping("/api/checkin") // 统一的基础路径
public class EmotionController {

    // ============ 内存存储数据（代替数据库） ============
    private List<Map<String, Object>> checkInList = new ArrayList<>();
    private List<Map<String, Object>> bottleList = new ArrayList<>();

    // ====================================================
    // 1. 打卡提交接口 (前端要求：/api/checkin/submit)
    // ====================================================
    @PostMapping("/submit")
    public Result<?> submitCheckIn(@RequestBody Map<String, Object> request) {
        String userId = String.valueOf(request.get("userId"));
        String today = LocalDate.now().toString(); 

        // 防重逻辑
        for (Map<String, Object> record : checkInList) {
            if (record.get("userId").equals(userId) && record.get("date").equals(today)) {
                return Result.fail(400, "今天已经打过卡啦，明天再来吧～");
            }
        }

        request.put("date", today);
        checkInList.add(request);
        return Result.ok("打卡成功");
    }

    // ====================================================
    // 2. 打卡列表接口 (前端要求：/api/checkin/list)
    // ====================================================
    @GetMapping("/list")
    public Result<?> getCheckInList(@RequestParam String userId) {
        List<Map<String, Object>> userRecords = new ArrayList<>();
        for (Map<String, Object> record : checkInList) {
            if (record.get("userId").equals(userId)) {
                userRecords.add(record);
            }
        }
        return Result.ok(userRecords);
    }

    // ====================================================
    // 3. 投递音瓶接口 (路径：/api/checkin/bottle/drop)
    // ====================================================
    @PostMapping("/bottle/drop")
    public Result<?> dropBottle(@RequestBody Map<String, Object> request) {
        request.put("isDrawn", false);
        request.put("id", UUID.randomUUID().toString()); 
        bottleList.add(request);
        return Result.ok("投递成功");
    }

    // ====================================================
    // 4. 捞取音瓶接口 (路径：/api/checkin/bottle/draw)
    // ====================================================
    @GetMapping("/bottle/draw")
    public Result<?> drawBottle(@RequestParam String userId) {
        List<Map<String, Object>> candidates = new ArrayList<>();
        for (Map<String, Object> bottle : bottleList) {
            String bottleOwner = String.valueOf(bottle.get("userId"));
            boolean isDrawn = (boolean) bottle.get("isDrawn");
            
            // 过滤：不能是自己的，且没被捞过
            if (!bottleOwner.equals(userId) && !isDrawn) {
                candidates.add(bottle);
            }
        }

        if (candidates.isEmpty()) {
            return Result.fail(400, "暂时没有可以捞的音瓶啦～");
        }

        // 随机抽取
        Random random = new Random();
        Map<String, Object> pickedBottle = candidates.get(random.nextInt(candidates.size()));
        pickedBottle.put("isDrawn", true);

        return Result.ok(pickedBottle);
    }
}