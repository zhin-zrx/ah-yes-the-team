package com.right3.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.jayway.jsonpath.JsonPath;
import com.right3.entity.User;
import com.right3.mapper.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 个人资料与修改密码接口测试。
 * <p>用 local profile 的内嵌 H2，每个用例在事务里执行并回滚。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@Transactional
class UserControllerTest {

    private static final String PASSWORD = "secret123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("更新昵称和头像成功，返回最新用户信息")
    void updateProfileReturnsUpdatedUser() throws Exception {
        String token = registerAndLogin("alice");

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nickname":"爱丽丝","avatarUrl":"https://example.com/a.png"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("alice"))
                .andExpect(jsonPath("$.data.nickname").value("爱丽丝"))
                .andExpect(jsonPath("$.data.avatarUrl").value("https://example.com/a.png"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());

        User stored = findByUsername("alice");
        assertThat(stored.getNickname()).isEqualTo("爱丽丝");
        assertThat(stored.getAvatarUrl()).isEqualTo("https://example.com/a.png");
    }

    @Test
    @DisplayName("只传头像时昵称保持不变")
    void partialUpdateKeepsNickname() throws Exception {
        String token = registerAndLogin("bob");

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"avatarUrl":"https://example.com/b.png"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname").value("bob"))
                .andExpect(jsonPath("$.data.avatarUrl").value("https://example.com/b.png"));
    }

    @Test
    @DisplayName("头像传空字符串表示清空")
    void blankAvatarClearsAvatar() throws Exception {
        String token = registerAndLogin("carol");

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"avatarUrl":"https://example.com/c.png"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"avatarUrl":""}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.avatarUrl").doesNotExist());

        assertThat(findByUsername("carol").getAvatarUrl()).isNull();
    }

    @Test
    @DisplayName("请求里带 username 也不会修改用户名")
    void usernameCannotBeChanged() throws Exception {
        String token = registerAndLogin("dave");

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nickname":"大卫","username":"hacker"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("dave"))
                .andExpect(jsonPath("$.data.nickname").value("大卫"));

        assertThat(findByUsername("dave")).isNotNull();
        assertThat(findByUsername("hacker")).isNull();
    }

    @Test
    @DisplayName("什么都不传返回 400")
    void emptyUpdateReturnsBadRequest() throws Exception {
        String token = registerAndLogin("erin");

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("没有需要更新的内容"));
    }

    @Test
    @DisplayName("昵称为空白返回 400")
    void blankNicknameReturnsBadRequest() throws Exception {
        String token = registerAndLogin("frank");

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nickname":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("昵称不能为空"));
    }

    @Test
    @DisplayName("昵称超过 20 个字符返回 400")
    void tooLongNicknameReturnsBadRequest() throws Exception {
        String token = registerAndLogin("grace");

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nickname":"%s"}
                                """.formatted("a".repeat(21))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("昵称不能超过 20 个字符")));
    }

    @Test
    @DisplayName("不带 token 更新资料返回 401")
    void updateProfileWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(put("/api/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nickname":"nobody"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("账号被禁用后不能更新资料")
    void disabledUserCannotUpdateProfile() throws Exception {
        String token = registerAndLogin("henry");

        User user = findByUsername("henry");
        user.setStatus(User.STATUS_DISABLED);
        userMapper.updateById(user);

        mockMvc.perform(put("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nickname":"亨利"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("修改密码成功后旧密码失效，新密码可以登录")
    void changePasswordReplacesOldPassword() throws Exception {
        String token = registerAndLogin("irene");

        mockMvc.perform(put("/api/users/me/password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"oldPassword":"%s","newPassword":"newSecret456"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"));

        User stored = findByUsername("irene");
        assertThat(passwordEncoder.matches("newSecret456", stored.getPasswordHash())).isTrue();
        assertThat(passwordEncoder.matches(PASSWORD, stored.getPasswordHash())).isFalse();

        login("irene", PASSWORD).andExpect(status().isUnauthorized());
        login("irene", "newSecret456").andExpect(status().isOk());
    }

    @Test
    @DisplayName("原密码错误返回 400，密码保持不变")
    void wrongOldPasswordReturnsBadRequest() throws Exception {
        String token = registerAndLogin("jack");

        mockMvc.perform(put("/api/users/me/password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"oldPassword":"wrong-password","newPassword":"newSecret456"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("原密码不正确"));

        login("jack", PASSWORD).andExpect(status().isOk());
    }

    @Test
    @DisplayName("新旧密码相同返回 400")
    void samePasswordReturnsBadRequest() throws Exception {
        String token = registerAndLogin("kate");

        mockMvc.perform(put("/api/users/me/password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"oldPassword":"%s","newPassword":"%s"}
                                """.formatted(PASSWORD, PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("新密码不能与原密码相同"));
    }

    @Test
    @DisplayName("新密码长度不合法返回 400")
    void shortNewPasswordReturnsBadRequest() throws Exception {
        String token = registerAndLogin("luke");

        mockMvc.perform(put("/api/users/me/password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"oldPassword":"%s","newPassword":"123"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("密码长度需为 8-32 个字符")));
    }

    @Test
    @DisplayName("不带 token 修改密码返回 401")
    void changePasswordWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(put("/api/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"oldPassword":"%s","newPassword":"newSecret456"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    private ResultActions login(String username, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"%s","password":"%s"}
                        """.formatted(username, password)));
    }

    /** 注册并返回可直接使用的 token */
    private String registerAndLogin(String username) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, PASSWORD)))
                .andExpect(status().isOk());

        MvcResult result = login(username, PASSWORD)
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.data.token");
    }

    private User findByUsername(String username) {
        return userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
    }
}
