/**
 * Cabeçalho do trabalho: dados da faculdade, aluno, professor e tema das perguntas.
 * É exibido na tela assim que o programa é executado.
 * >>> Preencha os campos marcados com os seus dados. <<<
 */
public class Cabecalho {
    private static final String FACULDADE = "Unifan";
    private static final String CURSO     = "Engenharia de Software";
    private static final String ALUNO     = "Henzo junior barbosa vieira ";
    private static final String PROFESSOR = "Breno pimenta";
    private static final String TEMA      = "Elden Ring";

    public static void exibir() {
        String linha = "=".repeat(52);
        System.out.println(linha);
        System.out.println("  QUIZ - PERGUNTAS E RESPOSTAS");
        System.out.println(linha);
        System.out.println("  Faculdade : " + FACULDADE);
        System.out.println("  Curso     : " + CURSO);
        System.out.println("  Aluno     : " + ALUNO);
        System.out.println("  Professor : " + PROFESSOR);
        System.out.println("  Tema      : " + TEMA);
        System.out.println(linha);
    }
}
