package org.arboles;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main extends JFrame {
    // ── Colores del sistema ──────────────────────────────────
    private static final Color COLOR_FONDO       = new Color(245, 245, 250);
    private static final Color COLOR_PRIMARIO    = new Color(63, 81, 181);
    private static final Color COLOR_EXITO       = new Color(56, 142, 60);
    private static final Color COLOR_ADVERTENCIA = new Color(245, 124, 0);
    private static final Color COLOR_ENCABEZADO  = new Color(40, 53, 147);
    private static final Color COLOR_FILA_PAR    = new Color(232, 234, 246);
    private static final Color COLOR_DESTACADO   = new Color(255, 243, 224);

    // ── Componentes globales ─────────────────────────────────
    private JTabbedPane tabbedPane;

    // --- Pestaña 1: Simulación ---
    private JTextField[] camposStock = new JTextField[6];
    private JTextField   campoDias;
    private JTable       tablaSimulacion;
    private DefaultTableModel modeloTabla;
    private JProgressBar barraProgreso;
    private JButton      btnSimular;
    private JLabel       lblEstado;

    // --- Pestaña 2: Resultados ---
    private JTable       tablaResultados;
    private DefaultTableModel modeloResultados;
    private JLabel       lblMasVendido;
    private JLabel       lblTiempoNanos;
    private JLabel       lblTiempoMillis;
    private JLabel       lblMemoriaAntes;
    private JLabel       lblMemoriaDespues;
    private JLabel       lblMemoriaConsumida;
    // --- Pestaña 3: Búsquedas ---
    private JComboBox<String> comboLineal;
    private JComboBox<String> comboBinaria;
    private JTextArea         logLineal;
    private JTextArea         logBinaria;
    private JLabel[]          cajasLineal;
    private JLabel[]          cajasBinaria;
    private JLabel            lblTiempoLineal;
    private JLabel            lblTiempoBinaria;
    private JLabel            lblComparacionLineal;
    private JLabel            lblComparacionBinaria;
    // ── Estado del sistema ───────────────────────────────────
    private Inventario           inventario;
    private SimuladosProbabilidad simulador;
    private MedidorRendimiento    medidor;
    private boolean              simulacionRealizada = false;
    // ============================================================
    //  CONSTRUCTOR
    // ============================================================
    public Main() {
        setTitle("Sistema de Ventas — Tienda de Dulces");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setBackground(COLOR_FONDO);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabbedPane.addTab(" Simulación",  construirPestanaSimulacion());
        tabbedPane.addTab(" Resultados",  construirPestanaResultados());
        tabbedPane.addTab(" Búsquedas",   construirPestanaBusquedas());

        add(tabbedPane);
        setVisible(true);
    }
    //  PESTAÑA 1 — SIMULACIÓN
    private JPanel construirPestanaSimulacion() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        //  Título
        JLabel titulo = new JLabel("Ingrese el stock de cada producto y los días a simular");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titulo.setForeground(COLOR_ENCABEZADO);
        panel.add(titulo, BorderLayout.NORTH);
        //  Panel central: formulario izquierda + tabla derecha ──
        JPanel centro = new JPanel(new GridLayout(1, 2, 15, 0));
        centro.setBackground(COLOR_FONDO);
        // Formulario de stock
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_PRIMARIO, 1),
                "Configuración inicial",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), COLOR_PRIMARIO));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.anchor = GridBagConstraints.WEST;

        for (int i = 0; i < Inventario.NOMBRES_FIJOS.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            JLabel lbl = new JLabel(Inventario.NOMBRES_FIJOS[i] + ":");
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            formPanel.add(lbl, gbc);

            gbc.gridx = 1;
            camposStock[i] = new JTextField("100", 6);
            camposStock[i].setFont(new Font("Segoe UI", Font.PLAIN, 13));
            formPanel.add(camposStock[i], gbc);
        }
        // Campo de días
        gbc.gridx = 0;
        gbc.gridy = 6;
        JLabel lblDias = new JLabel("Días a simular:");
        lblDias.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDias.setForeground(COLOR_PRIMARIO);
        formPanel.add(lblDias, gbc);

        gbc.gridx = 1;
        campoDias = new JTextField("100", 6);
        campoDias.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(campoDias, gbc);

        centro.add(formPanel);
        // Tabla en vivo
        String[] columnas = {"Producto", "Stock Inicial", "Stock Actual", "Ventas"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaSimulacion = new JTable(modeloTabla);
        tablaSimulacion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaSimulacion.setRowHeight(28);
        tablaSimulacion.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaSimulacion.getTableHeader().setBackground(COLOR_PRIMARIO);
        tablaSimulacion.getTableHeader().setForeground(Color.BLACK);
        tablaSimulacion.setGridColor(new Color(200, 200, 220));
        aplicarColorFilas(tablaSimulacion);

        JScrollPane scrollTabla = new JScrollPane(tablaSimulacion);
        scrollTabla.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_PRIMARIO, 1),
                "Estado en tiempo real",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), COLOR_PRIMARIO));
        centro.add(scrollTabla);
        panel.add(centro, BorderLayout.CENTER);
        // ── Panel inferior: barra de progreso + botón ──
        JPanel inferior = new JPanel(new BorderLayout(8, 5));
        inferior.setBackground(COLOR_FONDO);

        barraProgreso = new JProgressBar(0, 100);
        barraProgreso.setStringPainted(true);
        barraProgreso.setString("Esperando simulación...");
        barraProgreso.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        barraProgreso.setForeground(COLOR_PRIMARIO);
        inferior.add(barraProgreso, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(COLOR_FONDO);

        lblEstado = new JLabel(" ");
        lblEstado.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblEstado.setForeground(COLOR_PRIMARIO);
        btnPanel.add(lblEstado);

        btnSimular = new JButton(" Iniciar Simulación");
        btnSimular.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSimular.setBackground(COLOR_PRIMARIO);
        btnSimular.setForeground(Color.BLACK);
        btnSimular.setFocusPainted(false);
        btnSimular.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btnSimular.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSimular.addActionListener(e -> iniciarSimulacion());
        btnPanel.add(btnSimular);

        inferior.add(btnPanel, BorderLayout.EAST);
        panel.add(inferior, BorderLayout.SOUTH);

        return panel;
    }
    //  PESTAÑA 2 — RESULTADOS
    private JPanel construirPestanaResultados() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        // ── Producto más vendido ──
        lblMasVendido = new JLabel("  —  Ejecuta la simulación primero");
        lblMasVendido.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblMasVendido.setForeground(COLOR_ADVERTENCIA);
        lblMasVendido.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(lblMasVendido, BorderLayout.NORTH);
        // ── Tabla de probabilidades ──
        String[] cols = {"Producto", "Ventas Acumuladas", "Probabilidad", "Porcentaje"};
        modeloResultados = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaResultados = new JTable(modeloResultados);
        tablaResultados.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaResultados.setRowHeight(30);
        tablaResultados.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaResultados.getTableHeader().setBackground(COLOR_ENCABEZADO);
        tablaResultados.getTableHeader().setForeground(Color.BLACK);
        tablaResultados.setGridColor(new Color(200, 200, 220));
        aplicarColorFilas(tablaResultados);

        JScrollPane scrollRes = new JScrollPane(tablaResultados);
        scrollRes.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_ENCABEZADO, 1),
                "Probabilidades de venta por producto",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), COLOR_ENCABEZADO));
        panel.add(scrollRes, BorderLayout.CENTER);
        // ── Panel de rendimiento ──
        JPanel rendPanel = new JPanel(new GridLayout(2, 3, 10, 8));
        rendPanel.setBackground(Color.WHITE);
        rendPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_PRIMARIO, 1),
                "Rendimiento computacional",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), COLOR_PRIMARIO));

        lblTiempoNanos      = crearTarjetaMetrica("Tiempo (ns)",    "—");
        lblTiempoMillis     = crearTarjetaMetrica("Tiempo (ms)",    "—");
        lblMemoriaAntes     = crearTarjetaMetrica("RAM antes",      "—");
        lblMemoriaDespues   = crearTarjetaMetrica("RAM después",    "—");
        lblMemoriaConsumida = crearTarjetaMetrica("RAM consumida",  "—");

        rendPanel.add(lblTiempoNanos);
        rendPanel.add(lblTiempoMillis);
        rendPanel.add(lblMemoriaAntes);
        rendPanel.add(lblMemoriaDespues);
        rendPanel.add(lblMemoriaConsumida);
        rendPanel.add(new JLabel(""));

        panel.add(rendPanel, BorderLayout.SOUTH);
        return panel;
    }
    //  PESTAÑA 3 — BÚSQUEDAS
    private JPanel construirPestanaBusquedas() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(construirPanelBusquedaLineal());
        panel.add(construirPanelBusquedaBinaria());
        return panel;
    }

    private JPanel construirPanelBusquedaLineal() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_ADVERTENCIA, 1),
                "Búsqueda Lineal  —  O(n)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), COLOR_ADVERTENCIA));

        // Descripción
        JLabel desc = new JLabel("<html>Recorre uno por uno sin necesitar orden previo</html>");
        desc.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        desc.setForeground(new Color(100, 100, 100));
        desc.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        panel.add(desc, BorderLayout.NORTH);

        // Cajas visuales de productos (sin orden) — GridLayout para mostrar los 6
        JPanel cajasPanel = new JPanel(new GridLayout(1, 6, 4, 0));
        cajasPanel.setBackground(new Color(250, 250, 255));
        cajasPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 240)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        cajasLineal = new JLabel[6];
        for (int i = 0; i < 6; i++) {
            cajasLineal[i] = crearCajaProducto(Inventario.NOMBRES_FIJOS[i]);
            cajasPanel.add(cajasLineal[i]);
        }

        // Centro: cajas + log
        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.setBackground(Color.WHITE);
        centro.add(cajasPanel, BorderLayout.NORTH);

        logLineal = new JTextArea(6, 20);
        logLineal.setEditable(false);
        logLineal.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logLineal.setBackground(new Color(248, 248, 252));
        logLineal.setForeground(new Color(40, 40, 80));
        centro.add(new JScrollPane(logLineal), BorderLayout.CENTER);

        // Stats
        lblTiempoLineal      = new JLabel("Tiempo: —");
        lblComparacionLineal = new JLabel("Comparaciones: —");
        lblTiempoLineal.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblComparacionLineal.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        JPanel statsL = new JPanel(new GridLayout(2, 1, 2, 2));
        statsL.setBackground(Color.WHITE);
        statsL.add(lblTiempoLineal);
        statsL.add(lblComparacionLineal);
        centro.add(statsL, BorderLayout.SOUTH);
        panel.add(centro, BorderLayout.CENTER);

        // Selector + botón
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        ctrl.setBackground(Color.WHITE);
        comboLineal = new JComboBox<>(Inventario.NOMBRES_FIJOS);
        comboLineal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton btnLineal = new JButton(" Buscar");
        btnLineal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLineal.setBackground(COLOR_ADVERTENCIA);
        btnLineal.setForeground(Color.BLACK);
        btnLineal.setFocusPainted(false);
        btnLineal.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        btnLineal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLineal.addActionListener(e -> ejecutarBusquedaLineal());
        ctrl.add(new JLabel("Buscar:"));
        ctrl.add(comboLineal);
        ctrl.add(btnLineal);
        panel.add(ctrl, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel construirPanelBusquedaBinaria() {
        // Lista ordenada para binaria
        String[] ordenados = Inventario.NOMBRES_FIJOS.clone();
        java.util.Arrays.sort(ordenados, String.CASE_INSENSITIVE_ORDER);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_EXITO, 1),
                "Búsqueda Binaria  —  O(log n)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), COLOR_EXITO));

        JLabel desc = new JLabel("<html>Lista ordenada alfabéticamente. Divide a la mitad en cada paso.</html>");
        desc.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        desc.setForeground(new Color(100, 100, 100));
        desc.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        panel.add(desc, BorderLayout.NORTH);

        JPanel cajasPanel = new JPanel(new GridLayout(1, 6, 4, 0));
        cajasPanel.setBackground(new Color(248, 255, 248));
        cajasPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 230, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        cajasBinaria = new JLabel[6];
        for (int i = 0; i < 6; i++) {
            cajasBinaria[i] = crearCajaProducto(ordenados[i]);
            cajasPanel.add(cajasBinaria[i]);
        }

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.setBackground(Color.WHITE);
        centro.add(cajasPanel, BorderLayout.NORTH);

        logBinaria = new JTextArea(6, 20);
        logBinaria.setEditable(false);
        logBinaria.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logBinaria.setBackground(new Color(248, 252, 248));
        logBinaria.setForeground(new Color(20, 60, 20));
        centro.add(new JScrollPane(logBinaria), BorderLayout.CENTER);

        lblTiempoBinaria      = new JLabel("Tiempo: —");
        lblComparacionBinaria = new JLabel("Comparaciones: —");
        lblTiempoBinaria.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblComparacionBinaria.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        JPanel statsB = new JPanel(new GridLayout(2, 1, 2, 2));
        statsB.setBackground(Color.WHITE);
        statsB.add(lblTiempoBinaria);
        statsB.add(lblComparacionBinaria);
        centro.add(statsB, BorderLayout.SOUTH);
        panel.add(centro, BorderLayout.CENTER);

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        ctrl.setBackground(Color.WHITE);
        comboBinaria = new JComboBox<>(ordenados);
        comboBinaria.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton btnBinaria = new JButton(" Buscar");
        btnBinaria.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBinaria.setBackground(COLOR_EXITO);
        btnBinaria.setForeground(Color.BLACK);
        btnBinaria.setFocusPainted(false);
        btnBinaria.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        btnBinaria.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBinaria.addActionListener(e -> ejecutarBusquedaBinaria());
        ctrl.add(new JLabel("Buscar:"));
        ctrl.add(comboBinaria);
        ctrl.add(btnBinaria);
        panel.add(ctrl, BorderLayout.SOUTH);

        return panel;
    }

    // ============================================================
    //  LÓGICA DE SIMULACIÓN
    // ============================================================
    private void iniciarSimulacion() {
        // Validar entradas
        int[] stocks = new int[6];
        try {
            for (int i = 0; i < 6; i++) {
                stocks[i] = Integer.parseInt(camposStock[i].getText().trim());
                if (stocks[i] <= 0) throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese valores numéricos positivos para el stock.",
                    "Error de entrada", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int dias;
        try {
            dias = Integer.parseInt(campoDias.getText().trim());
            if (dias <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese un número válido de días (mayor a 0).",
                    "Error de entrada", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Preparar sistema
        final int[] stocksIniciales = stocks.clone();
        inventario = new Inventario(stocks);
        medidor    = new MedidorRendimiento();
        DemandaAleatoria demanda = new DemandaAleatoria();
        simulador = new SimuladosProbabilidad(inventario, demanda, dias);

        // Llenar tabla con estado inicial
        modeloTabla.setRowCount(0);
        for (int i = 0; i < Inventario.NOMBRES_FIJOS.length; i++) {
            modeloTabla.addRow(new Object[]{
                    Inventario.NOMBRES_FIJOS[i],
                    stocks[i], stocks[i], 0
            });
        }

        btnSimular.setEnabled(false);
        lblEstado.setText("Simulando...");
        barraProgreso.setValue(0);
        barraProgreso.setString("0%");

        // Correr en hilo separado para no congelar la UI
        SwingWorker<Void, int[]> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                medidor.iniciar();

                simulador.setListener(new SimuladosProbabilidad.ProgresoListener() {
                    @Override
                    public void onDiaSimulado(int dia, int total, List<Producto> productos) {
                        int[] datos = new int[productos.size() * 2 + 1];
                        datos[0] = (int) ((dia * 100.0) / total);
                        for (int i = 0; i < productos.size(); i++) {
                            datos[1 + i * 2]     = productos.get(i).getStock();
                            datos[1 + i * 2 + 1] = productos.get(i).getVentasAcumuladas();
                        }
                        publish(datos);
                    }
                    @Override
                    public void onSimulacionTerminada(List<Producto> productos) {}
                });

                simulador.simular();
                medidor.detener();
                return null;
            }
            @Override
            protected void process(java.util.List<int[]> chunks) {
                int[] ultimo = chunks.get(chunks.size() - 1);
                int progreso = ultimo[0];
                barraProgreso.setValue(progreso);
                barraProgreso.setString(progreso + "%");

                List<Producto> productos = inventario.getProductos();
                for (int i = 0; i < productos.size(); i++) {
                    modeloTabla.setValueAt(ultimo[1 + i * 2],     i, 2);
                    modeloTabla.setValueAt(ultimo[1 + i * 2 + 1], i, 3);
                }
            }
            @Override
            protected void done() {
                barraProgreso.setValue(100);
                barraProgreso.setString("¡Completado!");
                lblEstado.setText("Simulación terminada ✓");
                btnSimular.setEnabled(true);
                simulacionRealizada = true;
                actualizarResultados(stocksIniciales);
                tabbedPane.setSelectedIndex(1);
            }
        };
        worker.execute();
    }
    //  ACTUALIZAR PESTAÑA 2 — RESULTADOS
    private void actualizarResultados(int[] stocksIniciales) {
        modeloResultados.setRowCount(0);
        List<Producto> productos = inventario.getProductos();
        Producto masVendido = simulador.productoMasVendido();
        for (Producto p : productos) {
            double prob = simulador.calcularProbabilidad(p);
            boolean esMejor = p.getNombre().equals(masVendido.getNombre());
            modeloResultados.addRow(new Object[]{
                    (esMejor ? " " : "") + p.getNombre(),
                    p.getVentasAcumuladas(),
                    String.format("%.4f", prob),
                    String.format("%.2f%%", prob * 100)
            });
        }
        // Destacar fila del más vendido
        tablaResultados.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                String nombre = (String) table.getValueAt(row, 0);
                if (nombre != null && nombre.startsWith("")) {
                    c.setBackground(COLOR_DESTACADO);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : COLOR_FILA_PAR);
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                }
                return c;
            }
        });
        lblMasVendido.setText("  Más vendido: " + masVendido.getNombre()
                + "  (" + masVendido.getVentasAcumuladas() + " unidades)");
        // Rendimiento
        lblTiempoNanos.setText(String.format("<html><b>%,d</b><br><small>ns</small></html>",
                medidor.getTiempoNanos()));
        lblTiempoMillis.setText(String.format("<html><b>%.4f</b><br><small>ms</small></html>",
                medidor.getTiempoMillis()));
        lblMemoriaAntes.setText(String.format("<html><b>%.2f MB</b><br><small>RAM antes</small></html>",
                medidor.getMemoriaAntesMB()));
        lblMemoriaDespues.setText(String.format("<html><b>%.2f MB</b><br><small>RAM después</small></html>",
                medidor.getMemoriaDespuesMB()));
        lblMemoriaConsumida.setText(String.format("<html><b>%.2f MB</b><br><small>RAM consumida</small></html>",
                medidor.getMemoriaConsumidaMB()));
    }
    //  BÚSQUEDA LINEAL — animación paso a paso
    private void ejecutarBusquedaLineal() {
        if (!validarInventarioParaBusqueda()) return;
        String buscar = (String) comboLineal.getSelectedItem();
        logLineal.setText("");
        resetearCajas(cajasLineal);
        ResultadoBusqueda resultado = inventario.buscarLineal(buscar);
        List<String> pasos = resultado.getPasos();
        // Animar paso a paso con Timer
        final int[] idx = {0};
        final int[] cajIdx = {0};
        Timer timer = new Timer(600, null);
        timer.addActionListener(e -> {
            if (idx[0] < pasos.size()) {
                String paso = pasos.get(idx[0]);
                logLineal.append(paso + "\n");
                logLineal.setCaretPosition(logLineal.getDocument().getLength());
                // Colorear caja según estado
                if (cajIdx[0] < cajasLineal.length) {
                    if (paso.contains("✓")) {
                        cajasLineal[cajIdx[0]].setBackground(new Color(200, 230, 200));
                        cajasLineal[cajIdx[0]].setBorder(BorderFactory.createLineBorder(COLOR_EXITO, 2));
                    } else if (paso.startsWith("Paso")) {
                        cajasLineal[cajIdx[0]].setBackground(new Color(255, 243, 205));
                        cajasLineal[cajIdx[0]].setBorder(BorderFactory.createLineBorder(COLOR_ADVERTENCIA, 2));
                        if (idx[0] + 1 < pasos.size() && !pasos.get(idx[0]+1).contains("✓")) {
                            cajIdx[0]++;
                        }
                    }
                }
                idx[0]++;
            } else {
                ((Timer) e.getSource()).stop();
                lblTiempoLineal.setText("Tiempo: " + String.format("%,d", resultado.getTiempoNanos()) + " ns");
                lblComparacionLineal.setText("Comparaciones: " + resultado.getComparaciones()
                        + " de " + Inventario.NOMBRES_FIJOS.length);
            }
        });
        timer.start();
    }
    //  BÚSQUEDA BINARIA — animación paso a paso
    private void ejecutarBusquedaBinaria() {
        if (!validarInventarioParaBusqueda()) return;

        String buscar = (String) comboBinaria.getSelectedItem();
        logBinaria.setText("Lista ordenada alfabéticamente:\n");
        resetearCajas(cajasBinaria);
        ResultadoBusqueda resultado = inventario.buscarBinaria(buscar);
        List<String> pasos = resultado.getPasos();
        List<Producto> ordenados = inventario.getProductosOrdenados();
        // Construir mapa nombre → índice en cajasBinaria
        final int[] idx = {0};
        int[] cajaMedio = {-1};
        Timer timer = new Timer(800, null);
        timer.addActionListener(e -> {
            if (idx[0] < pasos.size()) {
                String paso = pasos.get(idx[0]);
                logBinaria.append(paso + "\n");
                logBinaria.setCaretPosition(logBinaria.getDocument().getLength());
                // Colorear cajas
                if (paso.startsWith("Paso")) {
                    // Extraer nombre del medio del log
                    int q1 = paso.indexOf('"');
                    int q2 = paso.indexOf('"', q1 + 1);
                    if (q1 >= 0 && q2 > q1) {
                        String nombreMedio = paso.substring(q1 + 1, q2);
                        for (int k = 0; k < ordenados.size(); k++) {
                            if (ordenados.get(k).getNombre().equalsIgnoreCase(nombreMedio)) {
                                resetearCajas(cajasBinaria); // limpiar antes
                                cajasBinaria[k].setBackground(new Color(210, 230, 255));
                                cajasBinaria[k].setBorder(BorderFactory.createLineBorder(COLOR_PRIMARIO, 2));
                                cajaMedio[0] = k;
                                break;
                            }
                        }
                    }
                } else if (paso.contains("✓")) {
                    if (cajaMedio[0] >= 0) {
                        cajasBinaria[cajaMedio[0]].setBackground(new Color(200, 230, 200));
                        cajasBinaria[cajaMedio[0]].setBorder(BorderFactory.createLineBorder(COLOR_EXITO, 2));
                    }
                } else if (paso.contains("mitad derecha") || paso.contains("mitad izquierda")) {
                    // Atenuar descartados
                    String dir = paso.contains("derecha") ? "derecha" : "izquierda";
                    for (int k = 0; k < cajasBinaria.length; k++) {
                        boolean esDescartado = dir.equals("izquierda")
                                ? k < cajaMedio[0]
                                : k > cajaMedio[0];
                        if (esDescartado) {
                            cajasBinaria[k].setBackground(new Color(220, 220, 220));
                            cajasBinaria[k].setForeground(new Color(160, 160, 160));
                            cajasBinaria[k].setBorder(BorderFactory.createLineBorder(
                                    new Color(180, 180, 180), 1));
                        }
                    }
                }
                idx[0]++;
            } else {
                ((Timer) e.getSource()).stop();
                lblTiempoBinaria.setText("Tiempo: " + String.format("%,d", resultado.getTiempoNanos()) + " ns");
                lblComparacionBinaria.setText("Comparaciones: " + resultado.getComparaciones()
                        + " de " + Inventario.NOMBRES_FIJOS.length);
            }
        });
        timer.start();
    }
    //  UTILIDADES
    private boolean validarInventarioParaBusqueda() {
        if (inventario == null) {
            // Crear inventario temporal con stock 100 para demostración
            int[] stocks = new int[6];
            java.util.Arrays.fill(stocks, 100);
            inventario = new Inventario(stocks);
        }
        return true;
    }
    private JLabel crearCajaProducto(String nombre) {
        JLabel lbl = new JLabel("<html><center>" + nombre + "</center></html>",
                SwingConstants.CENTER);
        lbl.setPreferredSize(new Dimension(70, 44));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lbl.setOpaque(true);
        lbl.setBackground(new Color(240, 240, 248));
        lbl.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 210), 1));
        lbl.setForeground(new Color(40, 40, 80));
        return lbl;
    }
    private void resetearCajas(JLabel[] cajas) {
        for (JLabel c : cajas) {
            c.setBackground(new Color(240, 240, 248));
            c.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 210), 1));
            c.setForeground(new Color(40, 40, 80));
        }
    }
    private JLabel crearTarjetaMetrica(String etiqueta, String valor) {
        JLabel lbl = new JLabel("<html><center><small>" + etiqueta
                + "</small><br><b>" + valor + "</b></center></html>",
                SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setOpaque(true);
        lbl.setBackground(COLOR_FILA_PAR);
        lbl.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 220), 1));
        return lbl;
    }
    private void aplicarColorFilas(JTable tabla) {
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                        t, value, sel, focus, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : COLOR_FILA_PAR);
                return c;
            }
        });
    }
    //  MAIN
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(Main::new);
    }
}