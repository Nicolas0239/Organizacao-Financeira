package com.organizacaofinanceira.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, unique = true, length = 11)   // só dígitos
    private String cpf;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;                                // BCrypt

    @Column(name = "data_cadastro", nullable = false)
    private LocalDate dataCadastro;

    protected Usuario() { }                                  // exigido pelo JPA

    public Usuario(String nome, String email, String cpf, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.senhaHash = senhaHash;
        this.dataCadastro = LocalDate.now();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public String getCpf() { return cpf; }
    public String getSenhaHash() { return senhaHash; }
    public LocalDate getDataCadastro() { return dataCadastro; }
}
