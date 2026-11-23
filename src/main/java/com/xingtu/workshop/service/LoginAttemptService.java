package com.xingtu.workshop.service;

import com.xingtu.workshop.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败次数限制（按工号+IP），防止暴力破解。
 */
@Service
public class LoginAttemptService {

    @Value("${login.max-attempts:5}")
    private int maxAttempts;

    @Value("${login.lock-minutes:15}")
    private int lockMinutes;

    private final Map<String, Attempt> store = new ConcurrentHashMap<>();

    public void checkNotLocked(String workNo, String ip) {
        Attempt attempt = store.get(key(workNo, ip));
        if (attempt == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (attempt.lockedUntil > now) {
            long remainMin = Math.max(1, (attempt.lockedUntil - now + 59_999) / 60_000);
            throw new BusinessException(429, "登录失败次数过多，账号已锁定，请 " + remainMin + " 分钟后再试");
        }
        // 锁定期已过，重置
        if (attempt.lockedUntil > 0) {
            store.remove(key(workNo, ip));
        }
    }

    public void onSuccess(String workNo, String ip) {
        store.remove(key(workNo, ip));
    }

    public void onFailure(String workNo, String ip) {
        String k = key(workNo, ip);
        Attempt attempt = store.compute(k, (key, old) -> {
            long now = System.currentTimeMillis();
            if (old == null || (old.lockedUntil > 0 && old.lockedUntil <= now)) {
                return new Attempt(1, 0);
            }
            int fail = old.failCount + 1;
            long lockedUntil = 0;
            if (fail >= maxAttempts) {
                lockedUntil = now + lockMinutes * 60_000L;
            }
            return new Attempt(fail, lockedUntil);
        });

        if (attempt.lockedUntil > System.currentTimeMillis()) {
            throw new BusinessException(429,
                    "登录失败次数过多，账号已锁定 " + lockMinutes + " 分钟，请稍后再试");
        }
        int remain = Math.max(0, maxAttempts - attempt.failCount);
        throw new BusinessException(400,
                "工号或密码错误，还可尝试 " + remain + " 次（共 " + maxAttempts + " 次）");
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    private String key(String workNo, String ip) {
        return (workNo == null ? "" : workNo.trim().toLowerCase()) + "|" + (ip == null ? "" : ip);
    }

    private static class Attempt {
        final int failCount;
        final long lockedUntil;

        Attempt(int failCount, long lockedUntil) {
            this.failCount = failCount;
            this.lockedUntil = lockedUntil;
        }
    }
}
