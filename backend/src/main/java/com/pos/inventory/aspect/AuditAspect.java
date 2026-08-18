package com.pos.inventory.aspect;

import com.pos.inventory.annotation.LogActivity;
import com.pos.inventory.model.AuditLog;
import com.pos.inventory.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Aspect
@Component
@EnableAsync
public class AuditAspect {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Async
    @AfterReturning(pointcut = "@annotation(logActivity)", returning = "result")
    public void logActivityAfter(JoinPoint joinPoint, LogActivity logActivity, Object result) {
        AuditLog auditLog = new AuditLog();
        
        // 1. Extract action and entityName from annotation
        auditLog.setAction(logActivity.action());
        auditLog.setEntityName(logActivity.entityName());
        
        // 2. Attempt to extract ID if the returned object is an entity with a getId() or getSku() method
        String entityId = extractEntityId(result);
        auditLog.setEntityId(entityId);
        
        // 3. Extract Username from Security Context
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            auditLog.setUsername(auth.getName());
        } else {
            auditLog.setUsername("SYSTEM");
        }
        
        // 4. Extract IP Address from HttpServletRequest
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            auditLog.setIpAddress(getClientIp(request));
        } else {
            auditLog.setIpAddress("UNKNOWN");
        }
        
        auditLog.setTimestamp(LocalDateTime.now());
        
        // Save asynchronously
        auditLogRepository.save(auditLog);
    }

    private String getClientIp(HttpServletRequest request) {
        String remoteAddr = "";
        if (request != null) {
            remoteAddr = request.getHeader("X-FORWARDED-FOR");
            if (remoteAddr == null || "".equals(remoteAddr)) {
                remoteAddr = request.getRemoteAddr();
            }
        }
        return remoteAddr;
    }

    private String extractEntityId(Object result) {
        if (result == null) return null;
        try {
            // Very basic reflection approach to extract ID if present.
            // In a real scenario, consider implementing an interface like Identifiable<T> across all entities.
            var method = result.getClass().getMethod("getId");
            Object id = method.invoke(result);
            return id != null ? id.toString() : null;
        } catch (Exception e) {
            return null; // The object might not have a getId() method, which is fine
        }
    }
}
