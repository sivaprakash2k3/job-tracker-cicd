package com.siva.tracker;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Configuration
@Profile("postgres")
public class PostgresConfig {

    @Bean(destroyMethod = "close")
    public HikariDataSource dataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(required("DB_URL"));
        config.setUsername(required("DB_USER"));
        config.setPassword(required("DB_PASSWORD"));
        config.setMaximumPoolSize(5);
        config.setConnectionTimeout(5000);
        // Start even if the database is not up yet; connections are made on demand.
        config.setInitializationFailTimeout(-1);
        return new HikariDataSource(config);
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment variable: " + name);
        }
        return value;
    }
}