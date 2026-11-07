package com.right3.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.right3.common.BusinessException;
import com.right3.common.ResultCode;
import com.right3.dto.ChangePasswordRequest;
import com.right3.dto.LoginRequest;
import com.right3.dto.RegisterRequest;
import com.right3.dto.UpdateProfileRequest;
import com.right3.entity.User;
import com.right3.mapper.UserMapper;
import com.right3.security.JwtService;
import com.right3.vo.LoginVO;
import com.right3.vo.UserVO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 用户相关业务。
 * <p>注册流程：先查重给出友好提示，再写库；两个请求同时通过查重时，
 * 由数据库唯一索引兜底，转成同样的业务异常。
 * <p>登录流程：用户名不存在与密码错误返回同样的提示，避免被用来枚举账号；
 * 凭据正确后再检查账号状态，禁用账号同样不签发 token。
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * 注册新用户，返回不含密码的用户信息。
     *
     * @throws BusinessException 用户名已被注册（409）
     */
    public UserVO register(RegisterRequest request) {
        String username = request.username();

        Long existing = userMapper.selectCount(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
        if (existing > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "用户名已被注册");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setNickname(StringUtils.hasText(request.nickname()) ? request.nickname() : username);
        user.setStatus(User.STATUS_ENABLED);

        try {
            userMapper.insert(user);
        } catch (DataIntegrityViolationException e) {
            // 并发注册时两个请求可能同时通过上面的查重，唯一索引是最后一道防线
            throw new BusinessException(ResultCode.CONFLICT, "用户名已被注册");
        }

        // created_at / updated_at 由数据库默认值写入，重新查一次才能把创建时间返回给前端
        return UserVO.from(userMapper.selectById(user.getId()));
    }

    /**
     * 校验用户名密码，签发 JWT。
     *
     * @throws BusinessException 用户名不存在或密码错误（401）、账号被禁用（403）
     */
    public LoginVO login(LoginRequest request) {
        User user = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, request.username()));

        // 用户不存在和密码错误合并成同一种提示，避免调用方据此判断账号是否存在
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        // 凭据校验通过后再拦禁用账号，不给猜密码的人泄露账号状态
        if (user.getStatus() != User.STATUS_ENABLED) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用，请联系管理员");
        }

        String token = jwtService.issue(user);
        return LoginVO.of(token, jwtService.expiresInSeconds(), UserVO.from(user));
    }

    /**
     * 按 token 里的用户 id 取当前用户。
     * <p>签发 token 后用户可能被删除或禁用，所以每次请求都要回库确认一次状态。
     *
     * @throws BusinessException 用户已被删除（401）、账号被禁用（403）
     */
    public UserVO currentUser(Long userId) {
        return UserVO.from(requireEnabledUser(userId));
    }

    /**
     * 更新当前用户的昵称与头像。字段为 {@code null} 表示不修改，头像传空字符串表示清空。
     *
     * @throws BusinessException 没有需要更新的字段（400）、用户已被删除（401）、账号被禁用（403）
     */
    public UserVO updateProfile(Long userId, UpdateProfileRequest request) {
        requireEnabledUser(userId);

        LambdaUpdateWrapper<User> update = Wrappers.<User>lambdaUpdate().eq(User::getId, userId);
        boolean changed = false;

        if (request.nickname() != null) {
            if (!StringUtils.hasText(request.nickname())) {
                throw new BusinessException("昵称不能为空");
            }
            update.set(User::getNickname, request.nickname());
            changed = true;
        }
        if (request.avatarUrl() != null) {
            // 传空字符串表示清空头像，统一存 null，与注册时的空头像保持一致
            update.set(User::getAvatarUrl,
                    StringUtils.hasText(request.avatarUrl()) ? request.avatarUrl() : null);
            changed = true;
        }
        if (!changed) {
            throw new BusinessException("没有需要更新的内容");
        }

        // MyBatis-Plus 默认不更新 null 字段，这里显式 set，同时手动维护 updated_at（H2 没有 ON UPDATE）
        update.set(User::getUpdatedAt, LocalDateTime.now());
        userMapper.update(null, update);

        return UserVO.from(userMapper.selectById(userId));
    }

    /**
     * 修改密码：先校验原密码，再写入新密码的 BCrypt 哈希。
     * <p>JWT 是无状态的，已签发的 token 在有效期内仍然可用，修改密码不会让旧 token 立即失效。
     *
     * @throws BusinessException 原密码不正确、新旧密码相同（400）、用户已被删除（401）、账号被禁用（403）
     */
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = requireEnabledUser(userId);

        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new BusinessException("原密码不正确");
        }
        if (request.newPassword().equals(request.oldPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }

        userMapper.update(null, Wrappers.<User>lambdaUpdate()
                .eq(User::getId, userId)
                .set(User::getPasswordHash, passwordEncoder.encode(request.newPassword()))
                .set(User::getUpdatedAt, LocalDateTime.now()));
    }

    /**
     * 按 id 取可用的用户：不存在视为登录状态失效（401），被禁用返回 403。
     * <p>每次请求都回库确认状态，token 签发后的删除、禁用能立即生效。
     */
    private User requireEnabledUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            // token 本身有效但用户已不存在，等价于登录状态失效，让前端重新登录
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录状态已失效，请重新登录");
        }
        if (user.getStatus() != User.STATUS_ENABLED) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用，请联系管理员");
        }
        return user;
    }
}
