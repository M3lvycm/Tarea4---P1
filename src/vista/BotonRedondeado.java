package vista;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

/**
 * Botón con esquinas redondeadas, al estilo de Invaultify.
 * Al pasar el ratón se oscurece un poco y al pulsarlo un poco más.
 *
 * HERENCIA: hereda de JButton, así que funciona como cualquier botón de Swing.
 * POLIMORFISMO: sobrescribe (@Override) paintComponent para dibujarse redondeado.
 * ENCAPSULAMIENTO: el color y el estado del ratón son privados.
 */
public class BotonRedondeado extends JButton {

    private final Color fondo;
    private boolean ratonEncima = false;

    public BotonRedondeado(String texto, Color fondo, Color colorLetra) {
        super(texto);
        this.fondo = fondo;
        setForeground(colorLetra);
        setFont(Estilo.NEGRITA);
        setContentAreaFilled(false); // el fondo lo dibujamos nosotros en paintComponent
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                ratonEncima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                ratonEncima = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // bordes suaves
        Color color = fondo;
        if (getModel().isPressed()) {
            color = Estilo.oscurecer(fondo, 0.85);
        } else if (ratonEncima) {
            color = Estilo.oscurecer(fondo, 0.93);
        }
        g2.setColor(color);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), Estilo.RADIO, Estilo.RADIO);
        g2.dispose();
        super.paintComponent(g); // Swing dibuja el texto encima
    }
}
