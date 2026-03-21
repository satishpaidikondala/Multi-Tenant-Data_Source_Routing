package com.example.multitenancy.web;

import com.example.multitenancy.context.TenantContext;
import com.example.multitenancy.autoconfigure.MultiTenancyProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class TenantInterceptor implements HandlerInterceptor {

    private final MultiTenancyProperties properties;

    public TenantInterceptor(MultiTenancyProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String tenantId = request.getHeader("X-Tenant-ID");

        if (tenantId == null || tenantId.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Bad Request\", \"message\": \"X-Tenant-ID header is missing\"}");
            return false;
        }

        boolean tenantExists = properties.getTenants().stream()
                .anyMatch(tenant -> tenant.getId().equals(tenantId));

        if (!tenantExists) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Not Found\", \"message\": \"Tenant not found: " + tenantId + "\"}");
            return false;
        }

        TenantContext.setCurrentTenant(tenantId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        TenantContext.clear();
    }
}
