package modelo;

import java.util.Date;
import java.util.UUID;

public class Persona {
    private UUID id;   //AHORA ES CON uuid
    private String nombres;
    private String apellidos;
    private Date fechaNac;
    private int experiencia;
    
    
    public Persona(){
        this.id=null;
        this.nombres="";
        this.apellidos="";
        this.fechaNac = null;
        this.experiencia = 0;
    }
    
    public Persona(String nombres, String apellidos, Date fechaNac, int experiencia ){
        this.id= UUID.randomUUID();
        this.nombres=nombres;
        this.apellidos=apellidos;
        this.fechaNac = fechaNac;
        this.experiencia = experiencia;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public Date getFechaNac() {
        return fechaNac;
    }

    public void setFechaNac(Date fechaNac) {
        this.fechaNac = fechaNac;
    }

    public int getExperiencia() {
        return experiencia;
    }

    public void setExperiencia(int experiencia) {
        this.experiencia = experiencia;
    }
    
}
