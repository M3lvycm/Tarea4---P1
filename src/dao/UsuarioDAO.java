package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import conexion.ConexionBD;
import modelo.Usuario;

/**
 * PATRÓN DAO (Data Access Object): esta es la única clase que escribe SQL para la tabla "usuarios".
 * Las ventanas no saben nada de SQL; solo llaman a estos métodos.
 *
 * POLIMORFISMO: implementa la interfaz IDAO y sobrescribe (@Override) sus métodos
 * listar, insertar, actualizar y eliminar con el código para la tabla usuarios.
 */
public class UsuarioDAO implements IDAO<Usuario> {

    // Pide la conexión al Singleton.
    private Connection conexion() throws SQLException {
        return ConexionBD.getInstancia().getConexion();
    }

    // Devuelve todos los usuarios ACTIVOS de la tabla.
    // SOFT DELETE: los eliminados tienen fecha en deleted_at, por eso solo se traen los que la tienen vacía.
    @Override
    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE deleted_at IS NULL";
        try (PreparedStatement ps = conexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {           // recorre fila por fila
                lista.add(leerUsuario(rs));
            }
        }
        return lista;
    }

    // Guarda un usuario nuevo. Los "?" se reemplazan con los datos (así se evita la inyección SQL).
    @Override
    public void insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios (UserName, Nombre, Apellido, Telefono, Email, Password) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, u.getUserName());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPassword());
            ps.executeUpdate();
        }
    }

    // Cambia los datos de un usuario que ya existe (se busca por su idUser).
    // updated_at no se escribe aquí: MySQL lo actualiza solo (ON UPDATE CURRENT_TIMESTAMP).
    @Override
    public void actualizar(Usuario u) throws SQLException {
        String sql = "UPDATE usuarios SET UserName = ?, Nombre = ?, Apellido = ?, Telefono = ?, "
                + "Email = ?, Password = ? WHERE idUser = ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, u.getUserName());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPassword());
            ps.setInt(7, u.getIdUser());
            ps.executeUpdate();
        }
    }

    // SOFT DELETE: no borra la fila de la tabla. Solo le pone la fecha y hora actual en deleted_at.
    // Así el usuario deja de verse en el programa, pero sus datos quedan guardados en MySQL.
    @Override
    public void eliminar(int id) throws SQLException {
        String sql = "UPDATE usuarios SET deleted_at = CURRENT_TIMESTAMP WHERE idUser = ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Inicio de sesión: busca el usuario por su nombre y compara la contraseña.
    // Devuelve el usuario si los datos son correctos, o null si no lo son.
    // Un usuario eliminado (con deleted_at) ya no puede iniciar sesión.
    public Usuario login(String userName, String password) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE UserName = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, userName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario u = leerUsuario(rs);
                    // La contraseña se compara en Java para que distinga mayúsculas y minúsculas.
                    if (password.equals(u.getPassword())) {
                        return u;
                    }
                }
            }
        }
        return null;
    }

    // Dice si ya existe otro usuario con ese nombre de usuario.
    // idExcluir sirve al actualizar: no se cuenta el propio usuario que se está editando.
    // Se cuentan también los eliminados, porque su fila sigue en la tabla y UserName no se puede repetir.
    public boolean existeUserName(String userName, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE UserName = ? AND idUser <> ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, userName);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Dice si ya existe otro usuario con ese correo (en la tabla el correo no se puede repetir).
    public boolean existeEmail(String email, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE Email = ? AND idUser <> ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Convierte una fila de la tabla en un objeto Usuario (incluye las fechas).
    private Usuario leerUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario(
                rs.getInt("idUser"),
                rs.getString("UserName"),
                rs.getString("Nombre"),
                rs.getString("Apellido"),
                rs.getString("Telefono"),
                rs.getString("Email"),
                rs.getString("Password"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        u.setUpdatedAt(rs.getTimestamp("updated_at"));
        u.setDeletedAt(rs.getTimestamp("deleted_at"));
        return u;
    }
}
