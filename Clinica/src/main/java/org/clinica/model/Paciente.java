package org.clinica.model;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class Paciente {
    private int id; // Atributo id [cite: 22]
    private String nome; // Atributo nome [cite: 22]
    private String cpf; // Atributo cpf [cite: 22]
    private LocalDate dataNascimento; // Atributo dataNascimento [cite: 23]
    private String telefone; // Atributo telefone [cite: 23]

    // Construtor para novos pacientes (sem ID, pois o DB gera)
    public Paciente(String nome, String cpf, LocalDate dataNascimento, String telefone) {
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.telefone = telefone;
    }


    // Getters e Setters para todos os atributos [cite: 25]
    // ... (Implemente aqui)

    // É uma boa prática usar Getters e Setters com propriedades de JavaFX (ObservableValue)
    // se você for bindar diretamente com a TableView.
}