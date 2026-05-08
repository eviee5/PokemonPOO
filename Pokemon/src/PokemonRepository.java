import java.sql.*;
import java.util.List;

public class PokemonRepository {

    //configuração necessária para criar a conexão com o banco de dados

    private static final String URL = "jbdc:h2:./pokemon_db";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    Connection conn;

    public PokemonRepository() {
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("conectado com sucesso!");
        } catch (SQLException ex) {
            System.out.println("Erro na conexão");
        }

    }

    public void criarTabela() {
        try (Statement st = conn.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS pokemon(
                    id           INT AUTO_INCREMENT PRIMARY KEY,
                    nome         VARCHAR(200) NOT NULL UNIQUE
                    tipo         VARCHAR(200),
                    fraqueza     VARCHAR(200)
                    )""");
            System.out.println("Tabela pokemon criada");

            st.execute("""
                    CREATE TABLE IF NOT EXISTS movimento_pkn(
                    id           INT AUTO_INCREMENT PRIMARY KEY,
                    pokemon_id   INT,
                    nome         VARCHAR(200),
                    level        INT,
                    FOREIGN KEY  (pokemon_id) REFERENCES  pokemon(id)
                    )""");
            System.out.println("Tabela movimento criada");

            st.execute("""
                    CREATE TABLE IF NOT EXISTS evolucao_pkn(
                    id           INT AUTO_INCREMENT PRIMARY KEY,
                    pokemon_id   INT,
                    FOREIGN KEY  (pokemon_id) REFERENCES  pokemon(id)
                    )""");
            System.out.println("Tabela evolucao criada");

        } catch(SQLException ex){
            System.out.println("Erro a criar a tabela");
            System.out.println(ex.getMessage());
        }
    }
    public void salvar(String nome,
                       List<String> tipos,
                       List<String> fraquezas,
                       List<String[]> ataques)throws SQLException {

        //Inserir ou atualizar o pokemon
        try(PreparedStatement pstmt = conn.prepareStatement("MERGE INTO pokemon (nome, tipo, fraqueza) KEY(nome) VALUE(?, ?, ?)")){
            pstmt.setString(1, nome);
            pstmt.setString(2, String.join(",", tipos));
            pstmt.setString(3, String.join(",", fraquezas));
        }


        //Busca por id - Recuperar dado e/ou verificação existencia
        int pokemonId;
        try (PreparedStatement pstmt = conn.prepareStatement("SELECT id FROM pokemon WHERE nome = ?")){
            pstmt.setString(1, nome);
            ResultSet rs = pstmt.executeQuery();
            rs.next();
            pokemonId = rs.getInt(1);
        }

        try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM ataque WHERE pokemon_id = ?")){
            pstmt.setInt(1,pokemonId);
            pstmt.executeUpdate();
        }

        try(PreparedStatement pstmt = conn.prepareStatement("INSERT INT movimento_pkn (pokemon_id, nome, level) VALUES(?,?,?)")){
            for (int i = 0; i<ataques.size();i++) {
                pstmt.setInt(1, pokemonId);
                pstmt.setString(2, nome);
                pstmt.setInt(3, Integer.parseInt(ataques.get(i)[1]));

                pstmt.addBatch();
            }
            pstmt.executeBatch();
        }
    }
    public void close() throws SQLException{
        conn.close();
        }
    }
