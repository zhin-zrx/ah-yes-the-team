package com.right3.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.right3.common.BusinessException;
import com.right3.common.ResultCode;
import com.right3.dto.RegisterRequest;
import com.right3.entity.User;
import com.right3.mapper.UserMapper;
import com.right3.vo.UserVO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户相关业务。
 * <p>注册流程：先查重给出友好提示，再写库；两个请求同时通过查重时，
 * 由数据库唯一索引兜底，转成同样的业务异常。
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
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
}
