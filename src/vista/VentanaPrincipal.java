package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

import dao.FabricaDAO;
import dao.UsuarioDAO;
import modelo.Usuario;

/**
 * Pantalla principal: listado de todos los usuarios registrados ("Clientes Registrados")
 * con los botones NUEVO, ACTUALIZAR, ELIMINAR y CERRAR SESIÓN, con el diseño de Invaultify.
 * HERENCIA: hereda de JFrame.
 */
public class VentanaPrincipal extends JFrame {

    private final Usuario usuarioSesion; // el usuario que inició sesión
    private final UsuarioDAO usuarioDAO = FabricaDAO.crearUsuarioDAO(); // FÁBRICA
    private final List<Usuario> usuarios = new ArrayList<>(); // los usuarios que se ven en la tabla
    private final JLabel lblTotal = Estilo.texto("0", Estilo.TITULO, Estilo.TEXTO);

    // Modelo de la tabla: guarda las columnas y las filas.
    // La primera columna (sin título) es la casilla que se marca al seleccionar la fila.
    // POLIMORFISMO: se sobrescribe isCellEditable para que las celdas no se puedan editar a mano.
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"", "Nombre", "Apellido", "Teléfono", "Correo electrónico", "Usuario"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public VentanaPrincipal(Usuario usuarioSesion) {
        this.usuarioSesion = usuarioSesion;
        setTitle("Clientes Registrados - Gestión de Usuarios");
        setIconImage(Estilo.icono());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // La ventana se puede agrandar y poner en pantalla completa.
        // BorderLayout reparte el espacio: la barra arriba, la tabla en el centro (crece) y la firma abajo.
        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setPreferredSize(new Dimension(1000, 660));
        fondo.setBackground(Estilo.FONDO);

        // ----- Barra superior blanca: título a la izquierda, usuario y CERRAR SESIÓN a la derecha -----
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Color.WHITE);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.LINEA));
        fondo.add(barra, BorderLayout.NORTH);

        JPanel izquierda = new JPanel(null); // dentro, cada componente va con setBounds
        izquierda.setOpaque(false);
        izquierda.setPreferredSize(new Dimension(520, 76));
        barra.add(izquierda, BorderLayout.WEST);

        JLabel marca = Estilo.pastilla("", Estilo.AZUL, Color.WHITE);
        marca.setIcon(Estilo.imagen("/imagenes/logo.png", 26));
        marca.setBounds(28, 18, 40, 40);
        izquierda.add(marca);
        JLabel titulo = Estilo.texto("Clientes Registrados", Estilo.TITULO, Estilo.TEXTO);
        titulo.setBounds(82, 12, 420, 32);
        izquierda.add(titulo);
        JLabel subtitulo = Estilo.texto("Listado de todos los usuarios del sistema", Estilo.PEQUENA, Estilo.GRIS);
        subtitulo.setBounds(82, 44, 420, 18);
        izquierda.add(subtitulo);

        JPanel derecha = new JPanel(null);
        derecha.setOpaque(false);
        derecha.setPreferredSize(new Dimension(402, 76));
        barra.add(derecha, BorderLayout.EAST);

        JLabel avatar = Estilo.avatar(iniciales(usuarioSesion));
        avatar.setBounds(0, 19, 38, 38);
        derecha.add(avatar);
        JLabel lblNombre = Estilo.texto(usuarioSesion.getNombreCompleto(), Estilo.NEGRITA, Estilo.TEXTO);
        lblNombre.setBounds(48, 18, 160, 20);
        derecha.add(lblNombre);
        JLabel lblUsuario = Estilo.texto("@" + usuarioSesion.getUserName(), Estilo.PEQUENA, Estilo.GRIS);
        lblUsuario.setBounds(48, 38, 160, 18);
        derecha.add(lblUsuario);
        JButton btnCerrarSesion = Estilo.botonSuave("CERRAR SESIÓN", Estilo.ROJO_SUAVE, Estilo.ROJO_TEXTO);
        btnCerrarSesion.setBounds(214, 19, 160, 38);
        derecha.add(btnCerrarSesion);

        // ----- Centro: dos tarjetas de resumen y debajo la tarjeta con la tabla -----
        JPanel centro = new JPanel(new BorderLayout(0, 4));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        fondo.add(centro, BorderLayout.CENTER);

        // GridLayout(1, 2): dos tarjetas del mismo ancho que se estiran con la ventana.
        JPanel resumenes = new JPanel(new GridLayout(1, 2));
        resumenes.setOpaque(false);
        resumenes.setPreferredSize(new Dimension(0, 108));
        resumenes.add(resumen(lblTotal, "Usuarios registrados", Estilo.AZUL, 'u'));
        resumenes.add(resumen(Estilo.texto(usuarioSesion.getUserName(), Estilo.TITULO, Estilo.TEXTO),
                "Sesión iniciada", Estilo.VERDE, 'v'));
        centro.add(resumenes, BorderLayout.NORTH);

        // Tarjeta con la tabla: ocupa todo el espacio que sobra, así la tabla crece en pantalla completa.
        int s = Tarjeta.SOMBRA;
        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setLayout(new BorderLayout());
        tarjeta.setBorder(BorderFactory.createEmptyBorder(s, s + 1, s + 16, s + 1));
        centro.add(tarjeta, BorderLayout.CENTER);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.setPreferredSize(new Dimension(0, 76));
        tarjeta.add(cabecera, BorderLayout.NORTH);

        JPanel textos = new JPanel(null);
        textos.setOpaque(false);
        textos.setPreferredSize(new Dimension(440, 76));
        cabecera.add(textos, BorderLayout.WEST);
        JLabel lblLista = Estilo.texto("Usuarios", Estilo.TITULO.deriveFont(19f), Estilo.TEXTO);
        lblLista.setBounds(24, 16, 300, 26);
        textos.add(lblLista);
        JLabel lblAyuda = Estilo.texto("Seleccione una fila para actualizar o eliminar", Estilo.PEQUENA, Estilo.GRIS);
        lblAyuda.setBounds(24, 42, 400, 18);
        textos.add(lblAyuda);

        // FlowLayout a la derecha: los botones quedan pegados al borde derecho de la tarjeta.
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
        cabecera.add(botones, BorderLayout.EAST);
        JButton btnNuevo = Estilo.boton("NUEVO", Estilo.AZUL);
        btnNuevo.setPreferredSize(new Dimension(120, 40));
        botones.add(btnNuevo);
        JButton btnActualizar = Estilo.botonSuave("ACTUALIZAR", Estilo.AZUL_SUAVE, Estilo.AZUL);
        btnActualizar.setPreferredSize(new Dimension(150, 40));
        botones.add(btnActualizar);
        JButton btnEliminar = Estilo.botonSuave("ELIMINAR", Estilo.ROJO_SUAVE, Estilo.ROJO_TEXTO);
        btnEliminar.setPreferredSize(new Dimension(122, 40));
        botones.add(btnEliminar);

        Estilo.darFormato(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // solo una fila a la vez
        int[] anchos = {52, 130, 130, 150, 300, 180}; // ancho de cada columna; el correo es la más ancha
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        // Columna de la casilla: ancho fijo y dibujada por CasillaSeleccion.
        TableColumn columnaCasilla = tabla.getColumnModel().getColumn(0);
        columnaCasilla.setMinWidth(52);
        columnaCasilla.setMaxWidth(52);
        columnaCasilla.setCellRenderer(new CasillaSeleccion());
        JScrollPane scroll = new JScrollPane(tabla); // permite bajar si hay muchos usuarios
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.LINEA));
        scroll.getViewport().setBackground(Color.WHITE);
        tarjeta.add(scroll, BorderLayout.CENTER);

        // ----- Abajo: la firma, a la derecha -----
        JLabel firma = Estilo.firma(Estilo.GRIS);
        firma.setHorizontalAlignment(SwingConstants.RIGHT);
        firma.setBorder(BorderFactory.createEmptyBorder(4, 16, 10, 28));
        fondo.add(firma, BorderLayout.SOUTH);

        btnNuevo.addActionListener(e -> nuevo());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        setContentPane(fondo);
        pack();
        setMinimumSize(getSize()); // se puede agrandar, pero no hacer más pequeña
        getRootPane().putClientProperty("apple.awt.fullscreenable", true); // botón verde de Mac: pantalla completa
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // abre en tamaño completo (maximizada)

        cargarUsuarios(); // llena la tabla al abrir la ventana
    }

    // Crea una tarjeta de resumen: icono de color, un valor grande y una descripción.
    private Tarjeta resumen(JLabel valor, String descripcion, Color color, char simbolo) {
        Tarjeta tarjeta = new Tarjeta();
        int s = Tarjeta.SOMBRA;
        JLabel icono = new JLabel(Estilo.icono(color, simbolo));
        icono.setBounds(s + 22, s + 20, 44, 44);
        tarjeta.add(icono);
        valor.setBounds(s + 82, s + 14, 220, 32);
        tarjeta.add(valor);
        JLabel lblDescripcion = Estilo.texto(descripcion, Estilo.PEQUENA, Estilo.GRIS);
        lblDescripcion.setBounds(s + 82, s + 46, 220, 18);
        tarjeta.add(lblDescripcion);
        return tarjeta;
    }

    // Primeras letras del nombre y del apellido, por ejemplo "AP" para Ana Pérez.
    private String iniciales(Usuario u) {
        String nombre = u.getNombre().isEmpty() ? "" : u.getNombre().substring(0, 1);
        String apellido = u.getApellido().isEmpty() ? "" : u.getApellido().substring(0, 1);
        return (nombre + apellido).toUpperCase();
    }

    // Lee los usuarios de la base de datos y los pone en la tabla.
    // Se llama después de NUEVO, ACTUALIZAR y ELIMINAR: por eso los cambios se ven automáticamente.
    private void cargarUsuarios() {
        try {
            usuarios.clear();
            usuarios.addAll(usuarioDAO.listar());
            modelo.setRowCount(0); // borra las filas viejas
            for (Usuario u : usuarios) {
                modelo.addRow(new Object[] {"", u.getNombre(), u.getApellido(), u.getTelefono(),
                    u.getEmail(), u.getUserName()});
            }
            lblTotal.setText(String.valueOf(usuarios.size()));
        } catch (SQLException ex) {
            Sonido.error();
            JOptionPane.showMessageDialog(this, "Error con la base de datos:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Devuelve el usuario de la fila seleccionada, o null si no hay ninguna seleccionada.
    private Usuario usuarioSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            Sonido.aviso();
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return usuarios.get(fila);
    }

    // NUEVO: abre el formulario vacío y, al cerrarlo, recarga la tabla.
    private void nuevo() {
        new VentanaRegistro(this, null).setVisible(true);
        cargarUsuarios();
    }

    // ACTUALIZAR: abre el formulario con los datos del usuario seleccionado y luego recarga la tabla.
    private void actualizar() {
        Usuario u = usuarioSeleccionado();
        if (u != null) {
            new VentanaRegistro(this, u).setVisible(true);
            cargarUsuarios();
        }
    }

    // ELIMINAR: pide confirmación, borra el usuario seleccionado y recarga la tabla.
    private void eliminar() {
        Usuario u = usuarioSeleccionado();
        if (u == null) {
            return;
        }
        if (u.getIdUser() == usuarioSesion.getIdUser()) {
            Sonido.aviso();
            JOptionPane.showMessageDialog(this, "No puede eliminar el usuario con el que inició sesión.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Sonido.aviso();
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar a " + u.getDescripcion() + "?", "Eliminar usuario",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                usuarioDAO.eliminar(u.getIdUser());
                Sonido.eliminar(); // sonido de papelera
                cargarUsuarios();
            } catch (SQLException ex) {
                Sonido.error();
                JOptionPane.showMessageDialog(this, "Error con la base de datos:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // CERRAR SESIÓN: cierra esta ventana y muestra de nuevo el login, del mismo tamaño que esta.
    private void cerrarSesion() {
        Sonido.salir();
        VentanaLogin login = new VentanaLogin();
        login.setBounds(getBounds());               // misma posición y tamaño
        login.setExtendedState(getExtendedState()); // si estaba maximizada, sigue maximizada
        dispose();
        login.setVisible(true);
    }
}
