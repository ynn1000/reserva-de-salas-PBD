package PBD.api.equipamento;

import lombok.Data;

@Data
public class Equipamento {
    private Integer id_equipamento;
    private String nome;
    private int quantidade;
    private Integer id_espaco;
}
