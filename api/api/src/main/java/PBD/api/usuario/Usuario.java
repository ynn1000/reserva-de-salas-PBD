package PBD.api.usuario;

import lombok.Data;

@Data
public class Usuario {
    private Integer id_usuario;
    private String nome;
    private String email;
    private String matricula_siape;
    private String tipo_usuario;
}
