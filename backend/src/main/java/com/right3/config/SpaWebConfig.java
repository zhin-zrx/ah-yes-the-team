package com.right3.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
import java.util.Set;

/**
 * 前后端打包进同一个 jar 时的 SPA 路由回退。
 * <p>Vue Router 使用 history 模式，直接访问或刷新 {@code /profile}、{@code /replies}
 * 这类前端路由时服务器上并没有对应文件，统一回退到 {@code index.html}。
 * <p>带扩展名的静态资源和 {@code /api}、Swagger、H2 控制台等后端路径不参与回退，
 * 避免把接口 404 或静态文件请求错误地返回成 HTML。
 */
@Configuration
public class SpaWebConfig implements WebMvcConfigurer {

    /** 与 src/router/index.js 中的前端页面保持一致 */
    private static final Set<String> SPA_ROUTES = Set.of(
            "", "/", "home", "login", "register", "checkin",
            "report", "bottle", "receive", "review", "replies", "profile");

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        // 只回退 router 里存在的前端路由，其他未知路径仍按 404 处理
                        String route = resourcePath;
                        if (route.startsWith("/")) {
                            route = route.substring(1);
                        }
                        if (route.endsWith("/") && !route.isEmpty()) {
                            route = route.substring(0, route.length() - 1);
                        }
                        if (!SPA_ROUTES.contains(route)) {
                            return null;
                        }
                        Resource index = new ClassPathResource("static/index.html");
                        return index.exists() ? index : null;
                    }
                });
    }
}
