package com.xingtu.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xingtu.workshop.common.BusinessException;
import com.xingtu.workshop.dto.ChangePasswordRequest;
import com.xingtu.workshop.dto.LoginRequest;
import com.xingtu.workshop.dto.LoginResponse;
import com.xingtu.workshop.entity.LoginLog;
import com.xingtu.workshop.entity.Worker;
import com.xingtu.workshop.mapper.LoginLogMapper;
import com.xingtu.workshop.mapper.WorkerMapper;
import com.xingtu.workshop.security.JwtUtil;
import com.xingtu.workshop.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final WorkerMapper workerMapper;
    private final LoginLogMapper loginLogMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginAttemptService loginAttemptService;

    public LoginResponse login(LoginRequest req, HttpServletRequest request) {
        String workNo = req.getWorkNo() == null ? "" : req.getWorkNo().trim();
        String ip = resolveIp(request);

        loginAttemptService.checkNotLocked(workNo, ip);

        Worker worker = workerMapper.selectOne(new LambdaQueryWrapper<Worker>().eq(Worker::getWorkNo, workNo));
        boolean passwordOk = worker != null && passwordEncoder.matches(req.getPassword(), worker.getPassword());
        if (!passwordOk) {
            // onFailure 会抛出带剩余次数/锁定提示的异常
            loginAttemptService.onFailure(workNo, ip);
        }
        if (worker.getStatus() == null || worker.getStatus() != 1) {
            throw new BusinessException(403, "账号已停用，请联系管理员");
        }

        loginAttemptService.onSuccess(workNo, ip);

        boolean isAdmin = worker.getIsAdmin() != null && worker.getIsAdmin() == 1;
        String token = jwtUtil.generateToken(worker.getId(), worker.getWorkNo(), worker.getName(), isAdmin);

        LoginLog log = new LoginLog();
        log.setWorkerId(worker.getId());
        log.setIp(ip);
        log.setUserAgent(request.getHeader("User-Agent"));
        loginLogMapper.insert(log);

        return LoginResponse.builder()
                .token(token)
                .workerId(worker.getId())
                .workNo(worker.getWorkNo())
                .name(worker.getName())
                .isAdmin(isAdmin)
                .firstLogin(worker.getFirstLogin() != null && worker.getFirstLogin() == 1)
                .build();
    }

    public void changePassword(ChangePasswordRequest req) {
        Worker worker = workerMapper.selectById(SecurityUtils.currentWorkerId());
        if (worker == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(req.getOldPassword(), worker.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        if (!StringUtils.hasText(req.getNewPassword()) || req.getNewPassword().length() < 6) {
            throw new BusinessException("新密码至少6位");
        }
        worker.setPassword(passwordEncoder.encode(req.getNewPassword()));
        worker.setFirstLogin(0);
        workerMapper.updateById(worker);
    }

    private String resolveIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
