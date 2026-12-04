/**
 * Representa uma questão de múltipla escolha do quiz.
 * Dificuldade: 1 = Fácil, 2 = Médio, 3 = Difícil (também vale como pontuação).
 */
public class Questao {
    private final String enunciado;
    private final String[] alternativas;
    private final int indiceCorreto;
    private final int dificuldade;
    private final String explicacao;

    public Questao(String enunciado, String[] alternativas, int indiceCorreto,
                   int dificuldade, String explicacao) {
        this.enunciado = enunciado;
        this.alternativas = alternativas.clone();
        this.indiceCorreto = indiceCorreto;
        this.dificuldade = dificuldade;
        this.explicacao = explicacao;
    }

    public String getEnunciado() { return enunciado; }
    public String getAlternativa(int i) { return alternativas[i]; }
    public int getTotalAlternativas() { return alternativas.length; }
    public int getIndiceCorreto() { return indiceCorreto; }
    public int getPontos() { return dificuldade; }
    public String getExplicacao() { return explicacao; }

    public String getNivel() {
        switch (dificuldade) {
            case 1:  return "Fácil";
            case 2:  return "Médio";
            default: return "Difícil";
        }
    }

    public boolean estaCorreta(int indice) {
        return indice == indiceCorreto;
    }
}