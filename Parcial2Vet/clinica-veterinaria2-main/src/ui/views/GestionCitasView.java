package ui.views;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import model.Cita;
import model.EstadoCita;
import model.Usuario;
import model.Mascota;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.UUID;

public class GestionCitasView extends JFrame {

    public static class UsuarioItem {
        private Usuario usuario;
        public UsuarioItem(Usuario usuario) { this.usuario = usuario; }
        public Usuario getUsuario() { return usuario; }
        @Override public String toString() { 
            return (usuario != null) ? usuario.getNombre() : "Seleccionar..."; 
        }
    }

    public static class MascotaItem {
        private Mascota mascota;
        public MascotaItem(Mascota mascota) { this.mascota = mascota; }
        public Mascota getMascota() { return mascota; }
        @Override public String toString() { 
            return (mascota != null) ? mascota.getNombre() : "Seleccionar..."; 
        }
    }
    
    
    private static final String FILTRO_NADA = "Card con nada";
    private static final String FILTRO_FECHA = "Card con filtro Fecha";
    private static final String FILTRO_MEDICO = "Card con filtro Medico";
    private static final String FILTRO_ESTADO = "Card con filtro Estado";

    
    private JTable tableCitas;
    private DefaultTableModel tableModel;

    
    private JTextField txtFecha; // Formato YYYY-MM-DD
    private JTextField txtHora;  // Formato HH:MM
    private JComboBox<UsuarioItem> comboMedicosForm; 
    private JComboBox<MascotaItem> comboMascotasForm; 
    private JTextField txtMotivo;
    private JButton btnAgendar;

    
    private JComboBox<String> comboFiltroTipo;
    private JPanel panelFiltroDinamico; 
    private CardLayout cardLayoutFiltro;
    
    
    private JTextField txtFiltroFecha;
    private JComboBox<UsuarioItem> comboFiltroMedico;
    private JComboBox<EstadoCita> comboFiltroEstado;
    
    private JButton btnFiltrar;
    
    
    private JButton btnCancelar;
    private JButton btnReprogramar;

