package com.right3.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档配置。
 * <p>Swagger UI 地址 {@code /swagger-ui.html}，原始 JSON 在 {@code /v3/api-docs}。
 * 文档里声明 Bearer 鉴权方案，联调时点右上角 Authorize 填登录返回的 token 即可。
 */
@Configuration
public class OpenApiConfig {

    /** 安全方案名称，控制器上的 {@code @SecurityRequirement} 引用这个常量 */
    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI right3OpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Right3 后端接口")
                        .description("Right3 情绪陪伴小程序后端接口。除注册、登录和健康检查外，"
                                + "其余接口都需要登录，把登录接口返回的 token 填进 Authorize 后即可调试。")
                        .version("0.0.1"))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录接口返回的 JWT，只填 token 本身，不需要加 Bearer 前缀")));
    }
}
