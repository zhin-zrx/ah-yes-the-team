package com.right3.exception;

import com.right3.common.BusinessException;
import com.right3.common.Result;
import com.right3.common.ResultCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 统一响应与全局异常处理的接口测试。
 * <p>测试里挂了一个只在本测试生效的 {@link DemoApi}，用来触发各种异常分支。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(GlobalExceptionHandlerTest.DemoApi.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("健康检查返回统一响应结构")
    void healthReturnsWrappedResult() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.service").value("right3-backend"));
    }

    @Test
    @DisplayName("业务异常返回异常自带的 code 和文案")
    void businessExceptionReturnsItsCode() throws Exception {
        mockMvc.perform(get("/test/business"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("用户不存在"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    @DisplayName("请求体校验失败返回 400 和字段提示")
    void invalidBodyReturnsFieldMessage() throws Exception {
        mockMvc.perform(post("/test/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("名字不能为空")));
    }

    @Test
    @DisplayName("查询参数校验失败返回 400")
    void invalidParameterReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/test/list").param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("页码不能小于 1"));
    }

    @Test
    @DisplayName("缺少必填参数返回 400 并指明参数名")
    void missingParameterReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/test/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("缺少必填参数: keyword"));
    }

    @Test
    @DisplayName("请求体不是合法 JSON 返回 400")
    void malformedJsonReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/test/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("JSON")));
    }

    @Test
    @DisplayName("路径不存在返回 404")
    void unknownPathReturnsNotFound() throws Exception {
        mockMvc.perform(get("/test/not-exists"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value(ResultCode.NOT_FOUND.getMessage()));
    }

    @Test
    @DisplayName("请求方法不支持返回 405")
    void wrongMethodReturnsMethodNotAllowed() throws Exception {
        mockMvc.perform(post("/test/ok"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value(405))
                .andExpect(jsonPath("$.message").value(containsString("POST")));
    }

    @Test
    @DisplayName("未预料的异常返回 500 且不暴露细节")
    void unexpectedExceptionReturnsInternalError() throws Exception {
        mockMvc.perform(get("/test/error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(ResultCode.INTERNAL_ERROR.getMessage()));
    }

    /** 只在测试里使用的接口，用来触发各种异常分支 */
    @RestController
    @RequestMapping("/test")
    static class DemoApi {

        record DemoBody(@NotBlank(message = "名字不能为空") String name) {
        }

        @GetMapping("/ok")
        Result<Map<String, Object>> ok() {
            return Result.ok(Map.of("demo", true));
        }

        @GetMapping("/business")
        Result<Void> business() {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        @PostMapping("/body")
        Result<Void> create(@Valid @RequestBody DemoBody body) {
            return Result.ok();
        }

        @GetMapping("/list")
        Result<Void> list(@RequestParam @Min(value = 1, message = "页码不能小于 1") int page) {
            return Result.ok();
        }

        @GetMapping("/search")
        Result<Void> search(@RequestParam String keyword) {
            return Result.ok();
        }

        @GetMapping("/error")
        Result<Void> error() {
            throw new IllegalStateException("模拟未处理的异常");
        }
    }
}
