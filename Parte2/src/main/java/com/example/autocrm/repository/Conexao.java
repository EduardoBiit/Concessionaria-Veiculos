package com.example.autocrm.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    private static final String URL =
            "jdbc:mysql://localhost:3306/autocrm?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bahia";
    private static final String USUARIO = "root";
    private static final String SENHA = "COLOQUE_SUA_SENHA_AQUI";

    private Conexao() { }

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
