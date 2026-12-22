package br.lutaanime;

public enum Raca {
    ASTRAL("Astral", 4, 1, 0.00),
    MALEAVEL("Maleável", 10, 0, 0.00),
    BIOANDROIDE("Bioandroide", 6, 1, 0.00),
    GLACIAL("Glacial", 0, 1, 0.15);

    public final String nome;
    public final double vida, dano, velocidade;

    Raca(String nome, double vida, double dano, double velocidade) {
        this.nome = nome;
        this.vida = vida;
        this.dano = dano;
        this.velocidade = velocidade;
    }
}
