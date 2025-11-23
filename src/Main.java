import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== PROCESSADOR DE MICRODADOS ENADE 2023 ===");
        System.out.println("Processando arquivos 6 a 13\n");

        System.out.println("Diretório de execução: " + System.getProperty("user.dir"));

        ProcessadorEnade processador = new ProcessadorEnade();

        // Verificar quais arquivos existem
        List<String> arquivosExistentes = processador.verificarArquivosExistentes();

        if (arquivosExistentes.isEmpty()) {
            System.out.println("\nNenhum arquivo de microdados encontrado no diretório de execução!");
            System.out.println("Diretório atual: " + System.getProperty("user.dir"));
            System.out.println("\nCertifique-se de que os arquivos estão em:");
            System.out.println("- " + System.getProperty("user.dir"));
            System.out.println("- Ou no classpath do projeto");
            return;
        }

        System.out.println("\nArquivos encontrados: " + arquivosExistentes.size() + "/8");

        // Processamento paralelo
        System.out.println("\n=== PROCESSAMENTO PARALELO ===");
        long inicioParalelo = System.currentTimeMillis();
        ProcessadorEnade.EstatisticasCompletas resultadoParalelo = processador.processamentoParalelo(arquivosExistentes);
        long tempoParalelo = System.currentTimeMillis() - inicioParalelo;

        // Processamento sequencial
        System.out.println("\n=== PROCESSAMENTO SEQUENCIAL ===");
        long inicioSequencial = System.currentTimeMillis();
        ProcessadorEnade.EstatisticasCompletas resultadoSequencial = processador.processamentoSequencial(arquivosExistentes);
        long tempoSequencial = System.currentTimeMillis() - inicioSequencial;

        // Exibir resultados
        processador.exibirResultadosCompletos(resultadoParalelo);

        // Comparação de tempos
        System.out.println("\n=== COMPARAÇÃO DE DESEMPENHO ===");
        System.out.printf("Tempo processamento paralelo:  %.3f segundos%n", tempoParalelo / 1000.0);
        System.out.printf("Tempo processamento sequencial: %.3f segundos%n", tempoSequencial / 1000.0);

        if (tempoParalelo < tempoSequencial) {
            double ganho = ((double)(tempoSequencial - tempoParalelo) / tempoSequencial) * 100;
            System.out.printf("O processamento paralelo foi %.1f%% mais rápido!%n", ganho);
        } else {
            double perda = ((double)(tempoParalelo - tempoSequencial) / tempoSequencial) * 100;
            System.out.printf("O processamento sequencial foi %.1f%% mais rápido!%n", perda);
        }
    }
}