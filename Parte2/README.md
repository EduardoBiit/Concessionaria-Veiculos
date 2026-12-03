# AutoCRM

CRM de concessionária de veículos em Java (TDE de Programação Orientada a Objetos, UNIFAN 2026.2).

**Parte 1:** classes de domínio e CRUD em memória.
**Parte 2:** arquitetura em camadas, banco MySQL, interface JavaFX, login com hash e perfis, foto, anexos e logs.

## Camadas (src/main/java/com/example/autocrm)
- `ui`: interface JavaFX, sem regra de negócio nem SQL
- `service`: validações, regras do funil, permissões por perfil e logs
- `repository`: JDBC (MySQL) e arquivos em disco
- `model`: classes de domínio

## Como rodar
1. JDK 21, Maven e MySQL 8.
2. Rode `sql/schema.sql` no MySQL (cria o banco `autocrm` e as tabelas).
3. Em `repository/Conexao.java`, troque `COLOQUE_SUA_SENHA_AQUI` pela senha do seu MySQL.
4. `mvn javafx:run` (ou rode a classe `Launcher` na IDE).
5. No primeiro acesso o sistema pede para criar o administrador.

Arquivos enviados (fotos e anexos) e o `log.txt` ficam na pasta `dados/`, ignorada pelo Git.

`docs/` tem o DER, o UML do domínio e o guia de estudo.
