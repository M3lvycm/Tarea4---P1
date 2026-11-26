package conexion;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase que se conecta a la base de datos MySQL usando JDBC.
 *
 * PATRÓN DE DISEÑO: SINGLETON
 * Esta clase solo puede tener UN objeto en todo el programa. Así todas las ventanas
 * comparten la misma conexión a MySQL en lugar de abrir una conexión nueva cada vez.
 * Cómo se logra:
 *   1. El constructor es privado: nadie puede hacer "new ConexionBD()" desde afuera.
 *   2. La variable estática "instancia" guarda el único objeto.
 *   3. El método getInstancia() crea el objeto la primera vez y después siempre devuelve el mismo.
 *
 * Los datos de la conexión (URL, usuario y contraseña) se leen del archivo .env,
 * que está en la carpeta del proyecto y NO se sube a GitHub (está en .gitignore),
 * así la contraseña no queda publicada. El archivo .env.example muestra qué poner.
 * Para usar otra base de datos con las mismas tablas (por ejemplo, la del profesor)
 * solo se cambia el .env; el código no se toca.
 */
public class ConexionBD {

    // Archivo con los datos de la conexión.
    private static final String ARCHIVO = ".env";

    // Valores por defecto: la base local. Se usan si el archivo no existe.
    private static final String URL_LOCAL = "jdbc:mysql://localhost:3306/almacenitlafinal";
    private static final String USUARIO_LOCAL = "tarea4";
    private static final String CLAVE_LOCAL = "tarea4";

    // SINGLETON: aquí se guarda el único objeto de esta clase.
    private static ConexionBD instancia;

    // ENCAPSULAMIENTO: datos privados; nadie de afuera los puede leer ni cambiar.
    private final String url;
    private final String usuario;
    private final String clave;

    // La conexión JDBC con MySQL.
    private Connection conexion;

    // SINGLETON: constructor privado, nadie puede crear otro objeto desde afuera.
    // Aquí se leen los datos del .env una sola vez.
    // Cada línea del .env tiene la forma NOMBRE=valor (DB_URL, DB_USER y DB_PASSWORD).
    private ConexionBD() {
        Properties datos = new Properties();
        try (FileInputStream archivo = new FileInputStream(ARCHIVO)) {
            datos.load(archivo);
        } catch (IOException e) {
            System.out.println("No se encontró " + ARCHIVO + ", se usa la base local.");
        }
        url = datos.getProperty("DB_URL", URL_LOCAL).trim();
        usuario = datos.getProperty("DB_USER", USUARIO_LOCAL).trim();
        clave = datos.getProperty("DB_PASSWORD", CLAVE_LOCAL).trim();
    }

    // SINGLETON: devuelve siempre el mismo objeto; solo lo crea la primera vez.
    public static ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    // Devuelve la conexión abierta. Si todavía no existe o se perdió, la abre de nuevo.
    public Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed() || !conexion.isValid(3)) {
            try {
                // Carga el conector de MySQL (el archivo mysql-connector-j-9.0.0.jar).
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("No se encontró el conector de MySQL. "
                        + "Agregue lib/mysql-connector-j-9.0.0.jar al Build Path del proyecto.");
            }
            DriverManager.setLoginTimeout(10); // espera como máximo 10 segundos
            conexion = DriverManager.getConnection(url, usuario, clave);
        }
        return conexion;
    }
}
