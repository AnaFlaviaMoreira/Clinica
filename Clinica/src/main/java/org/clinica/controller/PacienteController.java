package org.clinica.controller; // Ajuste o pacote se necessário

import org.clinica.dao.PacienteDAO;
import org.clinica.model.Paciente;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent; // Usado para popular campos ao clicar na tabela

public class PacienteController implements Initializable {

    // Conexão com os campos FXML (da sua PacienteView.fxml)
    @FXML private TextField txtId;
    @FXML private TextField txtNome;
    @FXML private TextField txtCpf;
    @FXML private DatePicker dpDataNascimento;
    @FXML private TextField txtTelefone;

    // Conexão com a Tabela e Colunas
    @FXML private TableView<Paciente> tablePacientes;
    @FXML private TableColumn<Paciente, Integer> colId;
    @FXML private TableColumn<Paciente, String> colNome;
    @FXML private TableColumn<Paciente, String> colCpf;
    @FXML private TableColumn<Paciente, LocalDate> colDataNascimento;
    @FXML private TableColumn<Paciente, String> colTelefone;

    private PacienteDAO pacienteDAO = new PacienteDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // 1. Mapeamento das colunas da TableView
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCpf.setCellValueFactory(new PropertyValueFactory<>("cpf"));
        colDataNascimento.setCellValueFactory(new PropertyValueFactory<>("dataNascimento"));
        colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));

        // 2. Define o listener para popular os campos quando uma linha é clicada
        tablePacientes.setOnMouseClicked(this::onTableClick);

        // 3. Carrega todos os pacientes ao iniciar
        carregarPacientes();
    }

    // -------------------------------------------------------------------
    // MÉTODOS DE AÇÃO CRUD
    // -------------------------------------------------------------------

    /** Ação do botão CADASTRAR */
    @FXML
    public void onCadastrarClick() {
        try {
            if (txtNome.getText().isEmpty() || txtCpf.getText().isEmpty() || dpDataNascimento.getValue() == null) {
                showAlert(AlertType.WARNING, "Campos Obrigatórios", "Nome, CPF e Data de Nascimento são obrigatórios.");
                return;
            }

            // Cria o objeto Paciente (o ID é ignorado, pois o DB o gera)
            Paciente novoPaciente = new Paciente(
                    txtNome.getText(),
                    txtCpf.getText(),
                    dpDataNascimento.getValue(),
                    txtTelefone.getText()
            );

            pacienteDAO.salvarPaciente(novoPaciente);

            carregarPacientes();
            limparCampos();
            showAlert(AlertType.INFORMATION, "Sucesso", "Paciente cadastrado com sucesso!");

        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Erro de Banco de Dados", "Erro ao cadastrar. O CPF pode já estar cadastrado ou há falha na conexão.\nDetalhe: " + e.getMessage());
        }
    }

    /** Ação do botão ATUALIZAR */
    @FXML
    public void onAtualizarClick() {
        try {
            if (txtId.getText().isEmpty()) {
                showAlert(AlertType.WARNING, "ID Obrigatório", "Selecione um paciente na tabela ou preencha o ID para atualizar.");
                return;
            }

            // Cria o objeto Paciente COMPLETO com o ID
            int id = Integer.parseInt(txtId.getText());
            Paciente pacienteAtualizado = new Paciente(
                    id,
                    txtNome.getText(),
                    txtCpf.getText(),
                    dpDataNascimento.getValue(),
                    txtTelefone.getText()
            );

            pacienteDAO.atualizarPaciente(pacienteAtualizado);

            carregarPacientes();
            limparCampos();
            showAlert(AlertType.INFORMATION, "Sucesso", "Paciente ID " + id + " atualizado com sucesso!");

        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Erro de Formato", "O ID deve ser um número inteiro.");
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Erro de Banco de Dados", "Erro ao atualizar: " + e.getMessage());
        }
    }

    /** Ação do botão EXCLUIR */
    @FXML
    public void onExcluirClick() {
        try {
            if (txtId.getText().isEmpty()) {
                showAlert(AlertType.WARNING, "ID Obrigatório", "Selecione um paciente na tabela ou preencha o ID para excluir.");
                return;
            }

            int id = Integer.parseInt(txtId.getText());
            pacienteDAO.excluirPaciente(id);

            carregarPacientes();
            limparCampos();
            showAlert(AlertType.INFORMATION, "Sucesso", "Paciente ID " + id + " excluído com sucesso!");

        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Erro de Formato", "O ID deve ser um número inteiro.");
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Erro de Banco de Dados", "Erro ao excluir: " + e.getMessage());
        }
    }

    /** Ação do botão BUSCAR POR NOME */
    @FXML
    public void onBuscarClick() {
        String termoBusca = txtNome.getText().trim();

        if (termoBusca.isEmpty()) {
            carregarPacientes(); // Se o campo estiver vazio, lista todos
            return;
        }

        try {
            // Chama o método de busca do DAO
            List<Paciente> listaFiltrada = pacienteDAO.buscarPacientePorNome(termoBusca);

            // Atualiza a tabela apenas com os resultados da busca
            tablePacientes.setItems(FXCollections.observableArrayList(listaFiltrada));

        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Erro de Busca", "Erro ao buscar pacientes: " + e.getMessage());
        }
    }

    /** Ação do botão LIMPAR CAMPOS */
    @FXML
    public void limparCampos() {
        txtId.clear();
        txtNome.clear();
        txtCpf.clear();
        dpDataNascimento.setValue(null);
        txtTelefone.clear();
        carregarPacientes(); // Opcional: Recarrega a lista completa após a limpeza
    }

    // -------------------------------------------------------------------
    // MÉTODOS UTILITÁRIOS
    // -------------------------------------------------------------------

    /** Carrega todos os pacientes na TableView */
    private void carregarPacientes() {
        try {
            List<Paciente> lista = pacienteDAO.listarPacientes();
            tablePacientes.setItems(FXCollections.observableArrayList(lista));
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Erro de Conexão", "Não foi possível carregar os pacientes. Verifique o banco de dados e a classe ConexaoDB.");
        }
    }

    /** Preenche os campos de input ao clicar em uma linha da tabela */
    @FXML
    private void onTableClick(MouseEvent event) {
        Paciente paciente = tablePacientes.getSelectionModel().getSelectedItem();
        if (paciente != null) {
            txtId.setText(String.valueOf(paciente.getId()));
            txtNome.setText(paciente.getNome());
            txtCpf.setText(paciente.getCpf());
            dpDataNascimento.setValue(paciente.getDataNascimento());
            txtTelefone.setText(paciente.getTelefone());
        }
    }

    /** Exibe um alerta simples ao usuário */
    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}