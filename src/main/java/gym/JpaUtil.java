package gym;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.Configuration;

public class JpaUtil {

    private static HikariDataSource dataSource;
    private static EntityManagerFactory factory;

    public static EntityManagerFactory getFactory() {

        if (factory == null) {

            HikariConfig hikariConfig = new HikariConfig();

            hikariConfig.setJdbcUrl("jdbc:mysql://localhost:3306/gymdb");
            hikariConfig.setUsername("root");
            hikariConfig.setPassword(System.getenv("MYSQL_PASSWORD"));
            hikariConfig.setMaximumPoolSize(5);

            dataSource = new HikariDataSource(hikariConfig);

            Configuration config = new Configuration();

            config.addAnnotatedClass(Instructor.class);
            config.addAnnotatedClass(WorkoutClass.class);
            config.addAnnotatedClass(Member.class);

            config.getProperties().put(
                    "hibernate.connection.datasource", dataSource
            );

            config.setProperty("hibernate.show_sql", "true");
            config.setProperty("hibernate.hbm2ddl.auto", "validate");

            factory = config.buildSessionFactory();
        }

        return factory;
    }

    public static void close() {

        try {
            if (factory != null) {
                factory.close();
            }
        } finally {
            if (dataSource != null) {
                dataSource.close();
            }
        }
    }
}
