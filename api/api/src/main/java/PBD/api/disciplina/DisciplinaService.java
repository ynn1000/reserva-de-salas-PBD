package PBD.api.disciplina;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DisciplinaService {
    private final DisciplinaRepository repo;

    public DisciplinaService(DisciplinaRepository repo) {
        this.repo = repo;
    }

    public Optional<Disciplina> findById(Integer id) {
        return repo.findById(id);
    }

    public List<Disciplina> findAll() {
        return repo.findAll();
    }

    public Disciplina createDisciplina(DisciplinaCreateDTO dto) {
        return repo.postDisciplina(dto);
    }

    public Disciplina modifyDisciplina(Integer id, DisciplinaCreateDTO dto) {
        return repo.updateDisciplina(id, dto);
    }

    public Disciplina deleteDisciplina(Integer id) {
        return repo.dropDisciplina(id);
    }
}
