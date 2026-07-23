package persistencia;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.ResultSet;
import com.datastax.oss.driver.api.core.cql.Row;
import com.datastax.oss.driver.api.core.cql.SimpleStatement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import modelo.Persona;

public class PersonaDB {

    private CqlSession session;
    private static final Logger logger = LoggerFactory.getLogger(PersonaDB.class);

    public PersonaDB(CqlSession session) {
        this.session = session;
    }

    public List<Persona> getPersonas() {
        List<Persona> personas = new ArrayList<>();
        try {
            ResultSet rs = session.execute("SELECT * FROM personas");
            for (Row row : rs) {
                personas.add(rowToPersona(row));
            }
        } catch (Exception e) {
            logger.error("Error listando personas: " + e.getMessage());
        }
        return personas;
    }

    public Persona buscar(String codigo) {
        try {
            UUID id = UUID.fromString(codigo);
            SimpleStatement stmt = SimpleStatement.builder("SELECT * FROM personas WHERE id = ?")
                    .addPositionalValues(id)
                    .build();
            Row row = session.execute(stmt).one();
            if (row != null) {
                return rowToPersona(row);
            }
        } catch (Exception e) {
            logger.error("Error buscando persona: " + e.getMessage());
        }
        return null;
    }

    private String ultimoError = "";

    public String getUltimoError() {
        return ultimoError;
    }

    public boolean insertar(String nombres, String apellidos, String fechaNac, String experiencia) {
        try {
            ultimoError = "";
            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
            Date fecha = formato.parse(fechaNac);
            Instant instant = fecha.toInstant();
            UUID id = UUID.randomUUID();

            SimpleStatement stmt = SimpleStatement.builder(
                    "INSERT INTO personas (id, nombres, apellidos, fecha_nac, experiencia) VALUES (?, ?, ?, ?, ?)")
                    .addPositionalValues(id, nombres, apellidos, instant, Integer.parseInt(experiencia))
                    .build();
            session.execute(stmt);
            return true;
        } catch (Exception e) {
            ultimoError = e.getClass().getSimpleName() + ": " + e.getMessage();
            return false;
        }
    }

    public boolean editar(String codigo, String nombres, String apellidos, String fechaNac, String experiencia) {
        try {
            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
            Date fecha = formato.parse(fechaNac);
            Instant instant = fecha.toInstant();
            UUID id = UUID.fromString(codigo);

            SimpleStatement stmt = SimpleStatement.builder(
                    "UPDATE personas SET nombres = ?, apellidos = ?, fecha_nac = ?, experiencia = ? WHERE id = ?")
                    .addPositionalValues(nombres, apellidos, instant, Integer.parseInt(experiencia), id)
                    .build();
            session.execute(stmt);
            return true;
        } catch (Exception e) {
            logger.error("Error editando persona: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(String codigo) {
        try {
            UUID id = UUID.fromString(codigo);
            SimpleStatement stmt = SimpleStatement.builder("DELETE FROM personas WHERE id = ?")
                    .addPositionalValues(id)
                    .build();
            session.execute(stmt);
            return true;
        } catch (Exception e) {
            logger.error("Error eliminando persona: " + e.getMessage());
            return false;
        }
    }

    public String validar(String nombres, String apellidos, String fechaNac, String experiencia) {
        StringBuilder resultado = new StringBuilder("");

        if (nombres == null || nombres.isEmpty()) {
            resultado.append("<p>Los nombres no pueden estar vacíos.</p>");
        } else {
            if (nombres.length() < 2) {
                resultado.append("<p>Los nombres deben tener al menos 2 caracteres.</p>");
            }
        }

        if (apellidos == null || apellidos.isEmpty()) {
            resultado.append("<p>Los apellidos no pueden estar vacíos.</p>");
        } else {
            if (apellidos.length() < 2) {
                resultado.append("<p>Los apellidos deben tener al menos 2 caracteres.</p>");
            }
        }

        if (fechaNac == null || fechaNac.isEmpty()) {
            resultado.append("<p>La fecha de nacimiento no puede estar vacía.</p>");
        } else {
            if (!fechaNac.matches("^(19|20)(((([02468][048])|([13579][26]))-02-29)|(\\d{2})-((02-((0[1-9])|1\\d|2[0-8]))|((((0[13456789])|1[012]))-((0[1-9])|((1|2)\\d)|30))|(((0[13578])|(1[02]))-31)))$")) {
                resultado.append("<p>La fecha tiene un formato incorrecto.</p>");
            }
        }

        if (experiencia == null || experiencia.isEmpty()) {
            resultado.append("<p>La experiencia no puede estar vacía.</p>");
        } else {
            if (!experiencia.matches("^[0-9]+$")) {
                resultado.append("<p>La experiencia debe ser un número.</p>");
            }
        }

        return resultado.toString();
    }

    private Persona rowToPersona(Row row) {
        Persona p = new Persona();
        p.setId(row.getUuid("id"));
        p.setNombres(row.getString("nombres"));
        p.setApellidos(row.getString("apellidos"));
        p.setFechaNac(row.getInstant("fecha_nac") != null
                ? Date.from(row.getInstant("fecha_nac"))
                : null);
        p.setExperiencia(row.getInt("experiencia"));
        return p;
    }
}