    public GestionCitasView() {
        setTitle("Gestión de Citas (RF5) - V2 Estética");
        setSize(1200, 700); 
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "Agendar Nueva Cita", TitledBorder.LEFT, TitledBorder.TOP));
        panelFormulario.setMinimumSize(new Dimension(350, 0)); // Ancho mínimo
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Márgenes
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Fila 0: Fecha
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.1;
        panelFormulario.add(new JLabel("Fecha (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.9;
        txtFecha = new JTextField(10);
        panelFormulario.add(txtFecha, gbc);
        
        // Fila 1: Hora
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(new JLabel("Hora (HH:MM):"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        txtHora = new JTextField(5);
        panelFormulario.add(txtHora, gbc);

        // Fila 2: Médico
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Médico:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        comboMedicosForm = new JComboBox<>();
        panelFormulario.add(comboMedicosForm, gbc);

        // Fila 3: Mascota
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(new JLabel("Mascota:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        comboMascotasForm = new JComboBox<>();
        panelFormulario.add(comboMascotasForm, gbc);

        // Fila 4: Motivo
        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulario.add(new JLabel("Motivo:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        txtMotivo = new JTextField(15);
        panelFormulario.add(txtMotivo, gbc);

        // Fila 5: Botón
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        btnAgendar = new JButton("Agendar Cita");
        panelFormulario.add(btnAgendar, gbc);

        // Relleno para que todo se vaya hacia arriba
        gbc.gridy = 6; gbc.weighty = 1.0;
        panelFormulario.add(new JLabel(""), gbc);

        // --- 2. Panel Derecho: Tabla y Filtros ---
        JPanel panelDerecho = new JPanel(new BorderLayout());

        // 2.A Panel de Filtros (Norte)
        JPanel panelFiltros = new JPanel(new BorderLayout());
        panelFiltros.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "Filtros de Búsqueda", TitledBorder.LEFT, TitledBorder.TOP));

        JPanel panelSeleccionFiltro = new JPanel(); // FlowLayout por defecto
        panelSeleccionFiltro.add(new JLabel("Filtrar por:"));
        
        comboFiltroTipo = new JComboBox<>(new String[]{
            "Mostrar Todas", 
            "Fecha", 
            "Médico", 
            "Estado"
        });
        panelSeleccionFiltro.add(comboFiltroTipo);
        
        // Panel Dinámico con CardLayout
        cardLayoutFiltro = new CardLayout();
        panelFiltroDinamico = new JPanel(cardLayoutFiltro);
        
        txtFiltroFecha = new JTextField(10);
        comboFiltroMedico = new JComboBox<>();
        comboFiltroEstado = new JComboBox<>(EstadoCita.values());
        
        panelFiltroDinamico.add(new JPanel(), FILTRO_NADA); // Tarjeta vacía
        panelFiltroDinamico.add(txtFiltroFecha, FILTRO_FECHA);
        panelFiltroDinamico.add(comboFiltroMedico, FILTRO_MEDICO);
        panelFiltroDinamico.add(comboFiltroEstado, FILTRO_ESTADO);
        
        panelSeleccionFiltro.add(panelFiltroDinamico);
        
        btnFiltrar = new JButton("Buscar");
        panelSeleccionFiltro.add(btnFiltrar);
        
        panelFiltros.add(panelSeleccionFiltro, BorderLayout.CENTER);
        panelDerecho.add(panelFiltros, BorderLayout.NORTH);

        // 2.B Panel de Tabla (Centro)
        String[] columnNames = {"ID Cita", "Fecha", "Hora", "Medico", "Mascota", "Motivo", "Estado"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableCitas = new JTable(tableModel);
        JScrollPane scrollTabla = new JScrollPane(tableCitas);
        scrollTabla.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "Agenda", TitledBorder.LEFT, TitledBorder.TOP));
        panelDerecho.add(scrollTabla, BorderLayout.CENTER);

        // 2.C Panel de Acciones (Sur)
        JPanel panelAcciones = new JPanel();
        panelAcciones.setBorder(BorderFactory.createEtchedBorder());
        btnCancelar = new JButton("Cancelar Cita Seleccionada");
        btnReprogramar = new JButton("Reprogramar Cita Seleccionada");
        panelAcciones.add(btnCancelar);
        panelAcciones.add(btnReprogramar);
        panelDerecho.add(panelAcciones, BorderLayout.SOUTH);

        // --- 3. JSplitPane (Contenedor principal) ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelFormulario, panelDerecho);
        splitPane.setDividerLocation(380); // Ancho inicial del panel izquierdo
        add(splitPane, BorderLayout.CENTER);
    }

    
    public String getFecha() { return txtFecha.getText(); }
    public String getHora() { return txtHora.getText(); }
    public String getMotivo() { return txtMotivo.getText(); }
    public UsuarioItem getSelectedMedicoForm() { return (UsuarioItem) comboMedicosForm.getSelectedItem(); }
    public MascotaItem getSelectedMascotaForm() { return (MascotaItem) comboMascotasForm.getSelectedItem(); }
    
    
    public String getFiltroTipo() { return (String) comboFiltroTipo.getSelectedItem(); }
    public String getFiltroFecha() { return txtFiltroFecha.getText(); }
    public UsuarioItem getSelectedFiltroMedico() { return (UsuarioItem) comboFiltroMedico.getSelectedItem(); }
    public EstadoCita getFiltroEstado() { return (EstadoCita) comboFiltroEstado.getSelectedItem(); }
    
    public String getCitaIdFromSelectedRow() {
        int row = tableCitas.getSelectedRow();
        if (row == -1) return null;
        return tableModel.getValueAt(row, 0).toString(); // ID está en Columna 0
    }

    
    public void setMedicosFormulario(List<Usuario> medicos) {
        comboMedicosForm.removeAllItems();
        comboMedicosForm.addItem(new UsuarioItem(null)); // Opción "Seleccionar..."
        for (Usuario medico : medicos) {
            comboMedicosForm.addItem(new UsuarioItem(medico));
        }
    }
    
    public void setMascotasFormulario(List<Mascota> mascotas) {
        comboMascotasForm.removeAllItems();
        comboMascotasForm.addItem(new MascotaItem(null)); // Opción "Seleccionar..."
        for (Mascota mascota : mascotas) {
            comboMascotasForm.addItem(new MascotaItem(mascota));
        }
    }
    
    public void setMedicosFiltro(List<Usuario> medicos) {
        comboFiltroMedico.removeAllItems();
        comboFiltroMedico.addItem(new UsuarioItem(null)); // Opción "Seleccionar..."
        for (Usuario medico : medicos) {
            comboFiltroMedico.addItem(new UsuarioItem(medico));
        }
    }

    public void setCitas(List<Cita> citas, java.util.function.Function<UUID, String> medicoResolver, java.util.function.Function<UUID, String> mascotaResolver) {
        tableModel.setRowCount(0); // Limpiar tabla
        for (Cita cita : citas) {
            tableModel.addRow(new Object[]{
                cita.getId().toString(),
                cita.getFecha().toString(),
                cita.getHora().toString(),
                medicoResolver.apply(cita.getMedicoId()),
                mascotaResolver.apply(cita.getMascotaId()),
                cita.getMotivo(),
                cita.getEstado().toString()
            });
        }
    }
    
    
    public void mostrarTarjetaFiltro(String tipo) {
        switch (tipo) {
            case "Fecha":
                cardLayoutFiltro.show(panelFiltroDinamico, FILTRO_FECHA);
                break;
            case "Médico":
                cardLayoutFiltro.show(panelFiltroDinamico, FILTRO_MEDICO);
                break;
            case "Estado":
                cardLayoutFiltro.show(panelFiltroDinamico, FILTRO_ESTADO);
                break;
            default: // "Mostrar Todas"
                cardLayoutFiltro.show(panelFiltroDinamico, FILTRO_NADA);
                break;
        }
    }

    
    public void addAgendarListener(ActionListener l) { btnAgendar.addActionListener(l); }
    public void addCancelarListener(ActionListener l) { btnCancelar.addActionListener(l); }
    public void addReprogramarListener(ActionListener l) { btnReprogramar.addActionListener(l); }
    
    
    public void addFiltroTipoListener(ActionListener l) { comboFiltroTipo.addActionListener(l); }
    public void addFiltrarListener(ActionListener l) { btnFiltrar.addActionListener(l); }
    
    public void mostrarMensaje(String msg, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, msg, titulo, tipo);
    }
    
    
    public void limpiarFormulario() {
        txtFecha.setText("");
        txtHora.setText("");
        txtMotivo.setText("");
        comboMedicosForm.setSelectedIndex(0);
        comboMascotasForm.setSelectedIndex(0);
    }
}