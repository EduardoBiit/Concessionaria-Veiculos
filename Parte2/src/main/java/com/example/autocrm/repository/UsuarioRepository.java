package com.example.autocrm.repository;

import com.example.autocrm.model.Administrador;
import com.example.autocrm.model.Usuarios;
import com.example.autocrm.model.Vendedor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioRepository {

    public record UsuarioComHash(Usuarios usuario, String senhaHash) { }

    public void inserir(String nome, String login, String senhaHash, String perfil) {
        String sql = "INSERT INTO usuario (nome, login, senha_hash, perfil) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setString(2, login);
            ps.setString(3, senhaHash);
            ps.setString(4, perfil);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Erro: já existe um usuário com esse login!");
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gravar o usuário.", e);
        }
    }

    public Optional<UsuarioComHash> buscarPorLogin(String login) {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM usuario WHERE login = ?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new UsuarioComHash(mapear(rs), rs.getString("senha_hash")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar usuário.", e);
        }
    }

    public List<Usuarios> listarTodos() {
        List<Usuarios> lista = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM usuario ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar usuários.", e);
        }
        return lista;
    }

    public int contar() {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM usuario");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar usuários.", e);
        }
    }

    public boolean remover(int id) {
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement("DELETE FROM usuario WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover usuário.", e);
        }
    }

    private Usuarios mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nome = rs.getString("nome");
        String login = rs.getString("login");
        return "ADMINISTRADOR".equals(rs.getString("perfil"))
                ? new Administrador(id, nome, login)
                : new Vendedor(id, nome, login);
    }
}
