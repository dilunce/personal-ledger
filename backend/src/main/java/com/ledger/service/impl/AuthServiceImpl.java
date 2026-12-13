package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.auth.CurrentUser;
import com.ledger.auth.JwtUtil;
import com.ledger.auth.LoginUser;
import com.ledger.common.BizException;
import com.ledger.common.ResultCode;
import com.ledger.dto.LoginDTO;
import com.ledger.dto.RegisterDTO;
import com.ledger.entity.SysUser;
import com.ledger.mapper.SysUserMapper;
import com.ledger.service.AuthService;
import com.ledger.vo.LoginVO;
import com.ledger.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            log.warn("登录失败: username={}", dto.getUsername());
            throw new BizException(ResultCode.UNAUTHORIZED, "账号或密码错误");
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(),
                "USER", user.getNickname());
        String token = jwtUtil.generate(loginUser);
        log.info("登录成功: userId={}", user.getId());
        return LoginVO.of(token, jwtUtil.getExpireSeconds(),
                new UserVO(user.getId(), user.getUsername(), user.getNickname()));
    }

    @Override
    public UserVO register(RegisterDTO dto) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (exists != null && exists > 0) {
            throw new BizException(ResultCode.CONFLICT, "账号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        userMapper.insert(user);
        return new UserVO(user.getId(), user.getUsername(), user.getNickname());
    }

    @Override
    public UserVO currentUser() {
        SysUser user = userMapper.selectById(CurrentUser.requireUserId());
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return new UserVO(user.getId(), user.getUsername(), user.getNickname());
    }
}
