package com.mycompany.mvc_salaespera.vista;

import com.mycompany.mvc_salaespera.control.ControlSalaEspera;
import com.mycompany.mvc_salaespera.interfaces.IModeloSalaEspera;
import com.mycompany.mvc_salaespera.interfaces.IObserverSalaEspera;
import dtos.JugadorDTO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Vista Swing de la sala de espera (CU 2) con estética cálida de Lotería Mexicana.
 */
public class VistaSalaEspera extends JFrame implements IObserverSalaEspera {

    private static final Color COLOR_FONDO = new Color(0xC4, 0xA0, 0x6E);
    private static final Color COLOR_PANEL_PRINCIPAL = new Color(0xEF, 0xE6, 0xD5);
    private static final Color COLOR_ARENA = new Color(0xDF, 0xC8, 0xA2);
    private static final Color COLOR_TEXTO_SUAVE = new Color(0x2E, 0x26, 0x1E);
    private static final Color COLOR_TARJETA_CLARA = new Color(0xF7, 0xF1, 0xE5);
    private static final Color COLOR_TEXTO_OSCURO = new Color(0x1F, 0x1A, 0x15);
    private static final Color COLOR_BOTON_APROBAR = new Color(0x3B, 0x6E, 0x4C);
    private static final Color COLOR_BOTON_RECHAZAR = new Color(0x9E, 0x3D, 0x32);
    private static final Color[] COLORES_AVATAR = {
        new Color(0x3D, 0x5B, 0x4E),
        new Color(0xB6, 0x5A, 0x2E),
        new Color(0x3B, 0x6D, 0x7C),
        new Color(0x7A, 0x4F, 0x38)
    };

    private final IModeloSalaEspera modelo;
    private final ControlSalaEspera control;
    private final boolean esAnfitrion;

    private Runnable alIniciarPartida;

    private JLabel lblConteoJugadores;
    private JLabel lblEstadoPie;
    private JPanel panelListaJugadores;
    private JButton btnIniciarPartida;

    private JDialog dialogoSolicitud;
    private JLabel lblNombreSolicitanteModal;
    private JLabel lblDetalleSolicitanteModal;
    private JugadorDTO solicitudMostrada;

    public VistaSalaEspera(IModeloSalaEspera modelo, ControlSalaEspera control) {
        this(modelo, control, true);
    }

    public VistaSalaEspera(IModeloSalaEspera modelo, ControlSalaEspera control, boolean esAnfitrion) {
        this.modelo = Objects.requireNonNull(modelo, "El modelo de sala de espera no puede ser nulo.");
        this.control = Objects.requireNonNull(control, "El control de sala de espera no puede ser nulo.");
        this.esAnfitrion = esAnfitrion;

        inicializarComponentes();
        actualizarJugadoresEnSala(this.modelo.getJugadoresEnSala());
        this.modelo.suscribir(this);
    }

    public void setAlIniciarPartida(Runnable alIniciarPartida) {
        this.alIniciarPartida = alIniciarPartida;
    }

