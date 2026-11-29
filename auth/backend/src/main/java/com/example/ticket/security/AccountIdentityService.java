package com.example.ticket.security;

import com.example.ticket.auth.model.UserAccount;
import java.util.Set;
import org.springframework.stereotype.Service;

/** 把数据库账号转换为当前用户身份；账号停用（status=0）或角色非法时返回 null。 */
@Service
public class AccountIdentityService {

    public AuthenticatedUser activeIdentity(UserAccount account) {
        if (account == null || account.status() == null || account.status() != 1) {
            return null;
        }
        UserRole role;
        try {
            role = UserRole.valueOf(account.role());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return null;
        }
        return new AuthenticatedUser(account.id(), account.username(), Set.of(role));
    }
}
