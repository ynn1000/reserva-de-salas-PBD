package PBD.api.usuario;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepository {
    private final JdbcClient jdbc;

    public UsuarioRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Usuario> findById(Integer id) {
        return jdbc.sql("""
                        SELECT * FROM usuario WHERE id_usuario = :id
                        """)
                .param("id", id)
                .query((rs, rowNum) -> {
                    Usuario usuario = new Usuario();

                    usuario.setId_usuario(rs.getInt("id_usuario"));
                    usuario.setEmail(rs.getString("email"));
                    usuario.setNome(rs.getString("nome"));
                    usuario.setMatricula_siape(rs.getString("matricula_siape"));
                    usuario.setTipo_usuario(rs.getString("tipo_usuario"));

                    return usuario;
                })
                .optional();
    }

    public List<Usuario> findAll(){
        return jdbc.sql("""
                SELECT * from usuario
                """)
                .query((rs, rowNum) -> {
                    Usuario usuario = new Usuario();

                    usuario.setId_usuario(rs.getInt("id_usuario"));
                    usuario.setEmail(rs.getString("email"));
                    usuario.setNome(rs.getString("nome"));
                    usuario.setMatricula_siape(rs.getString("matricula_siape"));
                    usuario.setTipo_usuario(rs.getString("tipo_usuario"));

                    return usuario;
                })
                .list();
    }

    public Usuario postUsuario(UsuarioCreateDTO usuario) {
        return jdbc.sql("""
            INSERT INTO Usuario (nome, email, matricula_siape, tipo_usuario)
            VALUES (:nome, :email, :matricula_siape, :tipo_usuario)
            RETURNING *
            """)
                .param("email", usuario.email())
                .param("nome", usuario.nome())
                .param("matricula_siape", usuario.matricula_siape())
                .param("tipo_usuario", usuario.tipo_usuario())
                .query(Usuario.class)
                .single();
    }

    public Usuario updateUsuario(Integer id, UsuarioCreateDTO dto) {
        StringBuilder sql = new StringBuilder("UPDATE usuario SET ");
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (dto.nome() != null) {
            sql.append("nome = :nome, ");
            params.addValue("nome", dto.nome());
        }

        if (dto.email() != null) {
            sql.append("email = :email, ");
            params.addValue("email", dto.email());
        }

        if (dto.matricula_siape() != null) {
            sql.append("matricula_siape = :matricula_siape, ");
            params.addValue("matricula_siape", dto.matricula_siape());
        }

        if (dto.tipo_usuario() != null) {
            sql.append("tipo_usuario = :tipo_usuario, ");
            params.addValue("tipo_usuario", dto.tipo_usuario());
        }

        if (params.getValues().isEmpty()) {
            return jdbc.sql("SELECT * FROM usuario WHERE id_usuario = :id")
                    .param("id", id)
                    .query(Usuario.class)
                    .single();
        }

        sql.setLength(sql.length() - 2);

        sql.append(" WHERE id_usuario = :id RETURNING *");
        params.addValue("id", id);

        return jdbc.sql(sql.toString())
                .params(params.getValues())
                .query(Usuario.class)
                .single();
    }

    public Usuario dropUsuario(Integer id){
        Usuario usuario = findById(id).orElseThrow(() -> new RuntimeException("usuário não encontrado" + id));
        jdbc.sql("""
                DELETE FROM usuario WHERE id_usuario = :id
                """)
                .param("id", id)
                .update();

        return usuario;
    }

}
