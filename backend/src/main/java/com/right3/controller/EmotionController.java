package com.right3.controller;

import com.right3.common.Result; // 导入你们团队的统一返回格式
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/member3")
public class EmotionController {

    // 内存存储数据
    private List<Map<String, Object>> checkInList = new ArrayList<>();
    private List<Map<String, Object>> bottleList = new ArrayList<>();

    // ================= 1. 打卡接口 =================
    @PostMapping("/checkin")
    public Result<?> checkIn(@RequestBody Map<String, Object> request) {
        String userId = String.valueOf(request.get("userId"));
        String today = LocalDate.now().toString(); 

        // 防重逻辑
        for (Map<String, Object> record : checkInList) {
            if (record.get("userId").equals(userId) && record.get("date").equals(today)) {
                // 失败时，统一用 Result.fail (传 400 代表业务错误)
                return Result.fail(400, "今天已经打过卡啦，明天再来吧～");
            }
        }

        request.put("date", today);
        checkInList.add(request);
        // 成功时，统一用 Result.ok
        return Result.ok("打卡成功");
    }

    // ================= 2. 投递音瓶接口 =================
    @PostMapping("/bottle/drop")
    public Result<?> dropBottle(@RequestBody Map<String, Object> request) {
        request.put("isDrawn", false);
        request.put("id", UUID.randomUUID().toString()); 
        bottleList.add(request);
        
        return Result.ok("投递成功");
    }

    // ================= 3. 捞取音瓶接口 =================
    @GetMapping("/bottle/draw")
    public Result<?> drawBottle(@RequestParam String userId) {
        List<Map<String, Object>> candidates = new ArrayList<>();
        for (Map<String, Object> bottle : bottleList) {
            String bottleOwner = String.valueOf(bottle.get("userId"));
            boolean isDrawn = (boolean) bottle.get("isDrawn");
            
            if (!bottleOwner.equals(userId) && !isDrawn) {
                candidates.add(bottle);
            }
        }

        if (candidates.isEmpty()) {
            return Result.fail(400, "暂时没有可以捞的音瓶啦，稍后再来看看吧～");
        }

        // 随机抽取
        Random random = new Random();
        Map<String, Object> pickedBottle = candidates.get(random.nextInt(candidates.size()));
        pickedBottle.put("isDrawn", true);

        // 成功返回数据
        return Result.ok(pickedBottle);
    }
}