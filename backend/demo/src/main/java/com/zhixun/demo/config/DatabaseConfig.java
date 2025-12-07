package com.zhixun.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
public class DatabaseConfig {

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.datasource.driver-class-name}")
    private String driver;

    // 连接池配置参数
    @Value("${spring.datasource.hikari.pool-name:Campus_Found}")
    private String poolName;

    @Value("${spring.datasource.hikari.maximum-pool-size:10}")
    private int maximumPoolSize;

    @Value("${spring.datasource.hikari.minimum-idle:5}")
    private int minimumIdle;

    @Value("${spring.datasource.hikari.connection-timeout:30000}")
    private long connectionTimeout;

    @Value("${spring.datasource.hikari.idle-timeout:600000}")
    private long idleTimeout;

    @Value("${spring.datasource.hikari.max-lifetime:1800000}")
    private long maxLifetime;

    @Value("${spring.datasource.hikari.leak-detection-threshold:60000}")
    private long leakDetectionThreshold;

    @Value("${spring.datasource.hikari.validation-timeout:5000}")
    private long validationTimeout;

    @Bean
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();

        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName(driver);

        // 连接池配置 - 从配置文件读取
        dataSource.setPoolName(poolName);
        dataSource.setMaximumPoolSize(maximumPoolSize);
        dataSource.setMinimumIdle(minimumIdle);
        dataSource.setConnectionTimeout(connectionTimeout);
        dataSource.setIdleTimeout(idleTimeout);
        dataSource.setMaxLifetime(maxLifetime);
        dataSource.setConnectionTestQuery("SELECT 1");
        dataSource.setLeakDetectionThreshold(leakDetectionThreshold);
        dataSource.setValidationTimeout(validationTimeout);

        return dataSource;
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.setFetchSize(100);
        jdbcTemplate.setQueryTimeout(10);
        return jdbcTemplate;
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    // 改用JPA
    // @Component
    public static class DatabaseInitializer {
        // @Autowired
        JdbcTemplate jdbcTemplate;

        // @PostConstruct
        public void init() {
            try {
                // createUsersTable();
                // createItemsTable();
                // createLostRecordTable();
                // createMatchTable();

            } catch (Exception e) {
                System.err.println(e.getMessage());
                e.printStackTrace();
            }
        }

        private void createUsersTable() {
            jdbcTemplate.update("CREATE TABLE IF NOT EXISTS Users ("
                    + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "phoneNumber VARCHAR(20) NOT NULL UNIQUE, "
                    + "otherContact VARCHAR(100),"
                    + "password VARCHAR(100) NOT NULL, "
                    + "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                    + ")");
        }

        private void createItemsTable() {
            jdbcTemplate.update("CREATE TABLE IF NOT EXISTS Items ("
                    + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                    + "finderUserId BIGINT NOT NULL, "
                    + "itemName VARCHAR(200) NOT NULL, "
                    + "description TEXT, "
                    + "category VARCHAR(100), "
                    + "foundLocation VARCHAR(300) NOT NULL, "
                    + "foundTime TIMESTAMP NOT NULL, "
                    + "imageUrl VARCHAR(500), "
                    + "storageLocation VARCHAR(300), "
                    + "status VARCHAR(50) DEFAULT 'FOUND', "
                    + "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (finderUserId) REFERENCES Users(id)"
                    + ")");
        }

        private void createLostRecordTable() {
            jdbcTemplate.update("CREATE TABLE IF NOT EXISTS LostRecords ("
                    + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                    + "ownerUserId BIGINT NOT NULL, "
                    + "itemName VARCHAR(200) NOT NULL, "
                    + "description TEXT, "
                    + "category VARCHAR(100), "
                    + "lostLocation VARCHAR(300) NOT NULL, "
                    + "lostTime TIMESTAMP NOT NULL, "
                    + "imageUrl VARCHAR(500), "
                    + "contactPhone VARCHAR(20), "
                    + "reward DECIMAL(10,2), "
                    + "status VARCHAR(50) DEFAULT 'LOST', "
                    + "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (ownerUserId) REFERENCES Users(id)"
                    + ")");
        }

        private void createMatchTable() {
            jdbcTemplate.update("CREATE TABLE IF NOT EXISTS Matches ("
                    + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                    + "lostRecordId BIGINT NOT NULL, "
                    + "foundItemId BIGINT NOT NULL, "
                    + "matchScore DECIMAL(5,2) NOT NULL, "
                    + "matchReason TEXT, "
                    + "status VARCHAR(50) DEFAULT 'PENDING', "
                    + "matchedByUserId BIGINT, "
                    + "confirmedAt TIMESTAMP, "
                    + "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (lostRecordId) REFERENCES LostRecords(id), "
                    + "FOREIGN KEY (foundItemId) REFERENCES Items(id), "
                    + "FOREIGN KEY (matchedByUserId) REFERENCES Users(id), "
                    + "UNIQUE (lostRecordId, foundItemId)"
                    + ")");
        }
    }
}