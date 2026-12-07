package PBD.api.disciplina;

import lombok.Data;

@Data
public class Disciplina {
    private Integer id_disciplina;
    private String codigo;
    private String nome;
    private String semestre;
}
