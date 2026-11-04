package com.right3.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.right3.common.BusinessException;
import com.right3.common.ResultCode;
import com.right3.dto.LoginRequest;
import com.right3.dto.RegisterRequest;
import com.right3.entity.User;
import com.right3.mapper.UserMapper;
import com.right3.security.JwtService;
import com.right3.vo.LoginVO;
import com.right3.vo.UserVO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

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
        User user = userMapper.selectById(userId);
        if (user == null) {
            // token 本身有效但用户已不存在，等价于登录状态失效，让前端重新登录
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录状态已失效，请重新登录");
        }
        if (user.getStatus() != User.STATUS_ENABLED) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用，请联系管理员");
        }
        return UserVO.from(user);
    }
}
