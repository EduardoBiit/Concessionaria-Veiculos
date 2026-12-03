package com.example.autocrm.repository;

import com.example.autocrm.model.Oportunidade;
import com.example.autocrm.model.StatusOportunidade.Status;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OportunidadeRepository {

    public void inserir(Oportunidade o) {
        String sql = "INSERT INTO oportunidade (cliente_id, veiculo, tipo, valor_estimado, status, data_prevista) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, o.getClienteId());
            ps.setString(2, o.getVeiculo());
            ps.setString(3, o.getTipo());
            ps.setInt(4, o.getValorEstimado());
            ps.setString(5, o.getStatus().name());
            ps.setString(6, o.getDataPrevista());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gravar a oportunidade (o cliente existe?).", e);
        }
    }

    public List<Oportunidade> listarTodos() {
        List<Oportunidade> lista = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM oportunidade ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar oportunidades.", e);
        }
        return lista;
    }

    public Optional<Oportunidade> buscarPorId(int id) {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM oportunidade WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar oportunidade.", e);
        }
    }

    public boolean atualizar(Oportunidade o) {
        String sql = "UPDATE oportunidade SET veiculo = ?, tipo = ?, valor_estimado = ?, data_prevista = ? WHERE id = ?";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getVeiculo());
            ps.setString(2, o.getTipo());
            ps.setInt(3, o.getValorEstimado());
            ps.setString(4, o.getDataPrevista());
            ps.setInt(5, o.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar oportunidade.", e);
        }
    }

    public boolean atualizarStatus(int id, Status status) {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("UPDATE oportunidade SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gravar o novo status.", e);
        }
    }

    public boolean remover(int id) {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("DELETE FROM oportunidade WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover oportunidade.", e);
        }
    }

    private Oportunidade mapear(ResultSet rs) throws SQLException {
        return new Oportunidade(rs.getInt("id"), rs.getInt("cliente_id"), rs.getString("veiculo"),
                rs.getString("tipo"), rs.getInt("valor_estimado"),
                Status.valueOf(rs.getString("status")),
                rs.getString("data_prevista"));
    }
}
