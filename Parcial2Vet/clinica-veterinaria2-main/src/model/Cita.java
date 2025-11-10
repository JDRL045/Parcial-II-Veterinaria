package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class Cita {
    private UUID id;
    private LocalDate fecha;
    private LocalTime hora;
    private UUID mascotaId; // Vinculada a Mascota 
    private UUID medicoId;  // Vinculada a Usuario 
    private String motivo;
    private EstadoCita estado;

    public Cita(UUID id, LocalDate fecha, LocalTime hora, UUID mascotaId, UUID medicoId, String motivo) {
        this.id = id;
        this.fecha = fecha;
        this.hora = hora;
        this.mascotaId = mascotaId;
        this.medicoId = medicoId;
        this.motivo = motivo;
        this.estado = EstadoCita.AGENDADA; // Estado inicial 'Agendada'
    }

    // --- Getters y Setters ---
    

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public UUID getMascotaId() { return mascotaId; }
    public void setMascotaId(UUID mascotaId) { this.mascotaId = mascotaId; }
    public UUID getMedicoId() { return medicoId; }
    public void setMedicoId(UUID medicoId) { this.medicoId = medicoId; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public EstadoCita getEstado() { return estado; }
    public void setEstado(EstadoCita estado) { this.estado = estado; }
}