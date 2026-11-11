package com.right3.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/member3")
public class Member3Controller {

    // 使用内存存储数据，确保测试时不需要依赖数据库
    private List<Map<String, Object>> checkInList = new ArrayList<>();
    private List<Map<String, Object>> bottleList = new ArrayList<>();

    // ================= 1. 打卡接口 =================
    @PostMapping("/checkin")
    public Map<String, Object> checkIn(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        String userId = String.valueOf(request.get("userId"));
        String today = LocalDate.now().toString(); 

        // 防重逻辑：检查今天是否已经打过卡
        for (Map<String, Object> record : checkInList) {
            if (record.get("userId").equals(userId) && record.get("date").equals(today)) {
                response.put("success", false);
                response.put("message", "今天已经打过卡啦，明天再来吧～");
                return response;
            }
        }

        request.put("date", today);
        checkInList.add(request);
        response.put("success", true);
        response.put("message", "打卡成功");
        return response;
    }

    // ================= 2. 投递音瓶接口 =================
    @PostMapping("/bottle/drop")
    public Map<String, Object> dropBottle(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        request.put("isDrawn", false);
        request.put("id", UUID.randomUUID().toString()); 
        bottleList.add(request);
        
        response.put("success", true);
        response.put("message", "投递成功");
        return response;
    }

    // ================= 3. 捞取音瓶接口 =================
    @GetMapping("/bottle/draw")
    public Map<String, Object> drawBottle(@RequestParam String userId) {
        Map<String, Object> response = new HashMap<>();
        
        List<Map<String, Object>> candidates = new ArrayList<>();
        for (Map<String, Object> bottle : bottleList) {
            String bottleOwner = String.valueOf(bottle.get("userId"));
            boolean isDrawn = (boolean) bottle.get("isDrawn");
            
            // 过滤逻辑：不能是自己的，且没被捞过
            if (!bottleOwner.equals(userId) && !isDrawn) {
                candidates.add(bottle);
            }
        }

        if (candidates.isEmpty()) {
            response.put("success", false);
            response.put("message", "暂时没有可以捞的音瓶啦，稍后再来看看吧～");
            return response;
        }

        // 随机抽取算法
        Random random = new Random();
        Map<String, Object> pickedBottle = candidates.get(random.nextInt(candidates.size()));
        pickedBottle.put("isDrawn", true);

        response.put("success", true);
        response.put("message", "捞到了！");
        response.put("data", pickedBottle);
        return response;
    }
}