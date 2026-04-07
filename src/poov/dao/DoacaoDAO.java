package poov.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;
import poov.model.Doacao;
import poov.model.Doador;
import poov.model.Situacao;
import java.sql.Statement;

public class DoacaoDAO {
    private Connection conexao;

    public DoacaoDAO(Connection conexao) { this.conexao = conexao; }

    private Doacao mapear(ResultSet rs) throws SQLException {
        Doacao d = new Doacao();
        d.setCodigo(rs.getLong("codigo"));
        d.setData(rs.getDate("data").toLocalDate());
        d.setHora(rs.getTime("hora").toLocalTime());
        d.setVolume(rs.getDouble("volume"));
        d.setSituacao(Situacao.valueOf(rs.getString("situacao")));
        Doador doador = new Doador();
        doador.setCodigo(rs.getLong("doador_codigo"));
        d.setDoador(doador);
        return d;
    }

    public void gravar(Doacao d) throws SQLException {
        String sql = "INSERT INTO doacao(data, hora, volume, doador_codigo, situacao) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setDate(1, Date.valueOf(d.getData()));
            pstmt.setTime(2, Time.valueOf(d.getHora()));
            pstmt.setDouble(3, d.getVolume());
            pstmt.setLong(4, d.getDoador().getCodigo());
            pstmt.setString(5, d.getSituacao().name());
            if (pstmt.executeUpdate() == 1) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) d.setCodigo(rs.getLong(1));
            }
        }
    }

    public Doacao buscar(long codigo) throws SQLException {
        String sql = "SELECT * FROM doacao WHERE codigo = ? AND situacao = 'ATIVO'";
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setLong(1, codigo);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? mapear(rs) : null;
        }
    }

    public List<Doacao> buscarPeloCodigoDoador(long cod) throws SQLException {
        return buscarFiltro("SELECT * FROM doacao WHERE doador_codigo = ?", pstmt -> pstmt.setLong(1, cod));
    }

    public List<Doacao> buscarPeloNomeDoador(String nome) throws SQLException {
        String sql = "SELECT d.* FROM doacao d JOIN doador dr ON d.doador_codigo = dr.codigo WHERE dr.nome ILIKE ?";
        return buscarFiltro(sql, pstmt -> pstmt.setString(1, "%" + nome + "%"));
    }

    public List<Doacao> buscarPeloCPFDoador(String cpf) throws SQLException {
        String sql = "SELECT d.* FROM doacao d JOIN doador dr ON d.doador_codigo = dr.codigo WHERE dr.cpf ILIKE ?";
        return buscarFiltro(sql, pstmt -> pstmt.setString(1, "%" + cpf + "%"));
    }

    public List<Doacao> buscarPorData(LocalDate ini, LocalDate fim) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM doacao WHERE 1=1");
        if (ini != null) sql.append(" AND data >= ?");
        if (fim != null) sql.append(" AND data <= ?");
        
        try (PreparedStatement pstmt = conexao.prepareStatement(sql.toString())) {
            int idx = 1;
            if (ini != null) pstmt.setDate(idx++, Date.valueOf(ini));
            if (fim != null) pstmt.setDate(idx++, Date.valueOf(fim));
            ResultSet rs = pstmt.executeQuery();
            List<Doacao> lista = new ArrayList<>();
            while (rs.next()) lista.add(mapear(rs));
            return lista;
        }
    }

    @FunctionalInterface interface PreparedStatementSetter { void set(PreparedStatement p) throws SQLException; }
    private List<Doacao> buscarFiltro(String sql, PreparedStatementSetter setter) throws SQLException {
        List<Doacao> lista = new ArrayList<>();
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            setter.set(pstmt);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }
}
