package br.edu.ifgoiano.jlacervo.model;

import java.time.Year;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;

// @Entity: esta classe passa a ser a tabela "livro" no MySQL (necessário para a listagem GET).
@Entity
public class Livro{

    // Regras de validação (únicas fontes de verdade; o frontend e a documentação seguem estes valores).
    // 255 = tamanho das colunas VARCHAR(255) de titulo, autor e genero no banco.
    public static final int TAMANHO_MAXIMO_TEXTO = 255;
    public static final int ANO_MINIMO = 1;
    public static final int CAPA_TAMANHO_MAXIMO = 700_000;

    // Chave primária gerada pelo MySQL. Sem getter de propósito, para o id não aparecer no JSON.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String autor;
    private int anoPublicacao;
    private String genero;
    @Column(columnDefinition = "LONGTEXT")
private String capa;

    public Livro(){

    }
    public Livro(String titulo, String autor, int anoPublicacao, String genero){
        setTitulo(titulo);
        setAutor(autor);
        setAnoPublicacao(anoPublicacao);
        setGenero(genero);
    }
    public String getTitulo(){
        return titulo;
    }
    public String getAutor(){
        return autor;
    }
    public int getAnoPublicacao(){
        return anoPublicacao;
    }
    public String getGenero(){
        return genero;
    }
    
    public void setTitulo(String titulo){
        this.titulo = validarTexto(titulo, "título");
    }
    public void setAutor(String autor){
        this.autor = validarTexto(autor, "autor");
    }
    public void setAnoPublicacao(int anoPublicacao){
        // O ano máximo é o ano atual: um livro não pode ter sido publicado no futuro.
        int anoMaximo = Year.now().getValue();
        if (anoPublicacao < ANO_MINIMO || anoPublicacao > anoMaximo){
            throw new IllegalArgumentException ("Ano de publicação inválido. Informe um ano entre " + ANO_MINIMO + " e " + anoMaximo + ".");
        }else{
            this.anoPublicacao = anoPublicacao;
        }
    }
    public void setGenero(String genero){
        this.genero = validarTexto(genero, "gênero");
    }

    // Validação comum aos campos de texto: não pode ser nulo/vazio/só espaços e
    // não pode passar do tamanho da coluna no banco. Devolve o texto sem espaços nas pontas.
    private static String validarTexto(String valor, String nomeCampo){
        if (valor == null || valor.isBlank()){
            throw new IllegalArgumentException ("O campo " + nomeCampo + " não pode ficar vazio.");
        }
        String limpo = valor.trim();
        if (limpo.length() > TAMANHO_MAXIMO_TEXTO){
            throw new IllegalArgumentException ("O campo " + nomeCampo + " deve ter no máximo " + TAMANHO_MAXIMO_TEXTO + " caracteres.");
        }
        return limpo;
    }
    
    public String getCapa(){
    return capa;
}

public void setCapa(String capa){
    if (capa == null || capa.isBlank()){
        this.capa = null;
        return;
    }
    String limpa = capa.trim();
    if (!limpa.startsWith("data:image/")){
        throw new IllegalArgumentException("A capa deve ser uma imagem válida.");
    }
    if (limpa.length() > CAPA_TAMANHO_MAXIMO){
        throw new IllegalArgumentException("A capa é muito grande. Use uma imagem menor.");
    }
    this.capa = limpa;
}

    public void ficha(){
        System.out.println("Titulo: " + this.titulo);
        System.out.println("Autor: " + this.autor);
        System.out.println("AnoPublicacao: " + this.anoPublicacao);
        System.out.println("Genero: " + this.genero);
    }
}
