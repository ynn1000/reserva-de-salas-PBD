package PBD.api.equipamento;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/equipamento")
public class EquipamentoController {
    private final EquipamentoService service;

    public EquipamentoController(EquipamentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Equipamento> getAll() {
        return service.findAll();
    }

    @GetMapping("/espaco/{idEspaco}")
    public List<Equipamento> getByEspaco(@PathVariable Integer idEspaco) {
        return service.findByEspaco(idEspaco);
    }

    @GetMapping("/{id}")
    public Optional<Equipamento> getEquipamento(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public Equipamento createEquipamento(@RequestBody EquipamentoCreateDTO dto) {
        return service.createEquipamento(dto);
    }

    @PatchMapping("/{id}")
    public Equipamento modifyEquipamento(@PathVariable Integer id, @RequestBody EquipamentoCreateDTO dto) {
        return service.modifyEquipamento(id, dto);
    }

    @DeleteMapping("/{id}")
    public Equipamento deleteEquipamento(@PathVariable Integer id) {
        return service.deleteEquipamento(id);
    }
}
