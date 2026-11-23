package com.xingtu.workshop.security;

import com.xingtu.workshop.common.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {
    }

    public static LoginUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser user)) {
            throw new BusinessException(401, "未登录");
        }
        return user;
    }

    public static Integer currentWorkerId() {
        return currentUser().getWorkerId();
    }

    public static boolean isAdmin() {
        return currentUser().isAdmin();
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new BusinessException(403, "需要管理员权限");
        }
    }
}
