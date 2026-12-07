package PBD.api.espaco;

import lombok.Data;

@Data
public class Espaco {
    private Integer id_espaco;
    private String nome;
    private String tipo_espaco;
    private int capacidade;
    private String bloco;
}
