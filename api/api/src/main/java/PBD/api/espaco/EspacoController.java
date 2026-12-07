package PBD.api.espaco;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/espaco")
public class EspacoController {
    private final EspacoService service;

    public EspacoController(EspacoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Espaco> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Optional<Espaco> getEspaco(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public Espaco createEspaco(@RequestBody EspacoCreateDTO dto) {
        return service.createEspaco(dto);
    }

    @PatchMapping("/{id}")
    public Espaco modifyEspaco(@PathVariable Integer id, @RequestBody EspacoCreateDTO dto) {
        return service.modifyEspaco(id, dto);
    }

    @DeleteMapping("/{id}")
    public Espaco deleteEspaco(@PathVariable Integer id) {
        return service.deleteEspaco(id);
    }
}
