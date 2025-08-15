package com.iut.bbms.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import javax.sql.DataSource;

public class DataSourceFactory {
    private static HikariDataSource ds;

    public static DataSource getDataSource() {
        if (ds == null) {
            synchronized (DataSourceFactory.class) {
                if (ds == null) {
                    try (InputStream in = DataSourceFactory.class.getClassLoader().getResourceAsStream("db.properties")) {
                        Properties p = new Properties();
                        if (in != null) p.load(in);
                        HikariConfig cfg = new HikariConfig();
                        cfg.setJdbcUrl(p.getProperty("jdbc.url"));
                        cfg.setUsername(p.getProperty("jdbc.user"));
                        cfg.setPassword(p.getProperty("jdbc.password"));
                        cfg.setMaximumPoolSize(Integer.parseInt(p.getProperty("pool.maximumPoolSize", "5")));
                        cfg.setMinimumIdle(Integer.parseInt(p.getProperty("pool.minimumIdle", "1")));
                        cfg.setPoolName("BBMSPool");
                        ds = new HikariDataSource(cfg);
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to load db.properties", e);
                    }
                }
            }
        }
        return ds;
    }
}
