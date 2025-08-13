package br.com.controleDeEstoque.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ProdutoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String nome;
    private String categoria;
    private double preco;
    private Integer quantidadeNoEstoque;


    public ProdutoEntity() {
    }

    public ProdutoEntity(long id, String nome, String categoria, double preco, Integer quantidadeNoEstoque) {
        if (quantidadeNoEstoque == null || quantidadeNoEstoque <= 0) throw new IllegalArgumentException("Quantidade inicial invalida");
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.preco = preco;
        this.quantidadeNoEstoque = quantidadeNoEstoque;
    }

    public void aumentarEstoque(Integer quantidadeNoEstoque) {
        if (quantidadeNoEstoque <= 0) throw new IllegalArgumentException("Quantidade a adicionar deve ser maior que 0.");
        this.quantidadeNoEstoque += quantidadeNoEstoque;
    }

    public void diminuirEstoque(Integer quantidadeNoEstoque){
        if (quantidadeNoEstoque <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que 0 para remover.");
        if (this.quantidadeNoEstoque - quantidadeNoEstoque < 0) throw new IllegalStateException("Estoque insuficiente");
        this.quantidadeNoEstoque -= quantidadeNoEstoque;
    }


    public long getId() {
        return id;
    }
    public void setId(long id){
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public Integer getQuantidadeNoEstoque() {
        return quantidadeNoEstoque;
    }

    public void setQuantidadeNoEstoque(Integer quantidadeNoEstoque) {
        this.quantidadeNoEstoque = quantidadeNoEstoque;
    }

}
