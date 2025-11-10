package repositories;

import model.Cita;
import model.EstadoCita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface CitaRepository {
    void agregar(Cita cita);
    void actualizar(Cita cita); // Para cambiar estado o fecha.
    Cita buscarPorId(UUID id);
    List<Cita> listarTodas();
    
    // (Consultar agenda)
    List<Cita> buscarPorFecha(LocalDate fecha);
    List<Cita> buscarPorMedico(UUID medicoId);
    List<Cita> buscarPorEstado(EstadoCita estado);
    Cita buscarPorMedicoYFechaHora(UUID medicoId, LocalDate fecha, LocalTime hora);
}