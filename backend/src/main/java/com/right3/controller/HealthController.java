package com.right3.controller;

import com.right3.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "系统", description = "健康检查等系统接口")
public class HealthController {

    /** 健康检查，返回统一响应结构 */
    @Operation(summary = "健康检查", description = "无需登录，用于探活")
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "right3-backend");
        body.put("time", OffsetDateTime.now().toString());
        return Result.ok(body);
    }
}
