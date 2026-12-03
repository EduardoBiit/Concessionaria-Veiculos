package com.example.autocrm.repository;

import com.example.autocrm.model.Anexo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AnexoRepository {

    public void inserir(String nomeOriginal, String caminho, long tamanho, Integer clienteId, Integer oportunidadeId) {
        String sql = "INSERT INTO anexo (nome_original, caminho, tamanho_bytes, data_upload, cliente_id, oportunidade_id) "
                + "VALUES (?, ?, ?, NOW(), ?, ?)";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nomeOriginal);
            ps.setString(2, caminho);
            ps.setLong(3, tamanho);
            if (clienteId == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, clienteId);
            if (oportunidadeId == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, oportunidadeId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gravar o anexo no banco.", e);
        }
    }

    public List<Anexo> listarPorCliente(int clienteId) {
        return listar("SELECT * FROM anexo WHERE cliente_id = ? ORDER BY id", clienteId);
    }

    public List<Anexo> listarPorOportunidade(int oportunidadeId) {
        return listar("SELECT * FROM anexo WHERE oportunidade_id = ? ORDER BY id", oportunidadeId);
    }

    private List<Anexo> listar(String sql, int id) {
        List<Anexo> lista = new ArrayList<>();
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar anexos.", e);
        }
        return lista;
    }

    public Optional<Anexo> buscarPorId(int id) {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM anexo WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar anexo.", e);
        }
    }

    public boolean remover(int id) {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("DELETE FROM anexo WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover anexo.", e);
        }
    }

    private Anexo mapear(ResultSet rs) throws SQLException {
        int cli = rs.getInt("cliente_id");
        boolean cliNulo = rs.wasNull();
        int opo = rs.getInt("oportunidade_id");
        boolean opoNulo = rs.wasNull();
        return new Anexo(rs.getInt("id"), rs.getString("nome_original"), rs.getString("caminho"),
                rs.getLong("tamanho_bytes"), rs.getString("data_upload"),
                cliNulo ? null : cli, opoNulo ? null : opo);
    }
}
