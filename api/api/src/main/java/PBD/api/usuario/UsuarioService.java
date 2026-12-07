package PBD.api.usuario;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {
    private UsuarioRepository repo;

    public UsuarioService(UsuarioRepository repo) {
        this.repo = repo;
    }

    public Optional<Usuario> findById(Integer id){
        return repo.findById(id);
    }


    public List<Usuario> findAll(){
        return repo.findAll();
    }

    public Usuario createUsuario(UsuarioCreateDTO dto){
        return repo.postUsuario(dto);
    }

    public Usuario modifyUsuario(Integer id, UsuarioCreateDTO dto){
        return repo.updateUsuario(id, dto);
    }

    public Usuario deleteUsuario(Integer id){
        return repo.dropUsuario(id);
    }
}
