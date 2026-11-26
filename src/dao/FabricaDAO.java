package dao;

/**
 * PATRÓN DE DISEÑO: FÁBRICA (FACTORY)
 * Esta clase se encarga de CREAR los objetos DAO. Las ventanas no hacen "new UsuarioDAO()":
 * le piden el objeto a la fábrica.
 * Ventaja: si un día cambia la forma de crear el DAO (por ejemplo, otra base de datos),
 * solo se modifica esta clase y las ventanas no se tocan.
 */
public class FabricaDAO {

    // FÁBRICA: crea y entrega el objeto que maneja la tabla usuarios.
    public static UsuarioDAO crearUsuarioDAO() {
        return new UsuarioDAO();
    }
}