    private void inicializarComponentes() {
        setTitle(esAnfitrion ? "Lotería — Sala de Espera (Anfitrión)" : "Lotería — Sala de Espera");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(680, 500));
        setPreferredSize(new Dimension(760, 560));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(COLOR_FONDO);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel tarjetaCentral = new JPanel(new BorderLayout(0, 16));
        tarjetaCentral.setBackground(COLOR_PANEL_PRINCIPAL);
        tarjetaCentral.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_TEXTO_SUAVE, 2),
                BorderFactory.createEmptyBorder(22, 24, 20, 24)
        ));

        tarjetaCentral.add(crearEncabezado(), BorderLayout.NORTH);
        tarjetaCentral.add(crearPanelJugadores(), BorderLayout.CENTER);
        tarjetaCentral.add(crearPie(), BorderLayout.SOUTH);

        root.add(tarjetaCentral, BorderLayout.CENTER);
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel crearEncabezado() {
        JPanel header = new JPanel(new BorderLayout(16, 6));
        header.setBackground(COLOR_PANEL_PRINCIPAL);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_ARENA),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JPanel titulos = new JPanel();
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        titulos.setBackground(COLOR_PANEL_PRINCIPAL);

        JLabel lblTitulo = new JLabel("Sala de Espera");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblSubtitulo = new JLabel(
                esAnfitrion
                        ? "Eres el anfitrión · Aprueba o rechaza solicitudes entrantes"
                        : "Esperando a que el anfitrión inicie la partida"
        );
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(COLOR_TEXTO_SUAVE);

        titulos.add(lblTitulo);
        titulos.add(Box.createVerticalStrut(4));
        titulos.add(lblSubtitulo);

        lblConteoJugadores = new JLabel("Jugadores en sala: 0", SwingConstants.CENTER);
        lblConteoJugadores.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblConteoJugadores.setForeground(COLOR_TEXTO_OSCURO);
        lblConteoJugadores.setOpaque(true);
        lblConteoJugadores.setBackground(COLOR_ARENA);
        lblConteoJugadores.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_TEXTO_SUAVE, 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        JPanel contenedorConteo = new JPanel(new GridBagLayout());
        contenedorConteo.setBackground(COLOR_PANEL_PRINCIPAL);
        contenedorConteo.add(lblConteoJugadores);

        header.add(titulos, BorderLayout.CENTER);
        header.add(contenedorConteo, BorderLayout.EAST);
        return header;
    }

    private JPanel crearPanelJugadores() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 10));
        contenedor.setBackground(COLOR_PANEL_PRINCIPAL);

        JLabel lblSeccion = new JLabel("Jugadores conectados");
        lblSeccion.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblSeccion.setForeground(COLOR_TEXTO_SUAVE);

        panelListaJugadores = new JPanel();
        panelListaJugadores.setLayout(new BoxLayout(panelListaJugadores, BoxLayout.Y_AXIS));
        panelListaJugadores.setBackground(COLOR_PANEL_PRINCIPAL);
        panelListaJugadores.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(panelListaJugadores);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_ARENA, 1));
        scroll.getViewport().setBackground(COLOR_PANEL_PRINCIPAL);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        contenedor.add(lblSeccion, BorderLayout.NORTH);
        contenedor.add(scroll, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearPie() {
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(COLOR_PANEL_PRINCIPAL);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_ARENA),
                BorderFactory.createEmptyBorder(14, 0, 0, 0)
        ));

        lblEstadoPie = new JLabel(
                esAnfitrion
                        ? "Listo para recibir solicitudes de ingreso."
                        : "En espera de confirmación del anfitrión."
        );
        lblEstadoPie.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblEstadoPie.setForeground(COLOR_TEXTO_SUAVE);

        btnIniciarPartida = new BotonLoteria("Iniciar partida", COLOR_TEXTO_OSCURO, COLOR_TARJETA_CLARA);
        btnIniciarPartida.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnIniciarPartida.setPreferredSize(new Dimension(170, 40));
        btnIniciarPartida.setVisible(esAnfitrion);
        btnIniciarPartida.setEnabled(esAnfitrion);
        btnIniciarPartida.addActionListener(e -> {
            if (alIniciarPartida != null) {
                alIniciarPartida.run();
            }
        });

        footer.add(lblEstadoPie, BorderLayout.CENTER);
        footer.add(btnIniciarPartida, BorderLayout.EAST);
        return footer;
    }

    public void actualizarJugadoresEnSala(List<JugadorDTO> jugadores) {
        List<JugadorDTO> lista = jugadores != null ? jugadores : List.of();
        lblConteoJugadores.setText("Jugadores en sala: " + lista.size());
        panelListaJugadores.removeAll();

        if (lista.isEmpty()) {
            JPanel vacio = new JPanel(new GridBagLayout());
            vacio.setBackground(COLOR_TARJETA_CLARA);
            vacio.setBorder(BorderFactory.createLineBorder(COLOR_ARENA, 1));
            vacio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
            vacio.setPreferredSize(new Dimension(400, 76));
            JLabel lblVacio = new JLabel("Aún no hay jugadores conectados en la sala.");
            lblVacio.setFont(new Font("SansSerif", Font.ITALIC, 13));
            lblVacio.setForeground(COLOR_TEXTO_SUAVE);
            vacio.add(lblVacio);
            panelListaJugadores.add(vacio);
        } else {
            for (int i = 0; i < lista.size(); i++) {
                JugadorDTO jugador = lista.get(i);
                if (jugador != null) {
                    panelListaJugadores.add(crearTarjetaJugador(jugador, i));
                    panelListaJugadores.add(Box.createVerticalStrut(8));
                }
            }
        }
        panelListaJugadores.revalidate();
        panelListaJugadores.repaint();
    }

    private JPanel crearTarjetaJugador(JugadorDTO jugador, int indice) {
        JPanel tarjeta = new JPanel(new BorderLayout(14, 0));
        tarjeta.setBackground(COLOR_TARJETA_CLARA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ARENA, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);

        String nombre = (jugador.getNombre() == null || jugador.getNombre().isBlank())
                ? "Jugador"
                : jugador.getNombre().trim();
        String inicial = nombre.substring(0, 1).toUpperCase();

        JLabel avatar = new JLabel(inicial, SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(40, 40));
        avatar.setMinimumSize(new Dimension(40, 40));
        avatar.setOpaque(true);
        avatar.setBackground(COLORES_AVATAR[Math.floorMod(indice, COLORES_AVATAR.length)]);
        avatar.setForeground(COLOR_TARJETA_CLARA);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 16));
        avatar.setBorder(BorderFactory.createLineBorder(COLOR_TEXTO_SUAVE, 1));

        JPanel datos = new JPanel();
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        datos.setBackground(COLOR_TARJETA_CLARA);

        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblNombre.setForeground(COLOR_TEXTO_OSCURO);

        String detalle = jugador.getId() != null ? "ID #" + jugador.getId() : "Participante";
        JLabel lblDetalle = new JLabel(detalle);
        lblDetalle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDetalle.setForeground(COLOR_TEXTO_SUAVE);

        datos.add(lblNombre);
        datos.add(lblDetalle);

        JLabel badge = new JLabel(jugador.isActivo() ? "En sala" : "Conectado", SwingConstants.CENTER);
        badge.setFont(new Font("SansSerif", Font.BOLD, 12));
        badge.setForeground(COLOR_TEXTO_OSCURO);
        badge.setOpaque(true);
        badge.setBackground(COLOR_ARENA);
        badge.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setBackground(COLOR_TARJETA_CLARA);
        badgeWrap.add(badge);

        tarjeta.add(avatar, BorderLayout.WEST);
        tarjeta.add(datos, BorderLayout.CENTER);
        tarjeta.add(badgeWrap, BorderLayout.EAST);
        return tarjeta;
    }

    public void mostrarModalSolicitud(JugadorDTO solicitante) {
        if (solicitante == null) {
            cerrarModalSolicitud();
            return;
        }
        if (dialogoSolicitud != null && dialogoSolicitud.isVisible() && mismoSolicitante(solicitudMostrada, solicitante)) {
            return;
        }
        this.solicitudMostrada = solicitante;
        asegurarDialogoSolicitud();

        String nombre = (solicitante.getNombre() == null || solicitante.getNombre().isBlank())
                ? "Jugador desconocido"
                : solicitante.getNombre().trim();
        lblNombreSolicitanteModal.setText(nombre);
        String detalle = solicitante.getId() != null
                ? "ID #" + solicitante.getId() + " solicita unirse a la partida."
                : "Solicita unirse a la partida.";
        lblDetalleSolicitanteModal.setText(detalle);
        lblEstadoPie.setText("Solicitud pendiente de " + nombre + ".");

        dialogoSolicitud.pack();
        dialogoSolicitud.setLocationRelativeTo(this);
        if (!dialogoSolicitud.isVisible()) {
            dialogoSolicitud.setVisible(true);
        } else {
            dialogoSolicitud.toFront();
        }
    }

    public void onAprobarClick() {
        JugadorDTO objetivo = solicitudMostrada != null ? solicitudMostrada : modelo.getSolicitudPendiente();
        if (objetivo == null || objetivo.getId() == null) {
            cerrarModalSolicitud();
            return;
        }
        Long id = objetivo.getId();
        cerrarModalSolicitud();
        control.aprobarSolicitud(id);
    }

    public void onRechazarClick() {
        JugadorDTO objetivo = solicitudMostrada != null ? solicitudMostrada : modelo.getSolicitudPendiente();
        if (objetivo == null || objetivo.getId() == null) {
            cerrarModalSolicitud();
            return;
        }
        Long id = objetivo.getId();
        cerrarModalSolicitud();
        control.rechazarSolicitud(id);
    }

    @Override
    public void update(IModeloSalaEspera modelo) {
        if (modelo == null) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            actualizarJugadoresEnSala(modelo.getJugadoresEnSala());
            if (!esAnfitrion) {
                cerrarModalSolicitud();
                return;
            }
            JugadorDTO pendiente = modelo.getSolicitudPendiente();
            if (pendiente != null) {
                mostrarModalSolicitud(pendiente);
            } else {
                cerrarModalSolicitud();
                lblEstadoPie.setText("Listo para recibir solicitudes de ingreso.");
            }
        });
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible && esAnfitrion) {
            SwingUtilities.invokeLater(() -> {
                JugadorDTO pendiente = modelo.getSolicitudPendiente();
                if (isVisible() && pendiente != null) {
                    mostrarModalSolicitud(pendiente);
                }
            });
        } else if (!visible) {
            cerrarModalSolicitud();
        }
    }

    @Override
    public void dispose() {
        if (dialogoSolicitud != null) {
            dialogoSolicitud.dispose();
            dialogoSolicitud = null;
        }
        super.dispose();
    }

    private void asegurarDialogoSolicitud() {
        if (dialogoSolicitud != null) {
            return;
        }
        dialogoSolicitud = new JDialog(this, "Solicitud de ingreso", Dialog.ModalityType.MODELESS);
        dialogoSolicitud.setResizable(false);
        dialogoSolicitud.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        dialogoSolicitud.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                solicitudMostrada = null;
            }
        });

        JPanel contenido = new JPanel(new BorderLayout(0, 14));
        contenido.setBackground(COLOR_PANEL_PRINCIPAL);
        contenido.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_TEXTO_SUAVE, 2),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));
        contenido.setPreferredSize(new Dimension(380, 170));

        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBackground(COLOR_PANEL_PRINCIPAL);

        JLabel lblEncabezado = new JLabel("Nueva solicitud de ingreso");
        lblEncabezado.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblEncabezado.setForeground(COLOR_TEXTO_SUAVE);

        lblNombreSolicitanteModal = new JLabel("Jugador");
        lblNombreSolicitanteModal.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblNombreSolicitanteModal.setForeground(COLOR_TEXTO_OSCURO);

        lblDetalleSolicitanteModal = new JLabel("Solicita unirse a la partida.");
        lblDetalleSolicitanteModal.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblDetalleSolicitanteModal.setForeground(COLOR_TEXTO_SUAVE);

        cuerpo.add(lblEncabezado);
        cuerpo.add(Box.createVerticalStrut(6));
        cuerpo.add(lblNombreSolicitanteModal);
        cuerpo.add(Box.createVerticalStrut(4));
        cuerpo.add(lblDetalleSolicitanteModal);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setBackground(COLOR_PANEL_PRINCIPAL);

        JButton btnRechazar = new BotonLoteria("Rechazar", COLOR_BOTON_RECHAZAR, COLOR_TARJETA_CLARA);
        btnRechazar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnRechazar.setPreferredSize(new Dimension(112, 36));
        btnRechazar.addActionListener(e -> onRechazarClick());

        JButton btnAprobar = new BotonLoteria("Aprobar", COLOR_BOTON_APROBAR, COLOR_TARJETA_CLARA);
        btnAprobar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnAprobar.setPreferredSize(new Dimension(112, 36));
        btnAprobar.addActionListener(e -> onAprobarClick());

        botones.add(btnRechazar);
        botones.add(btnAprobar);

        contenido.add(cuerpo, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);
        dialogoSolicitud.setContentPane(contenido);
    }

    private void cerrarModalSolicitud() {
        solicitudMostrada = null;
        if (dialogoSolicitud != null) {
            dialogoSolicitud.setVisible(false);
        }
    }

    private static boolean mismoSolicitante(JugadorDTO actual, JugadorDTO nuevo) {
        if (actual == null || nuevo == null) {
            return false;
        }
        if (actual.getId() != null && nuevo.getId() != null) {
            return actual.getId().equals(nuevo.getId());
        }
        return Objects.equals(actual.getNombre(), nuevo.getNombre());
    }

    private static final class BotonLoteria extends JButton {

        private BotonLoteria(String texto, Color fondo, Color textoColor) {
            super(texto);
            setBackground(fondo);
            setForeground(textoColor);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color base = getBackground() != null ? getBackground() : COLOR_TEXTO_OSCURO;
            Color fondo = base;
            if (!isEnabled()) {
                fondo = COLOR_ARENA;
            } else if (getModel().isPressed()) {
                fondo = base.darker();
            } else if (getModel().isRollover()) {
                fondo = base.brighter();
            }

            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

            String texto = getText();
            if (texto != null) {
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(texto)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(isEnabled() ? getForeground() : COLOR_TEXTO_SUAVE);
                g2.drawString(texto, x, y);
            }
            g2.dispose();
        }
    }
}
