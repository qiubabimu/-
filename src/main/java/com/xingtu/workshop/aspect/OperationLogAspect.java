package com.xingtu.workshop.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xingtu.workshop.entity.OperationLog;
import com.xingtu.workshop.mapper.OperationLogMapper;
import com.xingtu.workshop.security.LoginUser;
import com.xingtu.workshop.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;

    @Pointcut("execution(* com.xingtu.workshop.controller..*(..)) && " +
            "(@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping))")
    public void writeOps() {
    }

    @AfterReturning("writeOps()")
    public void after(JoinPoint jp) {
        try {
            LoginUser user = SecurityUtils.currentUser();
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            if (request.getRequestURI().contains("/login")) {
                return;
            }
            OperationLog op = new OperationLog();
            op.setOperatorId(user.getWorkerId());
            op.setOperatorName(user.getName());
            op.setActionType(request.getMethod() + " " + request.getRequestURI());
            try {
                op.setDetail(objectMapper.writeValueAsString(jp.getArgs()));
            } catch (Exception e) {
                op.setDetail("[]");
            }
            op.setIp(request.getRemoteAddr());
            operationLogMapper.insert(op);
        } catch (Exception e) {
            log.debug("操作日志记录跳过: {}", e.getMessage());
        }
    }
}
