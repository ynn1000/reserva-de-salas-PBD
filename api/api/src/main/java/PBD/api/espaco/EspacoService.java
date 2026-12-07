package PBD.api.espaco;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EspacoService {
    private final EspacoRepository repo;

    public EspacoService(EspacoRepository repo) {
        this.repo = repo;
    }

    public Optional<Espaco> findById(Integer id) {
        return repo.findById(id);
    }

    public List<Espaco> findAll() {
        return repo.findAll();
    }

    public Espaco createEspaco(EspacoCreateDTO dto) {
        return repo.postEspaco(dto);
    }

    public Espaco modifyEspaco(Integer id, EspacoCreateDTO dto) {
        return repo.updateEspaco(id, dto);
    }

    public Espaco deleteEspaco(Integer id) {
        return repo.dropEspaco(id);
    }
}
