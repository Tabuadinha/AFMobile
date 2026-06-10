package com.example.af;

// MODELO: representa um local salvo no Firebase
public class LocalSalvo {

    // ID do Firebase (usado para editar/excluir)
    public String id;

    // nome do local (ex: hospital)
    public String nome;

    // categoria (hospital, farmácia etc)
    public String categoria;

    // observação do usuário
    public String observacao;

    // latitude do local
    public double lat;

    // longitude do local
    public double lon;

    // construtor vazio obrigatório para Firebase
    public LocalSalvo() {}
}