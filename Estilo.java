package br.lutaanime;

public enum Estilo {
    PUNHO("Punho", 0, 3, 0.00),
    ENERGIA("Energia", 0, 1, 0.15),
    EQUILIBRIO("Equilíbrio", 4, 1, 0.05);

    public final String nome;
    public final double vida, dano, velocidade;

    Estilo(String nome, double vida, double dano, double velocidade) {
        this.nome = nome;
        this.vida = vida;
        this.dano = dano;
        this.velocidade = velocidade;
    }
}
