package com.mycompany.mvc_unirsepartida.vista;

import com.mycompany.mvc_unirsepartida.control.ControlUnirsePartida;
import com.mycompany.mvc_unirsepartida.interfaces.IModeloUnirsePartida;
import com.mycompany.mvc_unirsepartida.interfaces.IObserverUnirsePartida;
import dtos.JugadorDTO;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Vista Swing para solicitar unirse a una partida de Lotería.
 */
public class VistaUnirsePartida extends JFrame implements IObserverUnirsePartida {

    private static final Color COLOR_FONDO = new Color(196, 160, 110);
    private static final Color COLOR_TARJETA_CREMA = new Color(239, 230, 213);
    private static final Color COLOR_OCRE_SUAVE = new Color(223, 200, 162);
    private static final Color COLOR_BOTON_EXPRESO = new Color(46, 38, 30);
    private static final Color COLOR_TEXTO_MARFIL = new Color(247, 241, 229);
    private static final Color COLOR_TEXTO_OSCURO = new Color(31, 26, 21);
    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(88, 72, 56);
    private static final Color COLOR_BORDE_ARENA = new Color(166, 134, 92);
    private static final Color COLOR_ESTADO_ESPERA = new Color(46, 86, 54);
    private static final Color COLOR_FONDO_ESPERA = new Color(224, 232, 210);
    private static final Color COLOR_ERROR_TEXTO = new Color(148, 32, 28);
    private static final Color COLOR_ERROR_FONDO = new Color(242, 214, 206);

    private static final String[] AVATARES = {
        "avatar_gallo", "avatar_dama", "avatar_catrin", "avatar_luna"
    };
    private static final String[] NOMBRES_AVATAR = {
        "El Gallo", "La Dama", "El Catrín", "La Luna"
    };

    private final IModeloUnirsePartida modelo;
    private final ControlUnirsePartida control;
    private volatile Consumer<IModeloUnirsePartida> alTransicionarSala;
    private final AtomicBoolean transicionEjecutada = new AtomicBoolean(false);

    private int indiceAvatar = 0;

    private JTextField txtNombre;
    private PanelAvatar panelAvatar;
    private JLabel lblNombreAvatar;
    private JLabel lblEstado;
    private JButton btnUnirse;
    private JPanel panelListaJugadores;
    private JLabel lblConteoSala;

    public VistaUnirsePartida(IModeloUnirsePartida modelo, ControlUnirsePartida control) {
        this(modelo, control, null);
    }

    public VistaUnirsePartida(
            IModeloUnirsePartida modelo,
            ControlUnirsePartida control,
            Consumer<IModeloUnirsePartida> alTransicionarSala) {
        this.modelo = Objects.requireNonNull(modelo, "El modelo no puede ser nulo.");
        this.control = Objects.requireNonNull(control, "El controlador no puede ser nulo.");
        this.alTransicionarSala = alTransicionarSala;

        inicializarUI();
        this.modelo.suscribir(this);
        actualizarJugadoresEnSala(this.modelo.getJugadoresEnSala());
    }

    public void setAlTransicionarSala(Consumer<IModeloUnirsePartida> alTransicionarSala) {
        this.alTransicionarSala = alTransicionarSala;
    }

    public void iniciar() {
        setVisible(true);
    }

    private void inicializarUI() {
        setTitle("Lotería — Unirse a Partida");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(760, 500));
        setPreferredSize(new Dimension(820, 540));

        JPanel root = new FondoLoteria();
        root.setBorder(BorderFactory.createEmptyBorder(20, 26, 22, 26));

        JPanel encabezado = crearEncabezado();
        JPanel cuerpo = crearCuerpoPrincipal();

        root.add(encabezado, BorderLayout.NORTH);
        root.add(cuerpo, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel crearEncabezado() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(2, 0, 16, 0));

