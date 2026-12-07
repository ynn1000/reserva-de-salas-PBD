package PBD.api.reserva;

import java.time.LocalDate;
import lombok.Data;

@Data
public class Reserva {
    private Integer id_reserva;
    private LocalDate data_reserva;
    private String tipo_reserva;
    private String finalidade;
    private String status;
    private Integer id_usuario;
    private Integer id_espaco;
    private Integer id_horario;
    private Integer id_disciplina;
}
