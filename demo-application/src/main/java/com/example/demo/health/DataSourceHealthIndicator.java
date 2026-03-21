package com.example.demo.health;

import com.example.multitenancy.autoconfigure.MultiTenancyProperties;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.CompositeHealthContributor;
import org.springframework.boot.actuate.health.HealthContributor;
import org.springframework.boot.actuate.health.NamedContributor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import com.example.multitenancy.context.TenantContext;

import javax.sql.DataSource;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

@Component("datasources")
public class DataSourceHealthIndicator implements CompositeHealthContributor {

    private final Map<String, HealthIndicator> contributors = new LinkedHashMap<>();

    public DataSourceHealthIndicator(DataSource dataSource, MultiTenancyProperties properties) {
        for (MultiTenancyProperties.TenantProperties tenant : properties.getTenants()) {
            this.contributors.put(tenant.getId(), () -> {
                try {
                    TenantContext.setCurrentTenant(tenant.getId());
                    JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
                    jdbcTemplate.execute("SELECT 1");
                    return Health.up().withDetail("database", tenant.getUrl()).build();
                } catch (Exception e) {
                    return Health.down().withDetail("database", tenant.getUrl()).withException(e).build();
                } finally {
                    TenantContext.clear();
                }
            });
        }
    }

    @Override
    public HealthContributor getContributor(String name) {
        return contributors.get(name);
    }

    @Override
    public Iterator<NamedContributor<HealthContributor>> iterator() {
        return contributors.entrySet().stream()
                .map(entry -> NamedContributor.of(entry.getKey(), (HealthContributor) entry.getValue()))
                .iterator();
    }
}
