package PBD.api.horario;

import java.time.LocalTime;
import lombok.Data;

@Data
public class Horario {
    private Integer id_horario;
    private String turno;
    private LocalTime hora_inicio;
    private LocalTime hora_fim;
}
