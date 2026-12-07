package PBD.api.disciplina;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/disciplina")
public class DisciplinaController {
    private final DisciplinaService service;

    public DisciplinaController(DisciplinaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Disciplina> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Optional<Disciplina> getDisciplina(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public Disciplina createDisciplina(@RequestBody DisciplinaCreateDTO dto) {
        return service.createDisciplina(dto);
    }

    @PatchMapping("/{id}")
    public Disciplina modifyDisciplina(@PathVariable Integer id, @RequestBody DisciplinaCreateDTO dto) {
        return service.modifyDisciplina(id, dto);
    }

    @DeleteMapping("/{id}")
    public Disciplina deleteDisciplina(@PathVariable Integer id) {
        return service.deleteDisciplina(id);
    }
}
