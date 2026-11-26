package modelo;

/**
 * Representa a una persona con sus datos básicos.
 *
 * ABSTRACCIÓN: Persona es una clase abstracta. Representa la idea general de una persona
 * (nombre, apellido, teléfono y correo), pero no se puede crear un objeto "Persona" directamente:
 * sirve de molde para otras clases, como Usuario.
 *
 * ENCAPSULAMIENTO: los atributos son private (nadie los toca directamente desde afuera).
 * Solo se pueden leer o cambiar con los métodos get y set.
 */
public abstract class Persona {

    // ENCAPSULAMIENTO: atributos privados.
    private String nombre;
    private String apellido;
    private String telefono;
    private String email;

    public Persona() {
    }

    public Persona(String nombre, String apellido, String telefono, String email) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.email = email;
    }

    // ABSTRACCIÓN: método abstracto (sin código). Cada clase hija decide cómo describirse.
    public abstract String getDescripcion();

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    // ENCAPSULAMIENTO: métodos get y set para acceder a los atributos privados.
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
