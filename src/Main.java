import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Quiz de Elden Ring.
 * Regras: 15 questões, pontos por dificuldade (1/2/3),
 * bônus de +2 a partir de 3 acertos seguidos e uma dica 50/50 por partida (digite D).
 * O ranking é salvo em ranking.txt.
 */
public class Main {
    private static final int TOTAL_QUESTOES = 15;
    private static final int BONUS_SEQUENCIA = 2;
    private static final String ARQUIVO_RANKING = "ranking.txt";
    private static final char[] LETRAS = {'A', 'B', 'C', 'D', 'E', 'F'};

    private static boolean dicaDisponivel;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean rodando = true;

        while (rodando) {
            System.out.println();
            System.out.println("==============================");
            System.out.println("     QUIZ - ELDEN RING");
            System.out.println("==============================");
            System.out.println("1 - Jogar");
            System.out.println("2 - Ver ranking");
            System.out.println("3 - Sair");
            System.out.print("Escolha: ");

            String opcao = sc.nextLine().trim();
            switch (opcao) {
                case "1":
                    jogar(sc);
                    break;
                case "2":
                    exibirRanking();
                    break;
                case "3":
                    rodando = false;
                    System.out.println("Que a graça guie seus passos, Maculado.");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
        sc.close();
    }

    // ---------------------------------------------------------------- partida

    private static void jogar(Scanner sc) {
        System.out.print("Digite seu nome, Maculado: ");
        String nome = sc.nextLine().trim();
        if (nome.isEmpty()) nome = "Maculado";

        List<Questao> banco = carregarQuestoes();
        Collections.shuffle(banco);
        int total = Math.min(TOTAL_QUESTOES, banco.size());

        int pontos = 0, acertos = 0, sequencia = 0;
        dicaDisponivel = true;

        for (int i = 0; i < total; i++) {
            Questao q = banco.get(i);
            System.out.println();
            System.out.println("--- Questão " + (i + 1) + "/" + total + " [" + q.getNivel() + "] ---");

            int escolhida = perguntar(sc, q);

            if (q.estaCorreta(escolhida)) {
                sequencia++;
                acertos++;
                int ganho = q.getPontos() + (sequencia >= 3 ? BONUS_SEQUENCIA : 0);
                pontos += ganho;
                System.out.println("✔ Correto! +" + ganho + " pts"
                        + (sequencia >= 3 ? " (bônus de sequência x" + sequencia + ")" : ""));
            } else {
                sequencia = 0;
                System.out.println("✘ Errado! Resposta certa: " + q.getAlternativa(q.getIndiceCorreto()));
            }
            System.out.println("» " + q.getExplicacao());
        }

        double percentual = total == 0 ? 0 : (acertos * 100.0) / total;

        System.out.println();
        System.out.println("============= RESULTADO =============");
        System.out.println("Jogador : " + nome);
        System.out.println("Acertos : " + acertos + "/" + total);
        System.out.printf("Aproveitamento: %.0f%%%n", percentual);
        System.out.println("Pontos  : " + pontos);
        System.out.println("Título  : " + titulo(percentual));
        System.out.println("=====================================");

        salvarRanking(nome, pontos, acertos, total);
    }

    /** Mostra a questão e devolve o índice ORIGINAL da alternativa escolhida. */
    private static int perguntar(Scanner sc, Questao q) {
        int n = q.getTotalAlternativas();
        List<Integer> ordem = new ArrayList<>();
        for (int i = 0; i < n; i++) ordem.add(i);
        Collections.shuffle(ordem);

        boolean[] eliminada = new boolean[n]; // por posição exibida

        while (true) {
            System.out.println(q.getEnunciado());
            for (int pos = 0; pos < n; pos++) {
                if (!eliminada[pos]) {
                    System.out.println("  " + LETRAS[pos] + ") " + q.getAlternativa(ordem.get(pos)));
                }
            }
            System.out.print(dicaDisponivel
                    ? "Sua resposta (ou D para a Bênção de Melina): "
                    : "Sua resposta: ");

            String entrada = sc.nextLine().trim().toUpperCase();

            if (entrada.equals("D") && dicaDisponivel && n >= 4) {
                dicaDisponivel = false;
                int removidas = 0;
                for (int pos = 0; pos < n && removidas < 2; pos++) {
                    if (ordem.get(pos) != q.getIndiceCorreto()) {
                        eliminada[pos] = true;
                        removidas++;
                    }
                }
                System.out.println("✨ Melina elimina duas alternativas erradas!");
                continue;
            }

            if (entrada.length() == 1) {
                int pos = entrada.charAt(0) - 'A';
                if (pos >= 0 && pos < n && !eliminada[pos]) {
                    return ordem.get(pos);
                }
            }
            System.out.println("Opção inválida. Tente novamente.");
        }
    }

    private static String titulo(double p) {
        if (p >= 90) return "Lorde Elden";
        if (p >= 70) return "Cavaleiro da Ordem Dourada";
        if (p >= 50) return "Maculado Experiente";
        if (p >= 30) return "Maculado Novato";
        return "VOCÊ MORREU";
    }

    // ---------------------------------------------------------------- ranking

    private static void salvarRanking(String nome, int pontos, int acertos, int total) {
        try (PrintWriter out = new PrintWriter(new FileWriter(ARQUIVO_RANKING, true))) {
            out.println(nome.replace(";", ",") + ";" + pontos + ";" + acertos + ";" + total);
        } catch (IOException e) {
            System.out.println("Não foi possível salvar o ranking: " + e.getMessage());
        }
    }

    private static void exibirRanking() {
        List<String[]> lista = new ArrayList<>();
        File arquivo = new File(ARQUIVO_RANKING);

        if (arquivo.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
                String linha;
                while ((linha = br.readLine()) != null) {
                    String[] c = linha.split(";");
                    if (c.length != 4) continue;
                    try {
                        Integer.parseInt(c[1]); // valida a linha
                        lista.add(c);
                    } catch (NumberFormatException ignorada) {
                        // linha corrompida: ignora
                    }
                }
            } catch (IOException e) {
                System.out.println("Não foi possível ler o ranking: " + e.getMessage());
            }
        }

        lista.sort((a, b) -> Integer.parseInt(b[1]) - Integer.parseInt(a[1]));

        System.out.println();
        System.out.println("========== SALÃO DOS LORDES (TOP 5) ==========");
        if (lista.isEmpty()) {
            System.out.println("Nenhuma partida registrada ainda.");
        } else {
            int limite = Math.min(5, lista.size());
            for (int i = 0; i < limite; i++) {
                String[] c = lista.get(i);
                System.out.printf("%d. %-15s %3s pts  (%s/%s acertos)%n", i + 1, c[0], c[1], c[2], c[3]);
            }
        }
        System.out.println("==============================================");
    }