        JLabel titulo = new JLabel("Lotería — Unirse a Partida", SwingConstants.CENTER);
        titulo.setAlignmentX(CENTER_ALIGNMENT);
        titulo.setFont(new Font("Serif", Font.BOLD, 28));
        titulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel subtitulo = new JLabel("Personaliza tu perfil y solicita ingreso a la mesa", SwingConstants.CENTER);
        subtitulo.setAlignmentX(CENTER_ALIGNMENT);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitulo.setForeground(COLOR_TEXTO_OSCURO);

        header.add(titulo);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitulo);
        return header;
    }

    private JPanel crearCuerpoPrincipal() {
        JPanel cuerpo = new JPanel(new GridBagLayout());
        cuerpo.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.62;
        gbc.insets = new Insets(0, 0, 0, 16);
        cuerpo.add(crearPanelFormulario(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 0);
        cuerpo.add(crearPanelLateralSala(), gbc);

        return cuerpo;
    }

    private JPanel crearPanelFormulario() {
        RoundedPanel tarjeta = new RoundedPanel(COLOR_TARJETA_CREMA, 18);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));

        JLabel lblSeccion = new JLabel("Tu ficha de jugador");
        lblSeccion.setAlignmentX(LEFT_ALIGNMENT);
        lblSeccion.setFont(new Font("Serif", Font.BOLD, 19));
        lblSeccion.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setAlignmentX(LEFT_ALIGNMENT);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblNombre.setForeground(COLOR_TEXTO_OSCURO);

        txtNombre = new JTextField();
        txtNombre.setAlignmentX(LEFT_ALIGNMENT);
        txtNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtNombre.setPreferredSize(new Dimension(280, 38));
        txtNombre.setFont(new Font("SansSerif", Font.PLAIN, 15));
        txtNombre.setBackground(COLOR_TEXTO_MARFIL);
        txtNombre.setForeground(COLOR_TEXTO_OSCURO);
        txtNombre.setCaretColor(COLOR_TEXTO_OSCURO);
        txtNombre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_ARENA, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JLabel lblAvatar = new JLabel("Avatar:");
        lblAvatar.setAlignmentX(LEFT_ALIGNMENT);
        lblAvatar.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblAvatar.setForeground(COLOR_TEXTO_OSCURO);

        JPanel selectorAvatar = crearPanelSelectorAvatar();
        selectorAvatar.setAlignmentX(LEFT_ALIGNMENT);

        lblEstado = new JLabel("Listo para solicitar ingreso.", SwingConstants.CENTER);
        lblEstado.setAlignmentX(LEFT_ALIGNMENT);
        lblEstado.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        lblEstado.setPreferredSize(new Dimension(280, 40));
        lblEstado.setFont(new Font("SansSerif", Font.PLAIN, 13));
        aplicarEstiloEstadoNeutro();

        btnUnirse = new RoundedButton("Unirse a partida");
        btnUnirse.setAlignmentX(LEFT_ALIGNMENT);
        btnUnirse.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnUnirse.setPreferredSize(new Dimension(280, 44));
        btnUnirse.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnUnirse.setBackground(COLOR_BOTON_EXPRESO);
        btnUnirse.setForeground(COLOR_TEXTO_MARFIL);
        btnUnirse.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnUnirse.addActionListener(e -> onUnirseClick());

        tarjeta.add(lblSeccion);
        tarjeta.add(Box.createVerticalStrut(14));
        tarjeta.add(lblNombre);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(txtNombre);
        tarjeta.add(Box.createVerticalStrut(16));
        tarjeta.add(lblAvatar);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(selectorAvatar);
        tarjeta.add(Box.createVerticalGlue());
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(lblEstado);
        tarjeta.add(Box.createVerticalStrut(14));
        tarjeta.add(btnUnirse);

        return tarjeta;
    }

    private JPanel crearPanelSelectorAvatar() {
        RoundedPanel contenedor = new RoundedPanel(COLOR_OCRE_SUAVE, 14);
        contenedor.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        contenedor.setLayout(new BoxLayout(contenedor, BoxLayout.Y_AXIS));
        contenedor.setMaximumSize(new Dimension(Integer.MAX_VALUE, 134));

        JPanel filaControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 2));
        filaControles.setOpaque(false);

        JButton btnAnterior = crearBotonFlecha("<");
        btnAnterior.addActionListener(e -> cambiarAvatar(-1));

        panelAvatar = new PanelAvatar(AVATARES[indiceAvatar]);

        JButton btnSiguiente = crearBotonFlecha(">");
        btnSiguiente.addActionListener(e -> cambiarAvatar(1));

        filaControles.add(btnAnterior);
        filaControles.add(panelAvatar);
        filaControles.add(btnSiguiente);

        lblNombreAvatar = new JLabel(NOMBRES_AVATAR[indiceAvatar], SwingConstants.CENTER);
        lblNombreAvatar.setAlignmentX(CENTER_ALIGNMENT);
        lblNombreAvatar.setFont(new Font("Serif", Font.BOLD, 14));
        lblNombreAvatar.setForeground(COLOR_TEXTO_OSCURO);

        contenedor.add(filaControles);
        contenedor.add(Box.createVerticalStrut(4));
        contenedor.add(lblNombreAvatar);
        return contenedor;
    }

    private JButton crearBotonFlecha(String texto) {
        JButton boton = new RoundedButton(texto);
        boton.setFont(new Font("SansSerif", Font.BOLD, 18));
        boton.setBackground(COLOR_BOTON_EXPRESO);
        boton.setForeground(COLOR_TEXTO_MARFIL);
        boton.setPreferredSize(new Dimension(42, 42));
        boton.setMinimumSize(new Dimension(42, 42));
        boton.setMaximumSize(new Dimension(42, 42));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JPanel crearPanelLateralSala() {
        RoundedPanel lateral = new RoundedPanel(COLOR_OCRE_SUAVE, 18);
        lateral.setBorder(BorderFactory.createEmptyBorder(20, 18, 18, 18));
        lateral.setLayout(new BorderLayout(0, 12));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Jugadores en sala");
        lblTitulo.setFont(new Font("Serif", Font.BOLD, 18));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        lblConteoSala = new JLabel("0");
        lblConteoSala.setOpaque(true);
        lblConteoSala.setBackground(COLOR_BOTON_EXPRESO);
        lblConteoSala.setForeground(COLOR_TEXTO_MARFIL);
        lblConteoSala.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblConteoSala.setHorizontalAlignment(SwingConstants.CENTER);
        lblConteoSala.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        cabecera.add(lblTitulo, BorderLayout.WEST);
        cabecera.add(lblConteoSala, BorderLayout.EAST);

        panelListaJugadores = new JPanel();
        panelListaJugadores.setLayout(new BoxLayout(panelListaJugadores, BoxLayout.Y_AXIS));
        panelListaJugadores.setBackground(COLOR_OCRE_SUAVE);
        panelListaJugadores.setOpaque(true);

        JScrollPane scroll = new JScrollPane(panelListaJugadores);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(COLOR_OCRE_SUAVE);
        scroll.getViewport().setOpaque(true);

        lateral.add(cabecera, BorderLayout.NORTH);
        lateral.add(scroll, BorderLayout.CENTER);
        return lateral;
    }

    private void cambiarAvatar(int delta) {
        indiceAvatar = (indiceAvatar + delta + AVATARES.length) % AVATARES.length;
        panelAvatar.setAvatar(AVATARES[indiceAvatar]);
        lblNombreAvatar.setText(NOMBRES_AVATAR[indiceAvatar]);
    }

    public void onUnirseClick() {
        lblEstado.setText("Esperando respuesta del anfitrión...");
        lblEstado.setOpaque(true);
        lblEstado.setBackground(COLOR_FONDO_ESPERA);
        lblEstado.setForeground(COLOR_ESTADO_ESPERA);
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ESTADO_ESPERA, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        btnUnirse.setEnabled(false);

        String nombre = txtNombre != null ? txtNombre.getText() : "";
        String imagen = AVATARES[indiceAvatar];
        control.solicitarUnirse(nombre, imagen);
    }

    public void mostrarNoDisponible(String mensaje) {
        String texto = (mensaje != null && !mensaje.isBlank())
                ? mensaje
                : "La partida ya inició o está llena.";
        mostrarMensajeError(texto);
        btnUnirse.setEnabled(true);
    }

    public void mostrarSolicitudRechazada(String mensaje) {
        String texto = (mensaje != null && !mensaje.isBlank())
                ? mensaje
                : "El anfitrión rechazó tu solicitud de ingreso.";
        mostrarMensajeError(texto);
        btnUnirse.setEnabled(true);
    }

    public void irASalaEspera() {
        if (transicionEjecutada.compareAndSet(false, true)) {
            Consumer<IModeloUnirsePartida> callback = this.alTransicionarSala;
            if (callback != null) {
                callback.accept(modelo);
            }
            setVisible(false);
            dispose();
        }
    }

    @Override
    public void update(IModeloUnirsePartida modelo) {
        if (modelo == null) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            actualizarJugadoresEnSala(modelo.getJugadoresEnSala());
            if (!modelo.isPartidaDisponible()) {
                mostrarNoDisponible(modelo.getMensajeError());
            } else if (modelo.isSolicitudAprobada()) {
                irASalaEspera();
            } else if (modelo.getMensajeError() != null && !modelo.getMensajeError().isBlank()) {
                mostrarSolicitudRechazada(modelo.getMensajeError());
            }
        });
    }

    private void actualizarJugadoresEnSala(List<JugadorDTO> jugadores) {
        if (panelListaJugadores == null) {
            return;
        }
        panelListaJugadores.removeAll();
        int conteo = jugadores != null ? jugadores.size() : 0;
        if (lblConteoSala != null) {
            lblConteoSala.setText(String.valueOf(conteo));
        }

        if (jugadores == null || jugadores.isEmpty()) {
            JLabel vacio = new JLabel("Aún no hay jugadores en sala.");
            vacio.setFont(new Font("SansSerif", Font.ITALIC, 13));
            vacio.setForeground(COLOR_TEXTO_SECUNDARIO);
            vacio.setAlignmentX(LEFT_ALIGNMENT);
            vacio.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
            panelListaJugadores.add(vacio);
        } else {
            for (JugadorDTO jugador : jugadores) {
                if (jugador == null) {
                    continue;
                }
                panelListaJugadores.add(crearTarjetaJugador(jugador));
                panelListaJugadores.add(Box.createVerticalStrut(8));
            }
        }
        panelListaJugadores.revalidate();
        panelListaJugadores.repaint();
    }

    private JPanel crearTarjetaJugador(JugadorDTO jugador) {
        RoundedPanel fila = new RoundedPanel(COLOR_TARJETA_CREMA, 12);
        fila.setLayout(new BorderLayout(10, 0));
        fila.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        fila.setAlignmentX(LEFT_ALIGNMENT);

        PanelAvatar mini = new PanelAvatar(jugador.getImagen(), 32);
        String nombre = (jugador.getNombre() != null && !jugador.getNombre().isBlank())
                ? jugador.getNombre()
                : "Jugador";
        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblNombre.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblRol = new JLabel(jugador.isActivo() ? "En sala" : "Pendiente");
        lblRol.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblRol.setForeground(COLOR_TEXTO_SECUNDARIO);

        fila.add(mini, BorderLayout.WEST);
        fila.add(lblNombre, BorderLayout.CENTER);
        fila.add(lblRol, BorderLayout.EAST);
        return fila;
    }

    private void mostrarMensajeError(String mensaje) {
        lblEstado.setText(mensaje);
        lblEstado.setOpaque(true);
        lblEstado.setBackground(COLOR_ERROR_FONDO);
        lblEstado.setForeground(COLOR_ERROR_TEXTO);
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ERROR_TEXTO, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    private void aplicarEstiloEstadoNeutro() {
        lblEstado.setOpaque(true);
        lblEstado.setBackground(COLOR_OCRE_SUAVE);
        lblEstado.setForeground(COLOR_TEXTO_OSCURO);
        lblEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_ARENA, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    private static final class RoundedPanel extends JPanel {

        private final int arc;

        private RoundedPanel(Color color, int arc) {
            this.arc = arc;
            setOpaque(false);
            setBackground(color);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class RoundedButton extends JButton {

        private RoundedButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
        }

        @Override
        public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color colorBase = getBackground() != null ? getBackground() : COLOR_BOTON_EXPRESO;
            Color colorFondo = colorBase;
            if (!isEnabled()) {
                colorFondo = new Color(115, 100, 84);
            } else if (getModel().isPressed()) {
                colorFondo = colorBase.darker();
            } else if (getModel().isRollover()) {
                colorFondo = new Color(72, 59, 46);
            }

            g2.setColor(colorFondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

            String texto = getText();
            if (texto != null) {
                g2.setFont(getFont());
                FontMetrics metricas = g2.getFontMetrics();
                int x = (getWidth() - metricas.stringWidth(texto)) / 2;
                int y = (getHeight() - metricas.getHeight()) / 2 + metricas.getAscent();
                g2.setColor(getForeground() != null ? getForeground() : COLOR_TEXTO_MARFIL);
                g2.drawString(texto, x, y);
            }
            g2.dispose();
        }
    }

    /** Insignia gráfica Java2D para los cuatro avatares disponibles. */
    private static final class PanelAvatar extends JPanel {

        private String avatar;

        private PanelAvatar(String avatar) {
            this(avatar, 74);
        }

        private PanelAvatar(String avatar, int tamanio) {
            this.avatar = avatar != null ? avatar : "avatar_gallo";
            setOpaque(false);
            Dimension dim = new Dimension(tamanio, tamanio);
            setPreferredSize(dim);
            setMinimumSize(dim);
            setMaximumSize(dim);
        }

        private void setAvatar(String avatar) {
            this.avatar = avatar != null ? avatar : "avatar_gallo";
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            g2.setColor(COLOR_TEXTO_MARFIL);
            g2.fillRoundRect(0, 0, w, h, 14, 14);
            g2.setColor(COLOR_BOTON_EXPRESO);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);

            double escala = Math.min(w, h) / 74.0;
            g2.scale(escala, escala);

            switch (avatar) {
                case "avatar_dama" -> dibujarDama(g2);
                case "avatar_catrin" -> dibujarCatrin(g2);
                case "avatar_luna" -> dibujarLuna(g2);
                default -> dibujarGallo(g2);
            }
            g2.dispose();
        }

        private void dibujarGallo(Graphics2D g2) {
            g2.setColor(new Color(228, 178, 72));
            g2.fillOval(10, 10, 54, 54);
            g2.setColor(new Color(180, 44, 38));
            g2.fillOval(26, 14, 10, 12);
            g2.fillOval(34, 12, 10, 12);
            g2.fillOval(42, 15, 8, 10);
            g2.setColor(new Color(235, 224, 198));
            g2.fillOval(23, 24, 28, 28);
            g2.setColor(new Color(214, 122, 34));
            int[] xPico = {48, 58, 48};
            int[] yPico = {32, 36, 40};
            g2.fillPolygon(xPico, yPico, 3);
            g2.setColor(COLOR_TEXTO_OSCURO);
            g2.fillOval(40, 32, 4, 4);
            g2.setColor(new Color(180, 44, 38));
            g2.fillOval(42, 40, 6, 9);
        }

        private void dibujarDama(Graphics2D g2) {
            g2.setColor(new Color(186, 98, 108));
            g2.fillOval(10, 10, 54, 54);
            g2.setColor(new Color(62, 42, 34));
            g2.fillOval(23, 22, 28, 30);
            g2.setColor(new Color(236, 202, 166));
            g2.fillOval(27, 27, 20, 22);
            g2.setColor(new Color(92, 52, 92));
            g2.fillOval(17, 17, 40, 11);
            g2.fillRoundRect(25, 11, 24, 12, 6, 6);
            g2.setColor(COLOR_TEXTO_OSCURO);
            g2.fillOval(32, 35, 3, 3);
            g2.fillOval(40, 35, 3, 3);
            g2.setColor(new Color(172, 44, 48));
            g2.fillOval(35, 42, 5, 3);
        }

        private void dibujarCatrin(Graphics2D g2) {
            g2.setColor(new Color(110, 152, 140));
            g2.fillOval(10, 10, 54, 54);
            g2.setColor(new Color(236, 202, 166));
            g2.fillOval(26, 27, 22, 24);
            g2.setColor(COLOR_BOTON_EXPRESO);
            g2.fillRect(19, 23, 36, 5);
            g2.fillRect(25, 10, 24, 15);
            g2.setColor(new Color(180, 48, 40));
            g2.fillRect(25, 20, 24, 3);
            g2.setColor(COLOR_TEXTO_OSCURO);
            g2.fillOval(31, 35, 3, 3);
            g2.fillOval(40, 35, 3, 3);
            g2.fillOval(29, 41, 8, 4);
            g2.fillOval(37, 41, 8, 4);
            g2.setColor(new Color(180, 48, 40));
            int[] xMonio = {30, 37, 44, 44, 37, 30};
            int[] yMonio = {51, 54, 51, 58, 55, 58};
            g2.fillPolygon(xMonio, yMonio, 6);
        }

        private void dibujarLuna(Graphics2D g2) {
            g2.setColor(new Color(50, 62, 98));
            g2.fillOval(10, 10, 54, 54);
            g2.setColor(new Color(236, 206, 110));
            g2.fillOval(22, 19, 28, 28);
            g2.setColor(new Color(50, 62, 98));
            g2.fillOval(30, 17, 24, 26);
            g2.setColor(new Color(244, 228, 176));
            g2.fillOval(47, 24, 5, 5);
            g2.fillOval(45, 44, 4, 4);
            g2.fillOval(21, 47, 4, 4);
        }
    }

    /** Fondo cálido estilo Lotería con cartas decorativas inclinadas en el perímetro. */
    private static final class FondoLoteria extends JPanel {

        private FondoLoteria() {
            setLayout(new BorderLayout());
            setOpaque(true);
            setBackground(COLOR_FONDO);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int ancho = getWidth();
            int alto = getHeight();
            dibujarCartaDecorativa(g2, -36, -42, 98, 138, -16, new Color(93, 177, 191));
            dibujarCartaDecorativa(g2, ancho - 74, -40, 104, 146, 15, new Color(190, 59, 47));
            dibujarCartaDecorativa(g2, -40, alto - 88, 96, 136, 14, new Color(124, 161, 74));
            dibujarCartaDecorativa(g2, ancho - 86, alto - 78, 104, 144, -14, new Color(218, 156, 48));

            g2.dispose();
        }

        private void dibujarCartaDecorativa(
                Graphics2D g2, int x, int y, int ancho, int alto, double angulo, Color acento) {
            AffineTransform original = g2.getTransform();
            g2.translate(x, y);
            g2.rotate(Math.toRadians(angulo), ancho / 2.0, alto / 2.0);

            g2.setColor(COLOR_TARJETA_CREMA);
            g2.fillRoundRect(0, 0, ancho, alto, 8, 8);
            g2.setColor(acento);
            g2.fillRect(6, 6, ancho - 12, alto / 5);
            g2.setColor(COLOR_BORDE_ARENA);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(5, 5, ancho - 11, alto - 11, 6, 6);

            g2.setTransform(original);
        }
    }
}
