package services;

import model.Cita;
import model.EstadoCita;
import repositories.CitaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class CitaService {

    private final CitaRepository citaRepository;

    public CitaService(CitaRepository citaRepository) {
        this.citaRepository = citaRepository;
    }


    public Cita agendarCita(LocalDate fecha, LocalTime hora, UUID mascotaId, UUID medicoId, String motivo) {
        
        Cita citaExistente = citaRepository.buscarPorMedicoYFechaHora(medicoId, fecha, hora);
        if (citaExistente != null) {
            
            return null; 
        }
    
        UUID id = UUID.randomUUID();
        Cita nuevaCita = new Cita(id, fecha, hora, mascotaId, medicoId, motivo);
        citaRepository.agregar(nuevaCita);
        return nuevaCita;
    }

   
    public boolean reprogramarCita(UUID citaId, LocalDate nuevaFecha, LocalTime nuevaHora) {
        Cita cita = citaRepository.buscarPorId(citaId);
        
        if (cita != null && (cita.getEstado() == EstadoCita.AGENDADA || cita.getEstado() == EstadoCita.REPROGRAMADA)) {
            cita.setFecha(nuevaFecha);
            cita.setHora(nuevaHora);
            cita.setEstado(EstadoCita.REPROGRAMADA);
            citaRepository.actualizar(cita);
            return true;
        }
        return false; 
    }


    public boolean cancelarCita(UUID citaId) {
        Cita cita = citaRepository.buscarPorId(citaId);
        
        if (cita != null && (cita.getEstado() == EstadoCita.AGENDADA || cita.getEstado() == EstadoCita.REPROGRAMADA)) {
            cita.setEstado(EstadoCita.CANCELADA);
            citaRepository.actualizar(cita);
            return true;
        }
        return false;
    }

    

    public List<Cita> consultarPorFecha(LocalDate fecha) {
        return citaRepository.buscarPorFecha(fecha);
    }

    public List<Cita> consultarPorMedico(UUID medicoId) {
        return citaRepository.buscarPorMedico(medicoId);
    }

    public List<Cita> consultarPorEstado(EstadoCita estado) {
        return citaRepository.buscarPorEstado(estado);
    }

    public List<Cita> consultarTodas() {
        return citaRepository.listarTodas();
    }
}