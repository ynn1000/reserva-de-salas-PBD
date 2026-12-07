package PBD.api.reserva;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ReservaRepository {
    private final JdbcClient jdbc;

    public ReservaRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    private Reserva map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Reserva reserva = new Reserva();
        reserva.setId_reserva(rs.getInt("id_reserva"));
        reserva.setData_reserva(rs.getDate("data_reserva").toLocalDate());
        reserva.setTipo_reserva(rs.getString("tipo_reserva"));
        reserva.setFinalidade(rs.getString("finalidade"));
        reserva.setStatus(rs.getString("status"));
        reserva.setId_usuario(rs.getInt("id_usuario"));
        reserva.setId_espaco(rs.getInt("id_espaco"));
        reserva.setId_horario(rs.getInt("id_horario"));
        reserva.setId_disciplina(rs.getObject("id_disciplina", Integer.class));
        return reserva;
    }

    public Optional<Reserva> findById(Integer id) {
        return jdbc.sql("SELECT * FROM reserva WHERE id_reserva = :id")
                .param("id", id)
                .query((rs, rowNum) -> map(rs))
                .optional();
    }

    public List<Reserva> findAll() {
        return jdbc.sql("SELECT * FROM reserva")
                .query((rs, rowNum) -> map(rs))
                .list();
    }

    public Reserva postReserva(ReservaCreateDTO dto) {
        return jdbc.sql("""
                INSERT INTO reserva (
                    data_reserva, tipo_reserva, finalidade, status,
                    id_usuario, id_espaco, id_horario, id_disciplina
                )
                VALUES (
                    :data_reserva, :tipo_reserva, :finalidade, :status,
                    :id_usuario, :id_espaco, :id_horario, :id_disciplina
                )
                RETURNING *
                """)
                .param("data_reserva", dto.data_reserva())
                .param("tipo_reserva", dto.tipo_reserva())
                .param("finalidade", dto.finalidade())
                .param("status", dto.status() == null ? "Confirmada" : dto.status())
                .param("id_usuario", dto.id_usuario())
                .param("id_espaco", dto.id_espaco())
                .param("id_horario", dto.id_horario())
                .param("id_disciplina", dto.id_disciplina())
                .query((rs, rowNum) -> map(rs))
                .single();
    }

    public Reserva updateReserva(Integer id, ReservaCreateDTO dto) {
        StringBuilder sql = new StringBuilder("UPDATE reserva SET ");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (dto.data_reserva() != null) {
            sql.append("data_reserva = :data_reserva, ");
            params.addValue("data_reserva", dto.data_reserva());
        }
        if (dto.tipo_reserva() != null) {
            sql.append("tipo_reserva = :tipo_reserva, ");
            params.addValue("tipo_reserva", dto.tipo_reserva());
        }
        if (dto.finalidade() != null) {
            sql.append("finalidade = :finalidade, ");
            params.addValue("finalidade", dto.finalidade());
        }
        if (dto.status() != null) {
            sql.append("status = :status, ");
            params.addValue("status", dto.status());
        }
        if (dto.id_usuario() != null) {
            sql.append("id_usuario = :id_usuario, ");
            params.addValue("id_usuario", dto.id_usuario());
        }
        if (dto.id_espaco() != null) {
            sql.append("id_espaco = :id_espaco, ");
            params.addValue("id_espaco", dto.id_espaco());
        }
        if (dto.id_horario() != null) {
            sql.append("id_horario = :id_horario, ");
            params.addValue("id_horario", dto.id_horario());
        }
        if (dto.id_disciplina() != null) {
            sql.append("id_disciplina = :id_disciplina, ");
            params.addValue("id_disciplina", dto.id_disciplina());
        }
        if (params.getValues().isEmpty()) {
            return findById(id).orElseThrow(() -> new RuntimeException("reserva não encontrada: " + id));
        }
        sql.setLength(sql.length() - 2);
        sql.append(" WHERE id_reserva = :id RETURNING *");
        params.addValue("id", id);
        return jdbc.sql(sql.toString()).params(params.getValues()).query((rs, rowNum) -> map(rs)).single();
    }

    public Reserva dropReserva(Integer id) {
        Reserva reserva = findById(id).orElseThrow(() -> new RuntimeException("reserva não encontrada: " + id));
        jdbc.sql("DELETE FROM reserva WHERE id_reserva = :id").param("id", id).update();
        return reserva;
    }

    public List<ReservaDetalhada> findDetailed() {
        return jdbc.sql("""
                SELECT r.data_reserva, h.turno, h.hora_inicio, h.hora_fim,
                       e.nome AS espaco, u.nome AS responsavel, u.tipo_usuario,
                       r.tipo_reserva, COALESCE(d.nome, 'Uso Pontual') AS disciplina,
                       r.finalidade, r.status
                FROM reserva r
                JOIN usuario u ON r.id_usuario = u.id_usuario
                JOIN espaco e ON r.id_espaco = e.id_espaco
                JOIN horario h ON r.id_horario = h.id_horario
                LEFT JOIN disciplina d ON r.id_disciplina = d.id_disciplina
                ORDER BY r.data_reserva, h.hora_inicio
                """)
                .query((rs, rowNum) -> {
                    ReservaDetalhada reserva = new ReservaDetalhada();
                    reserva.setData_reserva(rs.getDate("data_reserva").toLocalDate());
                    reserva.setTurno(rs.getString("turno"));
                    reserva.setHora_inicio(rs.getTime("hora_inicio").toLocalTime());
                    reserva.setHora_fim(rs.getTime("hora_fim").toLocalTime());
                    reserva.setEspaco(rs.getString("espaco"));
                    reserva.setResponsavel(rs.getString("responsavel"));
                    reserva.setTipo_usuario(rs.getString("tipo_usuario"));
                    reserva.setTipo_reserva(rs.getString("tipo_reserva"));
                    reserva.setDisciplina(rs.getString("disciplina"));
                    reserva.setFinalidade(rs.getString("finalidade"));
                    reserva.setStatus(rs.getString("status"));
                    return reserva;
                })
                .list();
    }

    public List<HorarioLivre> findFreeSchedules(Integer idEspaco, java.time.LocalDate data) {
        return jdbc.sql("""
                SELECT h.turno, h.hora_inicio, h.hora_fim
                FROM horario h
                WHERE h.id_horario NOT IN (
                    SELECT r.id_horario
                    FROM reserva r
                    WHERE r.id_espaco = :id_espaco
                      AND r.data_reserva = :data_reserva
                      AND r.status <> 'Cancelada'
                )
                ORDER BY h.hora_inicio
                """)
                .param("id_espaco", idEspaco)
                .param("data_reserva", data)
                .query((rs, rowNum) -> new HorarioLivre(
                        rs.getString("turno"),
                        rs.getTime("hora_inicio").toLocalTime(),
                        rs.getTime("hora_fim").toLocalTime()
                ))
                .list();
    }
}
