package ui.controllers;

import model.Cita;
import model.EstadoCita;
import model.Rol;
import model.Usuario;
import services.CitaService;
import services.MascotaService;
import services.UsuarioService;
import ui.views.GestionCitasView;
import ui.views.GestionCitasView.MascotaItem;
import ui.views.GestionCitasView.UsuarioItem;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@SuppressWarnings("unused")
public class GestionCitasController {

    private final GestionCitasView view;
    private final CitaService citaService;
    private final UsuarioService usuarioService;
    private final MascotaService mascotaService;

    public GestionCitasController(GestionCitasView view, CitaService citaService, UsuarioService usuarioService, MascotaService mascotaService) {
        this.view = view;
        this.citaService = citaService;
        this.usuarioService = usuarioService;
        this.mascotaService = mascotaService;

        
        this.view.addAgendarListener(e -> agendarCita());
        this.view.addCancelarListener(e -> cancelarCita());
        this.view.addReprogramarListener(e -> reprogramarCita());
        
        
        this.view.addFiltroTipoListener(e -> actualizarPanelFiltro());
        this.view.addFiltrarListener(e -> ejecutarFiltro());
    }

    public void iniciar() {
        cargarDatosIniciales();
        cargarTodasCitas();
        actualizarPanelFiltro(); 
        view.setVisible(true);
    }

    private void cargarDatosIniciales() {
        
        List<Usuario> medicos = usuarioService.listarUsuarios().stream()
            .filter(u -> u.getRol() == Rol.MEDICO) 
            .collect(Collectors.toList());
            
        view.setMedicosFormulario(medicos);
        view.setMedicosFiltro(medicos); 

        
        List<model.Mascota> mascotas = mascotaService.listarMascotas();
        view.setMascotasFormulario(mascotas);
    }

    

    private void cargarTodasCitas() {
        List<Cita> citas = citaService.consultarTodas();
        actualizarTablaCitas(citas);
    }

    private void actualizarTablaCitas(List<Cita> citas) {
        view.setCitas(
            citas,
            medicoId -> { 
                Usuario u = usuarioService.buscarUsuarioPorId(medicoId);
                return (u != null) ? u.getNombre() : "N/A";
            },
            mascotaId -> { 
                model.Mascota m = mascotaService.buscarMascotaPorId(mascotaId);
                return (m != null) ? m.getNombre() : "N/A";
            }
        );
    }

    
    private void agendarCita() {
        try {
            LocalDate fecha = LocalDate.parse(view.getFecha());
            LocalTime hora = LocalTime.parse(view.getHora());
            String motivo = view.getMotivo();
            
            
            if (view.getSelectedMedicoForm() == null || view.getSelectedMedicoForm().getUsuario() == null) {
                view.mostrarMensaje("Debe seleccionar un médico.", "Error de Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            UUID medicoId = view.getSelectedMedicoForm().getUsuario().getId();

            if (view.getSelectedMascotaForm() == null || view.getSelectedMascotaForm().getMascota() == null) {
                view.mostrarMensaje("Debe seleccionar una mascota.", "Error de Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            UUID mascotaId = view.getSelectedMascotaForm().getMascota().getId();

            if (motivo.isEmpty()) {
                view.mostrarMensaje("El motivo no puede estar vacío.", "Error de Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            
            Cita citaAgendada = citaService.agendarCita(fecha, hora, mascotaId, medicoId, motivo);

            if (citaAgendada != null) {
                view.mostrarMensaje("Cita agendada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTodasCitas(); // Refrescar la tabla
                view.limpiarFormulario(); // Limpia el formulario
            } else {
                view.mostrarMensaje(
                    "Error: Ya existe una cita para ese médico a esa misma fecha y hora.", 
                    "Error de Solapamiento (RF5.3)", 
                    JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (DateTimeParseException ex) {
            view.mostrarMensaje("Error en el formato de fecha (YYYY-MM-DD) u hora (HH:MM).", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

   
    private void cancelarCita() {
        String citaIdStr = view.getCitaIdFromSelectedRow();
        if (citaIdStr == null) {
            view.mostrarMensaje("Seleccione una cita de la tabla para cancelar.", "Acción Requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view, "¿Está seguro de que desea CANCELAR esta cita?", "Confirmar Cancelación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = citaService.cancelarCita(UUID.fromString(citaIdStr));
            if (exito) {
                view.mostrarMensaje("Cita cancelada.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTodasCitas(); // Refrescar
            } else {
                view.mostrarMensaje("No se pudo cancelar la cita (quizás ya fue atendida o cancelada).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    
    private void reprogramarCita() {
        String citaIdStr = view.getCitaIdFromSelectedRow();
        if (citaIdStr == null) {
            view.mostrarMensaje("Seleccione una cita de la tabla para reprogramar.", "Acción Requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nuevaFechaStr = JOptionPane.showInputDialog(view, "Ingrese nueva fecha (YYYY-MM-DD):", "Reprogramar Cita", JOptionPane.PLAIN_MESSAGE);
        if (nuevaFechaStr == null) return; // Canceló
        
        String nuevaHoraStr = JOptionPane.showInputDialog(view, "Ingrese nueva hora (HH:MM):", "Reprogramar Cita", JOptionPane.PLAIN_MESSAGE);
        if (nuevaHoraStr == null) return; // Canceló

        try {
            LocalDate nuevaFecha = LocalDate.parse(nuevaFechaStr);
            LocalTime nuevaHora = LocalTime.parse(nuevaHoraStr);

            boolean exito = citaService.reprogramarCita(UUID.fromString(citaIdStr), nuevaFecha, nuevaHora);
            if (exito) {
                view.mostrarMensaje("Cita reprogramada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTodasCitas(); // Refrescar
            } else {
                view.mostrarMensaje("No se pudo reprogramar la cita (quizás ya fue atendida o cancelada).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (DateTimeParseException ex) {
            view.mostrarMensaje("Formato de fecha u hora incorrecto.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
    

    private void actualizarPanelFiltro() {
        String tipo = view.getFiltroTipo();
        view.mostrarTarjetaFiltro(tipo);
    }

    private void ejecutarFiltro() {
        String tipo = view.getFiltroTipo();
        
        switch (tipo) {
            case "Fecha":
                cargarCitasPorFecha();
                break;
            case "Médico":
                cargarCitasPorMedico();
                break;
            case "Estado":
                cargarCitasPorEstado();
                break;
            case "Mostrar Todas":
            default:
                cargarTodasCitas();
                break;
        }
    }

    private void cargarCitasPorFecha() {
        try {
            LocalDate fecha = LocalDate.parse(view.getFiltroFecha());
            List<Cita> citas = citaService.consultarPorFecha(fecha);
            actualizarTablaCitas(citas);
        } catch (DateTimeParseException ex) {
            view.mostrarMensaje("Formato de fecha incorrecto. Use YYYY-MM-DD.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarCitasPorMedico() {
        try {
            UsuarioItem medicoItem = view.getSelectedFiltroMedico();
            if (medicoItem == null || medicoItem.getUsuario() == null) {
                view.mostrarMensaje("Por favor, seleccione un médico del filtro.", "Acción Requerida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            UUID medicoId = medicoItem.getUsuario().getId();
            List<Cita> citas = citaService.consultarPorMedico(medicoId);
            actualizarTablaCitas(citas);
        } catch (Exception e) {
            view.mostrarMensaje("Error al filtrar por médico.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cargarCitasPorEstado() {
        EstadoCita estado = view.getFiltroEstado();
        List<Cita> citas = citaService.consultarPorEstado(estado);
        actualizarTablaCitas(citas);
    }
}