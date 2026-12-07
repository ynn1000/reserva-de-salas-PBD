package PBD.api.reserva;

import java.time.LocalDate;

public record ReservaCreateDTO(
        LocalDate data_reserva,
        String tipo_reserva,
        String finalidade,
        String status,
        Integer id_usuario,
        Integer id_espaco,
        Integer id_horario,
        Integer id_disciplina
) {
}
