package com.example.ac2;

public class Receita {

    private String id;
    private String nome;
    private String categoria;
    private String tempoPreparo;
    private String ingredientes;
    private String dificuldade;
    private boolean favorita;

    public Receita() {
    }

    public Receita(String id, String nome, String categoria,
                   String tempoPreparo, String ingredientes,
                   String dificuldade, boolean favorita) {

        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.tempoPreparo = tempoPreparo;
        this.ingredientes = ingredientes;
        this.dificuldade = dificuldade;
        this.favorita = favorita;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getTempoPreparo() {
        return tempoPreparo;
    }

    public String getIngredientes() {
        return ingredientes;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public boolean isFavorita() {
        return favorita;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setTempoPreparo(String tempoPreparo) {
        this.tempoPreparo = tempoPreparo;
    }

    public void setIngredientes(String ingredientes) {
        this.ingredientes = ingredientes;
    }

    public void setDificuldade(String dificuldade) {
        this.dificuldade = dificuldade;
    }

    public void setFavorita(boolean favorita) {
        this.favorita = favorita;
    }

    @Override
    public String toString() {
        return nome +
                "\nCategoria: " + categoria +
                "\nTempo: " + tempoPreparo + " min" +
                "\nIngredientes: " + ingredientes +
                "\nDificuldade: " + dificuldade +
                (favorita ? "\n★ Favorita" : "");
    }
}
