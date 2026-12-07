package PBD.api.horario;

import java.time.LocalTime;

public record HorarioCreateDTO(String turno, LocalTime hora_inicio, LocalTime hora_fim) {
}
