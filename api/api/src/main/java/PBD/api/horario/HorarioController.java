package PBD.api.horario;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/horario")
public class HorarioController {
    private final HorarioService service;

    public HorarioController(HorarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Horario> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Optional<Horario> getHorario(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public Horario createHorario(@RequestBody HorarioCreateDTO dto) {
        return service.createHorario(dto);
    }

    @PatchMapping("/{id}")
    public Horario modifyHorario(@PathVariable Integer id, @RequestBody HorarioCreateDTO dto) {
        return service.modifyHorario(id, dto);
    }

    @DeleteMapping("/{id}")
    public Horario deleteHorario(@PathVariable Integer id) {
        return service.deleteHorario(id);
    }
}
