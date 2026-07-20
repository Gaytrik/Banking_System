package com.los.dao;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Looks up the container-managed, connection-pooled DataSource via JNDI.
 *
 * The actual pool (min/max connections, idle timeout, validation query, etc.)
 * is configured once per application server:
 *   - Tomcat   -> META-INF/context.xml    (resource name: jdbc/LosDB)
 *   - JBoss    -> standalone.xml / CLI    (resource name: java:/LosDS)
 *   - WebLogic -> Admin Console JDBC Data Source (JNDI name: jdbc/LosDB)
 *
 * This class never opens a raw DriverManager connection in production code —
 * that would defeat the purpose of pooling. A DriverManager fallback is
 * provided ONLY for local unit testing outside a container.
 */
public class DBConnectionUtil {

    private static final Logger LOGGER = Logger.getLogger(DBConnectionUtil.class.getName());
    private static final String JNDI_NAME = "java:comp/env/jdbc/LosDB";

    private static DataSource dataSource;

    static {
        try {
            Context initContext = new InitialContext();
            dataSource = (DataSource) initContext.lookup(JNDI_NAME);
            LOGGER.info("DataSource obtained from JNDI: " + JNDI_NAME);
        } catch (NamingException e) {
            LOGGER.log(Level.WARNING,
                    "Could not find JNDI DataSource '" + JNDI_NAME + "'. " +
                    "Falling back to direct JDBC (dev/test mode only).", e);
        }
    }

    private DBConnectionUtil() {
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        }
        // Fallback for local testing without an app server (NOT for production use)
        return DevConnectionFallback.getRawConnection();
    }

    public static void closeQuietly(AutoCloseable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Error closing resource", e);
            }
        }
    }
}
