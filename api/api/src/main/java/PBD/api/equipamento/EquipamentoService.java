package PBD.api.equipamento;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EquipamentoService {
    private final EquipamentoRepository repo;

    public EquipamentoService(EquipamentoRepository repo) {
        this.repo = repo;
    }

    public Optional<Equipamento> findById(Integer id) {
        return repo.findById(id);
    }

    public List<Equipamento> findAll() {
        return repo.findAll();
    }

    public List<Equipamento> findByEspaco(Integer idEspaco) {
        return repo.findByEspaco(idEspaco);
    }

    public Equipamento createEquipamento(EquipamentoCreateDTO dto) {
        return repo.postEquipamento(dto);
    }

    public Equipamento modifyEquipamento(Integer id, EquipamentoCreateDTO dto) {
        return repo.updateEquipamento(id, dto);
    }

    public Equipamento deleteEquipamento(Integer id) {
        return repo.dropEquipamento(id);
    }
}
