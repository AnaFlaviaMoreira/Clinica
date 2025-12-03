package org.clinica.dao; // Ajuste o pacote conforme sua estrutura

import org.clinica.model.ConexaoDB;
import org.clinica.model.Paciente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO {

    /**
     * Helper Method: Constrói um objeto Paciente a partir de um ResultSet.
     * Reutilizado por listarPacientes e buscarPacientePorNome.
     */
    private Paciente criarPaciente(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nome = rs.getString("nome");
        String cpf = rs.getString("cpf");
        // Converte java.sql.Date para java.time.LocalDate
        LocalDate dataNascimento = rs.getDate("data_nascimento").toLocalDate();
        String telefone = rs.getString("telefone");

        return new Paciente(id, nome, cpf, dataNascimento, telefone);
    }

    // -------------------------------------------------------------------
    // C - CREATE (Cadastrar/Salvar)
    // -------------------------------------------------------------------

    public void salvarPaciente(Paciente paciente) throws SQLException {
        // ID é SERIAL no DB, não o incluímos no INSERT
        String sql = "INSERT INTO paciente (nome, cpf, data_nascimento, telefone) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getCpf());
            // Converte LocalDate para java.sql.Date
            stmt.setDate(3, java.sql.Date.valueOf(paciente.getDataNascimento()));
            stmt.setString(4, paciente.getTelefone());

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Erro ao salvar paciente: " + e.getMessage());
            throw new SQLException("Erro ao salvar paciente: o CPF pode já existir.", e);
        }
    }

    // -------------------------------------------------------------------
    // R - READ (Listar Todos)
    // -------------------------------------------------------------------

    public List<Paciente> listarPacientes() throws SQLException {
        List<Paciente> pacientes = new ArrayList<>();
        String sql = "SELECT id, nome, cpf, data_nascimento, telefone FROM paciente ORDER BY nome";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                pacientes.add(criarPaciente(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar pacientes: " + e.getMessage());
            throw e;
        }
        return pacientes;
    }

    // -------------------------------------------------------------------
    // R - READ (Buscar por Nome)
    // -------------------------------------------------------------------

    public List<Paciente> buscarPacientePorNome(String nome) throws SQLException {
        List<Paciente> pacientes = new ArrayList<>();
        // Usa o operador LIKE com % para buscar nomes que contenham o termo de busca (case-insensitive)
        String sql = "SELECT id, nome, cpf, data_nascimento, telefone FROM paciente WHERE nome ILIKE ?";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Define o parâmetro com as porcentagens para a busca parcial
            stmt.setString(1, "%" + nome + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pacientes.add(criarPaciente(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar paciente por nome: " + e.getMessage());
            throw e;
        }
        return pacientes;
    }

    // -------------------------------------------------------------------
    // U - UPDATE (Atualizar)
    // -------------------------------------------------------------------

    public void atualizarPaciente(Paciente paciente) throws SQLException {
        // A atualização é baseada no ID do paciente
        String sql = "UPDATE paciente SET nome=?, cpf=?, data_nascimento=?, telefone=? WHERE id=?";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getCpf());
            stmt.setDate(3, java.sql.Date.valueOf(paciente.getDataNascimento()));
            stmt.setString(4, paciente.getTelefone());
            stmt.setInt(5, paciente.getId()); // Onde o ID é crucial

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new SQLException("Paciente com ID " + paciente.getId() + " não encontrado para atualização.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar paciente: " + e.getMessage());
            throw e;
        }
    }

    // -------------------------------------------------------------------
    // D - DELETE (Excluir)
    // -------------------------------------------------------------------

    public void excluirPaciente(int id) throws SQLException {
        String sql = "DELETE FROM paciente WHERE id=?";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new SQLException("Paciente com ID " + id + " não encontrado para exclusão.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao excluir paciente: " + e.getMessage());
            throw e;
        }
    }
}