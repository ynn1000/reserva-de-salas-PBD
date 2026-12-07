package PBD.api.espaco;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EspacoRepository {
    private final JdbcClient jdbc;

    public EspacoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    private Espaco map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Espaco espaco = new Espaco();
        espaco.setId_espaco(rs.getInt("id_espaco"));
        espaco.setNome(rs.getString("nome"));
        espaco.setTipo_espaco(rs.getString("tipo_espaco"));
        espaco.setCapacidade(rs.getInt("capacidade"));
        espaco.setBloco(rs.getString("bloco"));
        return espaco;
    }

    public Optional<Espaco> findById(Integer id) {
        return jdbc.sql("SELECT * FROM espaco WHERE id_espaco = :id")
                .param("id", id)
                .query((rs, rowNum) -> map(rs))
                .optional();
    }

    public List<Espaco> findAll() {
        return jdbc.sql("SELECT * FROM espaco")
                .query((rs, rowNum) -> map(rs))
                .list();
    }

    public Espaco postEspaco(EspacoCreateDTO dto) {
        return jdbc.sql("""
                INSERT INTO espaco (nome, tipo_espaco, capacidade, bloco)
                VALUES (:nome, :tipo_espaco, :capacidade, :bloco)
                RETURNING *
                """)
                .param("nome", dto.nome())
                .param("tipo_espaco", dto.tipo_espaco())
                .param("capacidade", dto.capacidade())
                .param("bloco", dto.bloco())
                .query(Espaco.class)
                .single();
    }

    public Espaco updateEspaco(Integer id, EspacoCreateDTO dto) {
        StringBuilder sql = new StringBuilder("UPDATE espaco SET ");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (dto.nome() != null) {
            sql.append("nome = :nome, ");
            params.addValue("nome", dto.nome());
        }
        if (dto.tipo_espaco() != null) {
            sql.append("tipo_espaco = :tipo_espaco, ");
            params.addValue("tipo_espaco", dto.tipo_espaco());
        }
        if (dto.capacidade() != null) {
            sql.append("capacidade = :capacidade, ");
            params.addValue("capacidade", dto.capacidade());
        }
        if (dto.bloco() != null) {
            sql.append("bloco = :bloco, ");
            params.addValue("bloco", dto.bloco());
        }
        if (params.getValues().isEmpty()) {
            return findById(id).orElseThrow(() -> new RuntimeException("espaço não encontrado: " + id));
        }
        sql.setLength(sql.length() - 2);
        sql.append(" WHERE id_espaco = :id RETURNING *");
        params.addValue("id", id);
        return jdbc.sql(sql.toString()).params(params.getValues()).query(Espaco.class).single();
    }

    public Espaco dropEspaco(Integer id) {
        Espaco espaco = findById(id).orElseThrow(() -> new RuntimeException("espaço não encontrado: " + id));
        jdbc.sql("DELETE FROM espaco WHERE id_espaco = :id").param("id", id).update();
        return espaco;
    }
}
