package PBD.api.equipamento;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EquipamentoRepository {
    private final JdbcClient jdbc;

    public EquipamentoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Equipamento> findById(Integer id) {
        return jdbc.sql("SELECT * FROM equipamento WHERE id_equipamento = :id")
                .param("id", id)
                .query((rs, rowNum) -> {
                    Equipamento equipamento = new Equipamento();
                    equipamento.setId_equipamento(rs.getInt("id_equipamento"));
                    equipamento.setNome(rs.getString("nome"));
                    equipamento.setQuantidade(rs.getInt("quantidade"));
                    equipamento.setId_espaco(rs.getInt("id_espaco"));
                    return equipamento;
                })
                .optional();
    }

    public List<Equipamento> findAll() {
        return jdbc.sql("SELECT * FROM equipamento")
                .query((rs, rowNum) -> {
                    Equipamento equipamento = new Equipamento();
                    equipamento.setId_equipamento(rs.getInt("id_equipamento"));
                    equipamento.setNome(rs.getString("nome"));
                    equipamento.setQuantidade(rs.getInt("quantidade"));
                    equipamento.setId_espaco(rs.getInt("id_espaco"));
                    return equipamento;
                })
                .list();
    }

    public List<Equipamento> findByEspaco(Integer idEspaco) {
        return jdbc.sql("""
                SELECT eq.id_equipamento,
                       eq.nome,
                       eq.quantidade,
                       eq.id_espaco
                FROM equipamento eq
                INNER JOIN espaco es ON es.id_espaco = eq.id_espaco
                WHERE es.id_espaco = :idEspaco
                ORDER BY eq.nome
                """)
                .param("idEspaco", idEspaco)
                .query((rs, rowNum) -> {
                    Equipamento equipamento = new Equipamento();
                    equipamento.setId_equipamento(rs.getInt("id_equipamento"));
                    equipamento.setNome(rs.getString("nome"));
                    equipamento.setQuantidade(rs.getInt("quantidade"));
                    equipamento.setId_espaco(rs.getInt("id_espaco"));
                    return equipamento;
                })
                .list();
    }

    public Equipamento postEquipamento(EquipamentoCreateDTO dto) {
        return jdbc.sql("""
                INSERT INTO equipamento (nome, quantidade, id_espaco)
                VALUES (:nome, :quantidade, :id_espaco)
                RETURNING *
                """)
                .param("nome", dto.nome())
                .param("quantidade", dto.quantidade())
                .param("id_espaco", dto.id_espaco())
                .query(Equipamento.class)
                .single();
    }

    public Equipamento updateEquipamento(Integer id, EquipamentoCreateDTO dto) {
        StringBuilder sql = new StringBuilder("UPDATE equipamento SET ");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (dto.nome() != null) {
            sql.append("nome = :nome, ");
            params.addValue("nome", dto.nome());
        }
        if (dto.quantidade() != null) {
            sql.append("quantidade = :quantidade, ");
            params.addValue("quantidade", dto.quantidade());
        }
        if (dto.id_espaco() != null) {
            sql.append("id_espaco = :id_espaco, ");
            params.addValue("id_espaco", dto.id_espaco());
        }
        if (params.getValues().isEmpty()) {
            return findById(id).orElseThrow(() -> new RuntimeException("equipamento não encontrado: " + id));
        }
        sql.setLength(sql.length() - 2);
        sql.append(" WHERE id_equipamento = :id RETURNING *");
        params.addValue("id", id);
        return jdbc.sql(sql.toString()).params(params.getValues()).query(Equipamento.class).single();
    }

    public Equipamento dropEquipamento(Integer id) {
        Equipamento equipamento = findById(id).orElseThrow(() -> new RuntimeException("equipamento não encontrado: " + id));
        jdbc.sql("DELETE FROM equipamento WHERE id_equipamento = :id").param("id", id).update();
        return equipamento;
    }
}
