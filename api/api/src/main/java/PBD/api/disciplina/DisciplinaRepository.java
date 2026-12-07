package PBD.api.disciplina;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DisciplinaRepository {
    private final JdbcClient jdbc;

    public DisciplinaRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Disciplina> findById(Integer id) {
        return jdbc.sql("SELECT * FROM disciplina WHERE id_disciplina = :id")
                .param("id", id)
                .query((rs, rowNum) -> {
                    Disciplina disciplina = new Disciplina();
                    disciplina.setId_disciplina(rs.getInt("id_disciplina"));
                    disciplina.setCodigo(rs.getString("codigo"));
                    disciplina.setNome(rs.getString("nome"));
                    disciplina.setSemestre(rs.getString("semestre"));
                    return disciplina;
                })
                .optional();
    }

    public List<Disciplina> findAll() {
        return jdbc.sql("SELECT * FROM disciplina")
                .query((rs, rowNum) -> {
                    Disciplina disciplina = new Disciplina();
                    disciplina.setId_disciplina(rs.getInt("id_disciplina"));
                    disciplina.setCodigo(rs.getString("codigo"));
                    disciplina.setNome(rs.getString("nome"));
                    disciplina.setSemestre(rs.getString("semestre"));
                    return disciplina;
                })
                .list();
    }

    public Disciplina postDisciplina(DisciplinaCreateDTO dto) {
        return jdbc.sql("""
                INSERT INTO disciplina (codigo, nome, semestre)
                VALUES (:codigo, :nome, :semestre)
                RETURNING *
                """)
                .param("codigo", dto.codigo())
                .param("nome", dto.nome())
                .param("semestre", dto.semestre())
                .query(Disciplina.class)
                .single();
    }

    public Disciplina updateDisciplina(Integer id, DisciplinaCreateDTO dto) {
        StringBuilder sql = new StringBuilder("UPDATE disciplina SET ");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (dto.codigo() != null) {
            sql.append("codigo = :codigo, ");
            params.addValue("codigo", dto.codigo());
        }
        if (dto.nome() != null) {
            sql.append("nome = :nome, ");
            params.addValue("nome", dto.nome());
        }
        if (dto.semestre() != null) {
            sql.append("semestre = :semestre, ");
            params.addValue("semestre", dto.semestre());
        }
        if (params.getValues().isEmpty()) {
            return findById(id).orElseThrow(() -> new RuntimeException("disciplina não encontrada: " + id));
        }
        sql.setLength(sql.length() - 2);
        sql.append(" WHERE id_disciplina = :id RETURNING *");
        params.addValue("id", id);
        return jdbc.sql(sql.toString()).params(params.getValues()).query(Disciplina.class).single();
    }

    public Disciplina dropDisciplina(Integer id) {
        Disciplina disciplina = findById(id).orElseThrow(() -> new RuntimeException("disciplina não encontrada: " + id));
        jdbc.sql("DELETE FROM disciplina WHERE id_disciplina = :id")
                .param("id", id)
                .update();
        return disciplina;
    }
}
