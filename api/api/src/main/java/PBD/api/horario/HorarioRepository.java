package PBD.api.horario;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class HorarioRepository {
    private final JdbcClient jdbc;

    public HorarioRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Horario> findById(Integer id) {
        return jdbc.sql("SELECT * FROM horario WHERE id_horario = :id")
                .param("id", id)
                .query((rs, rowNum) -> {
                    Horario horario = new Horario();
                    horario.setId_horario(rs.getInt("id_horario"));
                    horario.setTurno(rs.getString("turno"));
                    horario.setHora_inicio(rs.getTime("hora_inicio").toLocalTime());
                    horario.setHora_fim(rs.getTime("hora_fim").toLocalTime());
                    return horario;
                })
                .optional();
    }

    public List<Horario> findAll() {
        return jdbc.sql("SELECT * FROM horario")
                .query((rs, rowNum) -> {
                    Horario horario = new Horario();
                    horario.setId_horario(rs.getInt("id_horario"));
                    horario.setTurno(rs.getString("turno"));
                    horario.setHora_inicio(rs.getTime("hora_inicio").toLocalTime());
                    horario.setHora_fim(rs.getTime("hora_fim").toLocalTime());
                    return horario;
                })
                .list();
    }

    public Horario postHorario(HorarioCreateDTO dto) {
        return jdbc.sql("""
                INSERT INTO horario (turno, hora_inicio, hora_fim)
                VALUES (:turno, :hora_inicio, :hora_fim)
                RETURNING *
                """)
                .param("turno", dto.turno())
                .param("hora_inicio", dto.hora_inicio())
                .param("hora_fim", dto.hora_fim())
                .query(Horario.class)
                .single();
    }

    public Horario updateHorario(Integer id, HorarioCreateDTO dto) {
        StringBuilder sql = new StringBuilder("UPDATE horario SET ");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (dto.turno() != null) {
            sql.append("turno = :turno, ");
            params.addValue("turno", dto.turno());
        }
        if (dto.hora_inicio() != null) {
            sql.append("hora_inicio = :hora_inicio, ");
            params.addValue("hora_inicio", dto.hora_inicio());
        }
        if (dto.hora_fim() != null) {
            sql.append("hora_fim = :hora_fim, ");
            params.addValue("hora_fim", dto.hora_fim());
        }
        if (params.getValues().isEmpty()) {
            return findById(id).orElseThrow(() -> new RuntimeException("horário não encontrado: " + id));
        }
        sql.setLength(sql.length() - 2);
        sql.append(" WHERE id_horario = :id RETURNING *");
        params.addValue("id", id);
        return jdbc.sql(sql.toString()).params(params.getValues()).query(Horario.class).single();
    }

    public Horario dropHorario(Integer id) {
        Horario horario = findById(id).orElseThrow(() -> new RuntimeException("horário não encontrado: " + id));
        jdbc.sql("DELETE FROM horario WHERE id_horario = :id").param("id", id).update();
        return horario;
    }
}
