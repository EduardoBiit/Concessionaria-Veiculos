package com.example.autocrm.repository;

import com.example.autocrm.model.veiculo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VeiculoRepository {

    public void inserir(veiculo v) {
        String sql = "INSERT INTO veiculo (modelo, ano, marca, cor, preco) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getModelo());
            ps.setInt(2, v.getAno());
            ps.setString(3, v.getMarca());
            ps.setString(4, v.getCor());
            ps.setInt(5, v.getPreco());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gravar o veículo no banco.", e);
        }
    }

    public List<veiculo> listarTodos() {
        List<veiculo> lista = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM veiculo ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar veículos.", e);
        }
        return lista;
    }

    public Optional<veiculo> buscarPorId(int id) {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM veiculo WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar veículo.", e);
        }
    }

    public boolean atualizar(veiculo v) {
        String sql = "UPDATE veiculo SET modelo = ?, ano = ?, marca = ?, cor = ?, preco = ? WHERE id = ?";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getModelo());
            ps.setInt(2, v.getAno());
            ps.setString(3, v.getMarca());
            ps.setString(4, v.getCor());
            ps.setInt(5, v.getPreco());
            ps.setInt(6, v.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar veículo.", e);
        }
    }

    public boolean remover(int id) {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("DELETE FROM veiculo WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover veículo.", e);
        }
    }

    private veiculo mapear(ResultSet rs) throws SQLException {
        return new veiculo(rs.getInt("id"), rs.getString("modelo"), rs.getInt("ano"),
                rs.getString("marca"), rs.getString("cor"), rs.getInt("preco"));
    }
}
