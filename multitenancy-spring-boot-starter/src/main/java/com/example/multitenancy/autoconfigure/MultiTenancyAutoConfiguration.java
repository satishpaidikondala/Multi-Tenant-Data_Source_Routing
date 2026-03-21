package com.example.multitenancy.autoconfigure;

import com.example.multitenancy.datasource.TenantAwareRoutingDataSource;
import com.example.multitenancy.web.TenantInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(MultiTenancyProperties.class)
@ConditionalOnProperty(prefix = "multitenancy", name = "enabled", havingValue = "true")
public class MultiTenancyAutoConfiguration implements WebMvcConfigurer {

    private final MultiTenancyProperties properties;

    public MultiTenancyAutoConfiguration(MultiTenancyProperties properties) {
        this.properties = properties;
    }

    @Bean
    public DataSource dataSource() {
        Map<Object, Object> resolvedDataSources = new LinkedHashMap<>();

        for (MultiTenancyProperties.TenantProperties tenant : properties.getTenants()) {
            DataSource dataSource = DataSourceBuilder.create()
                    .url(tenant.getUrl())
                    .username(tenant.getUsername())
                    .password(tenant.getPassword())
                    .driverClassName("org.postgresql.Driver")
                    .build();
            resolvedDataSources.put(tenant.getId(), dataSource);
        }

        TenantAwareRoutingDataSource routingDataSource = new TenantAwareRoutingDataSource();
        routingDataSource.setTargetDataSources(resolvedDataSources);
        
        // Use the first tenant as default if needed, or don't set default to force header
        if (!properties.getTenants().isEmpty()) {
            routingDataSource.setDefaultTargetDataSource(resolvedDataSources.values().iterator().next());
        }

        routingDataSource.afterPropertiesSet();
        return routingDataSource;
    }

    @Bean
    public TenantInterceptor tenantInterceptor() {
        return new TenantInterceptor(properties);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tenantInterceptor());
    }
}
