package com.mycompany.mongoverano2026.utiles;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.CqlSessionBuilder;
import java.net.InetSocketAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Conexion_Cassandra {

    private static final Logger logger = LoggerFactory.getLogger(Conexion_Cassandra.class);
    private CqlSession session;

    public boolean crearConexion() {
        try {
            CqlSessionBuilder builder = CqlSession.builder();
            builder.addContactPoint(new InetSocketAddress("127.0.0.1", 9042));
            builder.withLocalDatacenter("datacenter1");
            builder.withKeyspace("personas_db");

            this.session = builder.build();

            logger.info("Conexion a Cassandra establecida correctamente");
            return true;
        } catch (Exception e) {
            logger.error("Error conectando a Cassandra: " + e.getMessage());
            return false;
        }
    }

    public CqlSession getSession() {
        return session;
    }

    public void cerrarConexion() {
        if (this.session != null) {
            this.session.close();
            logger.info("Conexion a Cassandra cerrada");
        }
    }
}