    // ---------------------------------------------------------------- questões
    // A primeira alternativa de cada questão é a correta (índice 0); o jogo embaralha na exibição.

    private static List<Questao> carregarQuestoes() {
        List<Questao> q = new ArrayList<>();

        q.add(new Questao("Qual empresa desenvolveu Elden Ring?",
                new String[]{"FromSoftware", "Capcom", "CD Projekt Red", "Bandai Namco Studios"}, 0, 1,
                "Elden Ring foi desenvolvido pela FromSoftware, a mesma de Dark Souls e Bloodborne."));

        q.add(new Questao("Em que ano Elden Ring foi lançado?",
                new String[]{"2022", "2020", "2021", "2023"}, 0, 1,
                "O jogo foi lançado em 25 de fevereiro de 2022."));

        q.add(new Questao("Qual autor de Game of Thrones colaborou com Hidetaka Miyazaki na mitologia do jogo?",
                new String[]{"George R. R. Martin", "J. R. R. Tolkien", "Brandon Sanderson", "Patrick Rothfuss"}, 0, 1,
                "George R. R. Martin escreveu a base do mundo e da história do jogo."));

        q.add(new Questao("Como são chamadas as terras onde se passa a aventura principal?",
                new String[]{"Terras Intermédias (Lands Between)", "Lordran", "Yharnam", "Drangleic"}, 0, 1,
                "As Terras Intermédias (Lands Between) são o cenário central do jogo."));

        q.add(new Questao("Como é chamado o personagem controlado pelo jogador?",
                new String[]{"Maculado (Tarnished)", "Morto-Vivo", "Caçador", "Escolhido"}, 0, 1,
                "O jogador é um Maculado, que retorna às Terras Intermédias para se tornar o Lorde Elden."));

        q.add(new Questao("Qual é o nome da montaria espiritual que o jogador invoca?",
                new String[]{"Torrente", "Epona", "Roach", "Shadowfax"}, 0, 1,
                "Torrente é o cavalo espiritual, obtido logo no início de Limgrave."));

        q.add(new Questao("Qual é a região inicial do jogo, após o tutorial?",
                new String[]{"Limgrave", "Liurnia", "Caelid", "Altus Plateau"}, 0, 1,
                "Limgrave é a primeira grande região aberta do mapa."));

        q.add(new Questao("Qual é o nome da gigantesca árvore dourada que domina o horizonte?",
                new String[]{"Erdtree", "Yggdrasil", "Árvore de Gwyn", "Great Tree"}, 0, 1,
                "A Erdtree é o símbolo da Ordem Dourada."));

        q.add(new Questao("Qual é o nome do DLC lançado em 2024?",
                new String[]{"Shadow of the Erdtree", "Crown of the Old Iron King", "The Ringed City", "Nightfarer"}, 0, 1,
                "Shadow of the Erdtree foi lançado em junho de 2024."));

        q.add(new Questao("Qual personagem permite ao jogador subir de nível nos Locais de Graça?",
                new String[]{"Melina", "Ranni", "Rennala", "Gideon Ofnir"}, 0, 2,
                "Melina oferece a habilidade de subir de nível em troca de ser aceita como acompanhante."));

        q.add(new Questao("Quem estilhaçou o Anel Elden, iniciando a Ruptura?",
                new String[]{"A Rainha Marika", "Godfrey", "Radahn", "Miquella"}, 0, 2,
                "Marika estilhaçou o Anel Elden, dando início à Ruptura (The Shattering)."));

        q.add(new Questao("Qual chefe é enfrentado logo após Radagon da Ordem Dourada?",
                new String[]{"Elden Beast", "Maliketh", "Godfrey, Primeiro Lorde Elden", "Rykard"}, 0, 2,
                "Após Radagon, o jogador enfrenta a Elden Beast, a forma divina do Anel Elden."));

        q.add(new Questao("Qual semideus é conhecido pelo título de 'Starscourge'?",
                new String[]{"General Radahn", "Godrick", "Mohg", "Morgott"}, 0, 2,
                "Radahn, o Starscourge, é enfrentado no Festival de Radahn, em Caelid."));

        q.add(new Questao("Qual item é necessário para acessar as Montanhas dos Gigantes?",
                new String[]{"Medalhão de Rold", "Chave de Pedra Imp", "Medalhão do Lobo Prateado", "Cinza de Marika"}, 0, 3,
                "O Medalhão de Rold (completo) é usado no elevador Grand Lift of Rold."));

        q.add(new Questao("Qual chefe opcional é conhecida como 'Blade of Miquella'?",
                new String[]{"Malenia", "Ranni", "Rennala", "Fia"}, 0, 3,
                "Malenia, Lâmina de Miquella, é famosa pela dificuldade e pela habilidade Waterfowl Dance."));

        return q;
    }
}