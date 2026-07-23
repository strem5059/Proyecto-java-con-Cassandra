package bean;

import com.mycompany.mongoverano2026.utiles.Conexion_Cassandra;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class CassandraBean {

    private static final Logger logger = LoggerFactory.getLogger(CassandraBean.class);
    private Conexion_Cassandra conexion;

    public CassandraBean() {
        conexion = new Conexion_Cassandra();
    }

    @PostConstruct
    public void iniciar() {
        logger.info("Iniciando conexion a Cassandra");
        if (!conexion.crearConexion()) {
            logger.error("Error al iniciar la conexion con Cassandra");
            this.conexion = null;
            return;
        }
        logger.info("Conexion con Cassandra establecida correctamente");
    }

    @PreDestroy
    public void finalizar() {
        if (conexion != null) {
            logger.info("Liberando la conexion de Cassandra");
            conexion.cerrarConexion();
        }
    }

    public Conexion_Cassandra getConexion() {
        return conexion;
    }

    public void setConexion(Conexion_Cassandra conexion) {
        this.conexion = conexion;
    }
}
