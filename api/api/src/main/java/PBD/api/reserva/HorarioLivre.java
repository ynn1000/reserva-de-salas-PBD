package PBD.api.reserva;

import java.time.LocalTime;

public record HorarioLivre(String turno, LocalTime hora_inicio, LocalTime hora_fim) {
}
