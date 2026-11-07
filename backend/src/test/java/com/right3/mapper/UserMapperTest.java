package com.right3.mapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.right3.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 用户数据访问层测试。
 * <p>用 local profile 的内嵌 H2，启动时自动执行 {@code db/schema-h2.sql} 建表；
 * 每个用例在事务里执行并回滚，不会互相影响。
 */
@SpringBootTest
@ActiveProfiles("local")
@Transactional
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    @DisplayName("插入用户返回自增主键，并能按用户名查回")
    void insertAssignsIdAndCanBeReadBack() {
        User user = newUser("alice");

        assertThat(userMapper.insert(user)).isEqualTo(1);
        assertThat(user.getId()).isNotNull();

        User found = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, "alice"));

        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(user.getId());
        assertThat(found.getNickname()).isEqualTo("Alice");
        assertThat(found.getStatus()).isEqualTo(User.STATUS_ENABLED);
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("按主键更新昵称和状态，删除后查不到")
    void updateAndDeleteById() {
        User user = newUser("bob");
        userMapper.insert(user);

        User update = new User();
        update.setId(user.getId());
        update.setNickname("Bobby");
        update.setStatus(User.STATUS_DISABLED);
        assertThat(userMapper.updateById(update)).isEqualTo(1);

        User updated = userMapper.selectById(user.getId());
        assertThat(updated.getNickname()).isEqualTo("Bobby");
        assertThat(updated.getStatus()).isEqualTo(User.STATUS_DISABLED);

        assertThat(userMapper.deleteById(user.getId())).isEqualTo(1);
        assertThat(userMapper.selectById(user.getId())).isNull();
    }

    @Test
    @DisplayName("用户名唯一约束生效，重复插入抛出数据完整性异常")
    void duplicateUsernameViolatesUniqueConstraint() {
        userMapper.insert(newUser("carol"));

        assertThatThrownBy(() -> userMapper.insert(newUser("carol")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private User newUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash("$2a$10$example-hash-placeholder");
        user.setNickname(Character.toUpperCase(username.charAt(0)) + username.substring(1));
        user.setStatus(User.STATUS_ENABLED);
        return user;
    }
}
