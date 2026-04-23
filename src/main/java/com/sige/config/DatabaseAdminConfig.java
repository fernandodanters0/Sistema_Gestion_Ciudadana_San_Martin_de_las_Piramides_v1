package com.sige.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.flyway.FlywayDataSource;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

@Configuration
public class DatabaseAdminConfig {

    @Value("${db.admin.username}")
    private String adminUsername;
    
    @Value("${db.admin.password}")
    private String adminPassword;
    
    @Value("${db.admin.host:localhost}")
    private String adminHost;
    
    @Value("${db.database.name:sige_gestion_ciudadana}")
    private String databaseName;

    // Este DataSource NO debe ser el principal
    @Bean(name = "adminDataSource")
    public DataSource adminDataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setUrl(String.format("jdbc:mysql://%s:3306/%s?useUnicode=true&characterEncoding=UTF-8", 
                           adminHost, databaseName));
        dataSource.setUsername(adminUsername);
        dataSource.setPassword(adminPassword);
        return dataSource;
    }

    @Bean(name = "adminJdbcTemplate")
    public JdbcTemplate adminJdbcTemplate() {
        return new JdbcTemplate(adminDataSource());
    }
}