package PBD.api.reserva;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservaDetalhada {
    private LocalDate data_reserva;
    private String turno;
    private LocalTime hora_inicio;
    private LocalTime hora_fim;
    private String espaco;
    private String responsavel;
    private String tipo_usuario;
    private String tipo_reserva;
    private String disciplina;
    private String finalidade;
    private String status;
}
