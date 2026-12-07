package PBD.api.usuario;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Optional<Usuario> getUsuario(@PathVariable Integer id){
        return service.findById(id);
    }

    @GetMapping
    public List<Usuario> getAll(){
        return service.findAll();
    }

    @PostMapping
    public Usuario createUsuario(@RequestBody UsuarioCreateDTO dto){
        return service.createUsuario(dto);
    }

    @PatchMapping("/{id}")
    public Usuario modifyUsuario(@PathVariable Integer id, @RequestBody UsuarioCreateDTO dto){
        return service.modifyUsuario(id, dto);
    }

    @DeleteMapping("/{id}")
    public Usuario deleteUsuario(@PathVariable Integer id){
        return service.deleteUsuario(id);
    }
}
