package com.example.ticket.auth.service;

import com.example.ticket.auth.dto.LoginRequest;
import com.example.ticket.auth.dto.RegisterRequest;
import com.example.ticket.auth.mapper.UserAccountMapper;
import com.example.ticket.auth.model.UserAccount;
import com.example.ticket.auth.vo.LoginResponse;
import com.example.ticket.common.exception.ApiException;
import com.example.ticket.config.SecurityConfig;
import com.example.ticket.security.AccountIdentityService;
import com.example.ticket.security.AuthenticatedUser;
import com.example.ticket.security.JwtProperties;
import com.example.ticket.ticket.entity.User;
import com.example.ticket.ticket.mapper.UserMapper;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** E1 注册登录：密码 BCrypt 散列存储，校验通过后签发只含用户 ID 的 JWT。 */
@Service
public class AuthService {

    private final UserAccountMapper accountMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AccountIdentityService identityService;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;
    private final String dummyPasswordHash;

    public AuthService(UserAccountMapper accountMapper, UserMapper userMapper,
            PasswordEncoder passwordEncoder, AccountIdentityService identityService,
            JwtEncoder jwtEncoder, JwtProperties properties) {
        this.accountMapper = accountMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.identityService = identityService;
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
        this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public LoginResponse login(LoginRequest request) {
        UserAccount account = accountMapper.findByUsername(request.username().strip());
        // 账号不存在时同样做一次散列比对，避免通过响应时间判断账号是否存在
        String hash = account == null ? dummyPasswordHash : account.passwordHash();
        // 密码区分大小写，仅容忍首尾误输的空白字符（注册规则本身禁止空格）
        String rawPassword = request.password().strip();
        boolean passwordMatches = rawPassword.getBytes(StandardCharsets.UTF_8).length <= 72
                && passwordEncoder.matches(rawPassword, hash);
        AuthenticatedUser user = passwordMatches ? identityService.activeIdentity(account) : null;
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "账号或密码错误");
        }
        return token(user);
    }

    /** E1 注册：只开放普通用户注册，客服与管理员账号由初始化脚本创建。 */
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        String username = request.username().strip();
        if (accountMapper.findByUsername(username) != null) {
            throw new ApiException(HttpStatus.CONFLICT, "USERNAME_EXISTS", "账号已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password().strip()));
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);
        UserAccount account = accountMapper.findById(user.getUserId());
        AuthenticatedUser identity = identityService.activeIdentity(account);
        if (identity == null) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "REGISTER_FAILED", "注册失败，请稍后重试");
        }
        return token(identity);
    }

    private LoginResponse token(AuthenticatedUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(SecurityConfig.JWT_ISSUER).subject(Long.toString(user.id()))
                .issuedAt(now).expiresAt(now.plusSeconds(properties.expirationSeconds()))
                .id(UUID.randomUUID().toString()).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new LoginResponse(token, "Bearer", properties.expirationSeconds(),
                new LoginResponse.UserInfo(user.id(), user.username(), user.roles()));
    }
}
