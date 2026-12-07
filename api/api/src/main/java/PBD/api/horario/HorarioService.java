package PBD.api.horario;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HorarioService {
    private final HorarioRepository repo;

    public HorarioService(HorarioRepository repo) {
        this.repo = repo;
    }

    public Optional<Horario> findById(Integer id) {
        return repo.findById(id);
    }

    public List<Horario> findAll() {
        return repo.findAll();
    }

    public Horario createHorario(HorarioCreateDTO dto) {
        return repo.postHorario(dto);
    }

    public Horario modifyHorario(Integer id, HorarioCreateDTO dto) {
        return repo.updateHorario(id, dto);
    }

    public Horario deleteHorario(Integer id) {
        return repo.dropHorario(id);
    }
}
