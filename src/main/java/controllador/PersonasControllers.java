package controllador;

import bean.CassandraBean;
import com.datastax.oss.driver.api.core.CqlSession;
import com.mycompany.mongoverano2026.utiles.Conexion_Cassandra;
import jakarta.inject.Inject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import modelo.Persona;
import modelo.PersonaRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistencia.PersonaDB;

@WebServlet(name = "PersonasControllers", urlPatterns = {"/PersonasController", "/personas"})
public class PersonasControllers extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(PersonasControllers.class);

    @Inject
    private CassandraBean cassandraBean;
    private Conexion_Cassandra conexion;
    private PersonaDB personaDB;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        try {
            this.conexion = cassandraBean.getConexion();
            if (this.conexion != null) {
                CqlSession session = this.conexion.getSession();
                this.personaDB = new PersonaDB(session);
                logger.info("PersonasControllers inicializado correctamente con Cassandra");
            }
        } catch (Exception e) {
            logger.error("Error inicializando PersonasControllers: " + e.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        procesar(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        procesar(request, response);
    }

    private void procesar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "listar";
        }

        if (conexion == null || personaDB == null) {
            request.setAttribute("mensaje", "No hay conexion con Cassandra");
            request.getRequestDispatcher("personas.jsp").forward(request, response);
            return;
        }

        switch (accion) {
            case "agregar":
                request.setAttribute("persona", new PersonaRequest());
                request.getRequestDispatcher("formulariopersona.jsp").forward(request, response);
                break;

            case "guardar":
                guardar(request, response);
                break;

            case "editar":
                editar(request, response);
                break;

            case "eliminar":
                eliminar(request, response);
                break;

            default:
                listar(request, response);
                break;
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean conectado = (conexion != null && personaDB != null);
        request.setAttribute("conectado", conectado);
        request.setAttribute("lista_personas", personaDB.getPersonas());
        request.getRequestDispatcher("personas.jsp").forward(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = request.getParameter("codigo");
        String nombres = request.getParameter("nombres");
        String apellidos = request.getParameter("apellidos");
        String fechaNac = request.getParameter("fechaNac");
        String experiencia = request.getParameter("experiencia");

        logger.info("Guardar - id: [" + id + "], nombres: [" + nombres + "], apellidos: [" + apellidos + "], fechaNac: [" + fechaNac + "], experiencia: [" + experiencia + "]");

        String errores = personaDB.validar(nombres, apellidos, fechaNac, experiencia);

        if (!errores.isEmpty()) {
            PersonaRequest persona = new PersonaRequest(id, nombres, apellidos, fechaNac, experiencia);
            request.setAttribute("persona", persona);
            request.setAttribute("errores", errores);
            request.getRequestDispatcher("formulariopersona.jsp").forward(request, response);
            return;
        }

        boolean resultado = false;
        String mensajeError = null;
        try {
            if (id != null && !id.isEmpty() && !id.equals("0")) {
                resultado = personaDB.editar(id, nombres, apellidos, fechaNac, experiencia);
                if (!resultado) {
                    mensajeError = "Error al editar la persona en Cassandra";
                }
            } else {
                resultado = personaDB.insertar(nombres, apellidos, fechaNac, experiencia);
                if (!resultado) {
                    mensajeError = "Error al insertar: " + personaDB.getUltimoError();
                }
            }
        } catch (Exception e) {
            logger.error("Error al guardar persona: " + e.getMessage());
            mensajeError = "Excepcion al guardar: " + e.getMessage();
        }

        boolean conectado = (conexion != null && personaDB != null);
        request.setAttribute("conectado", conectado);
        request.setAttribute("lista_personas", personaDB.getPersonas());

        if (mensajeError != null) {
            request.setAttribute("errorOperacion", mensajeError);
        } else {
            request.setAttribute("exitoOperacion", "Persona guardada correctamente");
        }

        request.getRequestDispatcher("personas.jsp").forward(request, response);
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = request.getParameter("codigo");
        Persona persona = personaDB.buscar(codigo);
        if (persona != null) {
            request.setAttribute("persona", new PersonaRequest(persona));
        }
        request.getRequestDispatcher("formulariopersona.jsp").forward(request, response);
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String codigo = request.getParameter("codigo");
            personaDB.eliminar(codigo);
        } catch (Exception e) {
            logger.error("Error al eliminar persona: " + e.getMessage());
        }
        response.sendRedirect("PersonasController");
    }
}
