package com.example.chefmasterdb.database;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;

public class ConnectionBD {
    private static final Logger log = LoggerFactory.getLogger(ConnectionBD.class);
    private static final String CONFIG_FILE = "/connection.xml"; // en resources
    private static volatile Connection connection;
    private static ConnectionProperties props;

    private ConnectionBD() {}

    private static ConnectionProperties loadConfig() {
        if (props != null) return props;
        try (InputStream is = ConnectionBD.class.getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new IllegalStateException("No se encontró " + CONFIG_FILE + " en resources");
            }
            JAXBContext jaxbContext = JAXBContext.newInstance(ConnectionProperties.class);
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
            props = (ConnectionProperties) unmarshaller.unmarshal(is);
            log.info("Configuración de BD cargada: {}", props);
            return props;
        } catch (JAXBException e) {
            throw new RuntimeException("Error parseando " + CONFIG_FILE, e);
        } catch (Exception e) {
            throw new RuntimeException("Error leyendo " + CONFIG_FILE, e);
        }
    }

    public static synchronized Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                props = loadConfig(); // carga si no está cargado
                // Opcional: cargar driver explícitamente si lo necesitas (no obligatorio desde JDBC4)
                // Class.forName("org.mariadb.jdbc.Driver");

                log.info("Conectando a DB: profile={} url={}", props.getProfile(), props.getUrl());
                connection = DriverManager.getConnection(props.getUrl(), props.getUser(), props.getPassword());
                // Ajustes por defecto
                connection.setAutoCommit(true);
                log.info("Conexión establecida correctamente.");
            }
            return connection;
        } catch (SQLException e) {
            log.error("No se pudo obtener la conexión a BD: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Cierra la conexión (útil al apagar la aplicación)
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    log.info("Conexión cerrada.");
                }
            } catch (SQLException e) {
                log.warn("Error cerrando la conexión: {}", e.getMessage());
            } finally {
                connection = null;
            }
        }
    }
}