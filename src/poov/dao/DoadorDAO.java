package poov.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import poov.model.Doador;
import poov.model.Rh;
import poov.model.Situacao;
import poov.model.TipoSanguineo;
import java.sql.Statement;

public class DoadorDAO {
    private Connection conexao;

    public DoadorDAO(Connection conexao) { this.conexao = conexao; }

    private Doador mapear(ResultSet rs) throws SQLException {
        Doador d = new Doador();
        d.setCodigo(rs.getLong("codigo"));
        d.setNome(rs.getString("nome"));
        d.setCpf(rs.getString("cpf"));
        d.setContato(rs.getString("contato"));
        d.setTipoSanguineo(TipoSanguineo.valueOf(rs.getString("tipo_sanguineo")));
        d.setRh(Rh.valueOf(rs.getString("rh")));
        d.setTipoERhCorretos(rs.getBoolean("tipo_rh_corretos"));
        d.setSituacao(Situacao.valueOf(rs.getString("situacao")));
        return d;
    }

    public void gravar(Doador d) throws SQLException {
        String sql = "INSERT INTO doador(nome, cpf, contato, tipo_sanguineo, rh, tipo_rh_corretos, situacao) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, d.getNome());
            pstmt.setString(2, d.getCpf());
            pstmt.setString(3, d.getContato());
            pstmt.setString(4, d.getTipoSanguineo().name());
            pstmt.setString(5, d.getRh().name());
            pstmt.setBoolean(6, d.isTipoERhCorretos());
            pstmt.setString(7, d.getSituacao().name());
            if (pstmt.executeUpdate() == 1) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) d.setCodigo(rs.getLong(1));
            }
        }
    }

    public boolean atualizar(Doador d) throws SQLException {
        String sql = "UPDATE doador SET nome=?, cpf=?, contato=?, tipo_sanguineo=?, rh=?, tipo_rh_corretos=?, situacao=? WHERE codigo=?";
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setString(1, d.getNome());
            pstmt.setString(2, d.getCpf());
            pstmt.setString(3, d.getContato());
            pstmt.setString(4, d.getTipoSanguineo().name());
            pstmt.setString(5, d.getRh().name());
            pstmt.setBoolean(6, d.isTipoERhCorretos());
            pstmt.setString(7, d.getSituacao().name());
            pstmt.setLong(8, d.getCodigo());
            return pstmt.executeUpdate() == 1;
        }
    }

    public Doador buscar(long codigo) throws SQLException {
        String sql = "SELECT * FROM doador WHERE codigo = ? AND situacao = 'ATIVO'";
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setLong(1, codigo);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? mapear(rs) : null;
        }
    }

    public List<Doador> buscarPeloNome(String nome) throws SQLException {
        return buscarGenerico("SELECT * FROM doador WHERE nome ILIKE ? AND situacao = 'ATIVO'", "%" + nome + "%");
    }

    public List<Doador> buscarPeloCPF(String cpf) throws SQLException {
        return buscarGenerico("SELECT * FROM doador WHERE cpf ILIKE ? AND situacao = 'ATIVO'", "%" + cpf + "%");
    }

    private List<Doador> buscarGenerico(String sql, String param) throws SQLException {
        List<Doador> lista = new ArrayList<>();
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setString(1, param);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }
}
