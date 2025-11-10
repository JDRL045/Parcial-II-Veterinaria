package repositories;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import model.Cita;
import model.EstadoCita;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


class LocalDateAdapter extends TypeAdapter<LocalDate> {
    @Override public void write(JsonWriter out, LocalDate value) throws IOException {
        out.value(value.toString());
    }
    @Override public LocalDate read(JsonReader in) throws IOException {
        return LocalDate.parse(in.nextString());
    }
}

class LocalTimeAdapter extends TypeAdapter<LocalTime> {
    @Override public void write(JsonWriter out, LocalTime value) throws IOException {
        out.value(value.toString());
    }
    @Override public LocalTime read(JsonReader in) throws IOException {
        return LocalTime.parse(in.nextString());
    }
}


public class JsonCitaRepository implements CitaRepository {

    private final String RUTA_ARCHIVO = "citas.json";
    private List<Cita> citas;
    private final Gson gson;

    public JsonCitaRepository() {
        
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .registerTypeAdapter(LocalTime.class, new LocalTimeAdapter())
            .setPrettyPrinting()
            .create();
        this.citas = cargarDesdeArchivo();
    }

    private List<Cita> cargarDesdeArchivo() {
        File archivo = new File(RUTA_ARCHIVO);
        if (!archivo.exists()) {
            return new ArrayList<>(); // Inicia vacío si no existe
        }

        try (FileReader reader = new FileReader(archivo)) {
            Type tipoListaCitas = new TypeToken<ArrayList<Cita>>() {}.getType();
            List<Cita> citasCargadas = gson.fromJson(reader, tipoListaCitas);
            return citasCargadas != null ? citasCargadas : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("Error al cargar las citas: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private synchronized void guardarEnArchivo() {
        try (FileWriter writer = new FileWriter(RUTA_ARCHIVO)) {
            gson.toJson(this.citas, writer);
        } catch (IOException e) {
            System.err.println("Error al guardar las citas: " + e.getMessage());
        }
    }

    @Override
    public void agregar(Cita cita) {
        citas.add(cita);
        guardarEnArchivo();
    }

    @Override
    public void actualizar(Cita cita) {
        Optional<Cita> existente = citas.stream()
            .filter(c -> c.getId().equals(cita.getId()))
            .findFirst();

        existente.ifPresent(c -> {
            c.setFecha(cita.getFecha());
            c.setHora(cita.getHora());
            c.setEstado(cita.getEstado());
            c.setMotivo(cita.getMotivo());
            c.setMedicoId(cita.getMedicoId());
            c.setMascotaId(cita.getMascotaId());
            guardarEnArchivo();
        });
    }

    @Override
    public Cita buscarPorId(UUID id) {
        return citas.stream()
            .filter(c -> c.getId().equals(id))
            .findFirst()
            .orElse(null);
    }

    @Override
    public List<Cita> listarTodas() {
        return new ArrayList<>(citas);
    }

    // --- Implementación RF5.4 ---
    @Override
    public List<Cita> buscarPorFecha(LocalDate fecha) {
        return citas.stream()
            .filter(c -> c.getFecha().equals(fecha))
            .collect(Collectors.toList());
    }

    @Override
    public List<Cita> buscarPorMedico(UUID medicoId) {
        return citas.stream()
            .filter(c -> c.getMedicoId().equals(medicoId))
            .collect(Collectors.toList());
    }

    @Override
    public List<Cita> buscarPorEstado(EstadoCita estado) {
        return citas.stream()
            .filter(c -> c.getEstado().equals(estado))
            .collect(Collectors.toList());
    }
    @Override
    public Cita buscarPorMedicoYFechaHora(UUID medicoId, LocalDate fecha, LocalTime hora) {
        return citas.stream()
            .filter(c -> c.getMedicoId().equals(medicoId) &&
                         c.getFecha().equals(fecha) &&
                         c.getHora().equals(hora) &&
                         (c.getEstado() == EstadoCita.AGENDADA || c.getEstado() == EstadoCita.REPROGRAMADA))
            .findFirst()
            .orElse(null);
    }
}