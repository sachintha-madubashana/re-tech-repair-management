package io.github.sachintha_madubashana.retech.retechrepairmanagement.database;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.*;
import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class HibernateSessionFactory {

    private static SessionFactory sessionFactory;

    private HibernateSessionFactory() {
    }

    public static synchronized SessionFactory getSessionFactory() throws HibernateException {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            try {
                createSessionFactory();
            } catch (IOException exception) {
                throw new HibernateException("Failed to load Hibernate configuration.", exception);
            }
        }

        return sessionFactory;
    }

    private static void createSessionFactory() throws IOException, HibernateException {
        Configuration configuration = getConfiguration();

        configuration.addAnnotatedClass(UserEntity.class);
        configuration.addAnnotatedClass(CustomerEntity.class);
        configuration.addAnnotatedClass(DeviceTypeEntity.class);
        configuration.addAnnotatedClass(RepairRecordEntity.class);
        configuration.addAnnotatedClass(TechnicianEntity.class);
        configuration.addAnnotatedClass(RepairStatusEntity.class);
        configuration.addAnnotatedClass(InvoiceEntity.class);
        configuration.addAnnotatedClass(PaymentMethodEntity.class);
        configuration.addAnnotatedClass(SparePartCategoryEntity.class);
        configuration.addAnnotatedClass(SparePartEntity.class);
        configuration.addAnnotatedClass(SparePartAllocationEntity.class);

        sessionFactory = configuration.buildSessionFactory();
    }

    private static Configuration getConfiguration() throws IOException {
        Properties prop = new Properties();
        try (InputStream input = new FileInputStream(".env")) {
            prop.load(input);
        }

        String database = prop.getProperty("db.database", "re_tech");
        String username = prop.getProperty("db.username", "root");
        String password = prop.getProperty("db.password", "");
        String port = prop.getProperty("db.port", "3306");

        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.url", "jdbc:mysql://localhost:" + port + "/" + database);
        configuration.setProperty("hibernate.connection.username", username);
        configuration.setProperty("hibernate.connection.password", password);
        configuration.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
        configuration.setProperty("hibernate.show_sql", "false");
        configuration.setProperty("hibernate.hbm2ddl.auto", prop.getProperty("hibernate.ddl-auto", "validate"));
        return configuration;
    }

    public static synchronized void closeSessionFactory() throws HibernateException {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}
