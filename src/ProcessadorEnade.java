import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

public class ProcessadorEnade {

    // Mapeamento dos arquivos
    private static final String[] ARQUIVOS_ALVO = {
            "microdados2023_arq6.txt",   // Idade
            "microdados2023_arq7.txt",   // Estado civil
            "microdados2023_arq8.txt",   // Cor
            "microdados2023_arq9.txt",   // Nacionalidade
            "microdados2023_arq10.txt",  // Escolaridade pai
            "microdados2023_arq11.txt",  // Escolaridade mãe
            "microdados2023_arq12.txt",  // Moradia
            "microdados2023_arq13.txt"   // Pessoas família
    };

    // Classes internas
    public static class ResultadoArquivo {
        public int numeroArquivo;
        public String nomeArquivo;
        public double valorNumerico;
        public Map<String, Double> porcentagens;
        public int totalRegistros;
        public long tempoProcessamento;

        public ResultadoArquivo(int numeroArquivo, String nomeArquivo) {
            this.numeroArquivo = numeroArquivo;
            this.nomeArquivo = nomeArquivo;
            this.porcentagens = new HashMap<>();
            this.valorNumerico = 0.0;
            this.totalRegistros = 0;
            this.tempoProcessamento = 0;
        }
    }

    public static class EstatisticasCompletas {
        public double idadeMedia;
        public Map<String, Double> estadoCivil;
        public Map<String, Double> cor;
        public Map<String, Double> nacionalidade;
        public double escolaridadePaiMedia;
        public double escolaridadeMaeMedia;
        public Map<String, Double> moradia;
        public double pessoasFamiliaMedia;
        public int totalRegistrosProcessados;
        public int arquivosProcessados;

        public EstatisticasCompletas() {
            this.idadeMedia = 0.0;
            this.estadoCivil = new HashMap<>();
            this.cor = new HashMap<>();
            this.nacionalidade = new HashMap<>();
            this.escolaridadePaiMedia = 0.0;
            this.escolaridadeMaeMedia = 0.0;
            this.moradia = new HashMap<>();
            this.pessoasFamiliaMedia = 0.0;
            this.totalRegistrosProcessados = 0;
            this.arquivosProcessados = 0;
        }
    }

    // Classe interna para processamento de arquivos
    private class ProcessadorArquivoTask implements Callable<ResultadoArquivo> {
        private final String arquivo;
        private final int numeroArquivo;

        public ProcessadorArquivoTask(String arquivo, int numeroArquivo) {
            this.arquivo = arquivo;
            this.numeroArquivo = numeroArquivo;
        }

        @Override
        public ResultadoArquivo call() throws Exception {
            long inicio = System.currentTimeMillis();
            ResultadoArquivo resultado = new ResultadoArquivo(numeroArquivo, arquivo);

            System.out.println("Processando " + arquivo + " na thread: " + Thread.currentThread().getName());

            try {
                switch (numeroArquivo) {
                    case 6: resultado = processarIdade(arquivo); break;
                    case 7: resultado = processarEstadoCivil(arquivo); break;
                    case 8: resultado = processarCor(arquivo); break;
                    case 9: resultado = processarNacionalidade(arquivo); break;
                    case 10: resultado = processarEscolaridadePai(arquivo); break;
                    case 11: resultado = processarEscolaridadeMae(arquivo); break;
                    case 12: resultado = processarMoradia(arquivo); break;
                    case 13: resultado = processarPessoasFamilia(arquivo); break;
                    default:
                        System.out.println("Arquivo não processável: " + arquivo);
                        resultado.totalRegistros = 0;
                        break;
                }
            } catch (Exception e) {
                System.err.println("Erro ao processar " + arquivo + ": " + e.getMessage());
                e.printStackTrace();
            }

            resultado.tempoProcessamento = System.currentTimeMillis() - inicio;
            if (resultado.totalRegistros > 0) {
                System.out.printf("✅ %s processado: %,d registros em %.3f segundos%n",
                        arquivo, resultado.totalRegistros, resultado.tempoProcessamento / 1000.0);
            } else {
                System.out.printf("⚠️ %s sem registros válidos%n", arquivo);
            }

            return resultado;
        }
    }

    // Dicionários de mapeamento
    private static final Map<String, String> ESTADO_CIVIL_MAP = criarEstadoCivilMap();
    private static final Map<String, String> COR_MAP = criarCorMap();
    private static final Map<String, String> NACIONALIDADE_MAP = criarNacionalidadeMap();
    private static final Map<String, String> MORADIA_MAP = criarMoradiaMap();
    private static final Map<String, Integer> ESCOLARIDADE_NUM_MAP = criarEscolaridadeNumMap();
    private static final Map<String, Integer> PESSOAS_FAMILIA_MAP = criarPessoasFamiliaMap();

    // Métodos para criar os maps
    private static Map<String, String> criarEstadoCivilMap() {
        Map<String, String> map = new HashMap<>();
        map.put("A", "Solteiro(a)");
        map.put("B", "Casado(a)");
        map.put("C", "Separado(a) judicialmente/divorciado(a)");
        map.put("D", "Viúvo(a)");
        map.put("E", "Outro");
        map.put("1", "Solteiro(a)");
        map.put("2", "Casado(a)");
        map.put("3", "Separado(a) judicialmente/divorciado(a)");
        map.put("4", "Viúvo(a)");
        map.put("5", "Outro");
        return map;
    }

    private static Map<String, String> criarCorMap() {
        Map<String, String> map = new HashMap<>();
        map.put("A", "Branca");
        map.put("B", "Preta");
        map.put("C", "Amarela");
        map.put("D", "Parda");
        map.put("E", "Indígena");
        map.put("F", "Não quero declarar");
        map.put("1", "Branca");
        map.put("2", "Preta");
        map.put("3", "Amarela");
        map.put("4", "Parda");
        map.put("5", "Indígena");
        map.put("6", "Não quero declarar");
        return map;
    }

    private static Map<String, String> criarNacionalidadeMap() {
        Map<String, String> map = new HashMap<>();
        map.put("A", "Brasileira");
        map.put("B", "Brasileira naturalizada");
        map.put("C", "Estrangeira");
        map.put("1", "Brasileira");
        map.put("2", "Brasileira naturalizada");
        map.put("3", "Estrangeira");
        return map;
    }

    private static Map<String, String> criarMoradiaMap() {
        Map<String, String> map = new HashMap<>();
        map.put("A", "Em casa ou apartamento, sozinho");
        map.put("B", "Em casa ou apartamento, com pais e/ou parentes");
        map.put("C", "Em casa ou apartamento, com cônjuge e/ou filhos");
        map.put("D", "Em casa ou apartamento, com outras pessoas");
        map.put("E", "Em alojamento universitário");
        map.put("F", "Outros tipos de habitação");
        map.put("1", "Em casa ou apartamento, sozinho");
        map.put("2", "Em casa ou apartamento, com pais e/ou parentes");
        map.put("3", "Em casa ou apartamento, com cônjuge e/ou filhos");
        map.put("4", "Em casa ou apartamento, com outras pessoas");
        map.put("5", "Em alojamento universitário");
        map.put("6", "Outros tipos de habitação");
        return map;
    }

    private static Map<String, Integer> criarPessoasFamiliaMap() {
        Map<String, Integer> map = new HashMap<>();
        map.put("A", 0);
        map.put("B", 1);
        map.put("C", 2);
        map.put("D", 3);
        map.put("E", 4);
        map.put("F", 5);
        map.put("G", 6);
        map.put("H", 7);
        map.put("1", 0);
        map.put("2", 1);
        map.put("3", 2);
        map.put("4", 3);
        map.put("5", 4);
        map.put("6", 5);
        map.put("7", 6);
        map.put("8", 7);
        return map;
    }

    private static Map<String, Integer> criarEscolaridadeNumMap() {
        Map<String, Integer> map = new HashMap<>();
        map.put("A", 0);
        map.put("B", 1);
        map.put("C", 2);
        map.put("D", 3);
        map.put("E", 4);
        map.put("F", 5);
        map.put("1", 0);
        map.put("2", 1);
        map.put("3", 2);
        map.put("4", 3);
        map.put("5", 4);
        map.put("6", 5);
        return map;
    }

    // Métodos públicos principais
    public List<String> verificarArquivosExistentes() {
        List<String> existentes = new ArrayList<>();
        for (String arquivo : ARQUIVOS_ALVO) {
            // Primeiro tenta encontrar como recurso no classpath
            InputStream resourceStream = getClass().getClassLoader().getResourceAsStream(arquivo);
            if (resourceStream != null) {
                System.out.println("✅ " + arquivo + " (encontrado no classpath)");
                existentes.add(arquivo);
                try { resourceStream.close(); } catch (IOException e) {}
                continue;
            }

            // Se não encontrou no classpath, tenta como arquivo normal
            File file = new File(arquivo);
            if (file.exists() && file.isFile()) {
                System.out.println("✅ " + arquivo + " (" + file.length() + " bytes)");
                existentes.add(arquivo);
            } else {
                System.out.println("❌ " + arquivo + " (não encontrado)");
            }
        }
        return existentes;
    }

    public EstatisticasCompletas processamentoParalelo(List<String> arquivos) {
        ExecutorService executor = Executors.newFixedThreadPool(arquivos.size());
        List<Future<ResultadoArquivo>> resultados = new ArrayList<>();
        EstatisticasCompletas stats = new EstatisticasCompletas();

        try {
            for (String arquivo : arquivos) {
                int numeroReal = obterNumeroArquivo(arquivo);
                Future<ResultadoArquivo> future = executor.submit(new ProcessadorArquivoTask(arquivo, numeroReal));
                resultados.add(future);
            }

            for (Future<ResultadoArquivo> future : resultados) {
                ResultadoArquivo resultado = future.get();
                processarResultadoIndividual(stats, resultado);
            }
        } catch (Exception e) {
            System.err.println("Erro no processamento paralelo: " + e.getMessage());
            e.printStackTrace();
        } finally {
            executor.shutdown();
        }

        return stats;
    }

    public EstatisticasCompletas processamentoSequencial(List<String> arquivos) {
        EstatisticasCompletas stats = new EstatisticasCompletas();

        for (String arquivo : arquivos) {
            System.out.println("Processando " + arquivo + " sequencialmente");
            try {
                int numeroReal = obterNumeroArquivo(arquivo);
                ProcessadorArquivoTask processador = new ProcessadorArquivoTask(arquivo, numeroReal);
                ResultadoArquivo resultado = processador.call();
                processarResultadoIndividual(stats, resultado);
            } catch (Exception e) {
                System.err.println("Erro ao processar " + arquivo + ": " + e.getMessage());
            }
        }

        return stats;
    }

    public void exibirResultadosCompletos(EstatisticasCompletas stats) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("RESULTADOS ENADE 2023");
        System.out.println("=".repeat(60));

        System.out.printf("\n1. IDADE MÉDIA DOS INSCRITOS: %.1f anos%n", stats.idadeMedia);

        System.out.println("\n2. ESTADO CIVIL (%):");
        exibirPorcentagensFormatadas(stats.estadoCivil, ESTADO_CIVIL_MAP);

        System.out.println("\n3. COR/RAÇA (%):");
        exibirPorcentagensFormatadas(stats.cor, COR_MAP);

        System.out.println("\n4. NACIONALIDADE (%):");
        exibirPorcentagensFormatadas(stats.nacionalidade, NACIONALIDADE_MAP);

        System.out.println("\n5. ESCOLARIDADE DOS PAIS:");
        String[] niveisEscolaridade = {"Nenhuma", "Fundamental (1º-5º)", "Fundamental (6º-9º)",
                "Ensino Médio", "Graduação", "Pós-graduação"};
        int nivelPai = (int) stats.escolaridadePaiMedia;
        int nivelMae = (int) stats.escolaridadeMaeMedia;

        System.out.printf("   Pai: %.2f (%s)%n", stats.escolaridadePaiMedia,
                nivelPai < niveisEscolaridade.length ? niveisEscolaridade[nivelPai] : "N/A");
        System.out.printf("   Mãe: %.2f (%s)%n", stats.escolaridadeMaeMedia,
                nivelMae < niveisEscolaridade.length ? niveisEscolaridade[nivelMae] : "N/A");

        System.out.println("\n6. MORADIA (%):");
        exibirPorcentagensFormatadas(stats.moradia, MORADIA_MAP);

        System.out.printf("\n7. PESSOAS NA FAMÍLIA (média): %.1f pessoas%n", stats.pessoasFamiliaMedia);
    }

    // Métodos privados auxiliares
    private int obterNumeroArquivo(String nomeArquivo) {
        if (nomeArquivo.contains("arq6")) return 6;
        if (nomeArquivo.contains("arq7")) return 7;
        if (nomeArquivo.contains("arq8")) return 8;
        if (nomeArquivo.contains("arq9")) return 9;
        if (nomeArquivo.contains("arq10")) return 10;
        if (nomeArquivo.contains("arq11")) return 11;
        if (nomeArquivo.contains("arq12")) return 12;
        if (nomeArquivo.contains("arq13")) return 13;
        return -1;
    }

    private void processarResultadoIndividual(EstatisticasCompletas stats, ResultadoArquivo resultado) {
        int numeroArquivo = resultado.numeroArquivo;

        switch (numeroArquivo) {
            case 6: stats.idadeMedia = resultado.valorNumerico; break;
            case 7: stats.estadoCivil = resultado.porcentagens; break;
            case 8: stats.cor = resultado.porcentagens; break;
            case 9: stats.nacionalidade = resultado.porcentagens; break;
            case 10: stats.escolaridadePaiMedia = resultado.valorNumerico; break;
            case 11: stats.escolaridadeMaeMedia = resultado.valorNumerico; break;
            case 12: stats.moradia = resultado.porcentagens; break;
            case 13: stats.pessoasFamiliaMedia = resultado.valorNumerico; break;
        }

        stats.totalRegistrosProcessados += resultado.totalRegistros;
        stats.arquivosProcessados++;
    }

    private void exibirPorcentagensFormatadas(Map<String, Double> porcentagens, Map<String, String> mapaTraducao) {
        if (porcentagens != null && !porcentagens.isEmpty()) {
            List<Map.Entry<String, Double>> entries = new ArrayList<>(porcentagens.entrySet());
            entries.sort((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()));

            for (Map.Entry<String, Double> entry : entries) {
                String descricao = mapaTraducao.getOrDefault(entry.getKey(), entry.getKey());
                System.out.printf("   %-45s: %6.2f%%%n", descricao, entry.getValue());
            }
        } else {
            System.out.println("   (Dados não disponíveis)");
        }
    }

    // Métodos de processamento de arquivos individuais
    private ResultadoArquivo processarIdade(String arquivo) throws IOException {
        ResultadoArquivo resultado = new ResultadoArquivo(6, arquivo);

        try (BufferedReader br = getBufferedReader(arquivo)) {
            String linha;
            double soma = 0;
            int count = 0;

            br.readLine(); // Pular cabeçalho

            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(";");
                if (campos.length >= 3) {
                    try {
                        String idadeStr = campos[2].trim();
                        if (!idadeStr.isEmpty()) {
                            int idade = Integer.parseInt(idadeStr);
                            soma += idade;
                            count++;
                        }
                    } catch (NumberFormatException e) {
                        // Ignorar linhas com idade inválida
                    }
                }
            }

            resultado.valorNumerico = count > 0 ? soma / count : 0.0;
            resultado.totalRegistros = count;
        } catch (Exception e) {
            System.err.println("Erro no processamento de idade: " + e.getMessage());
            resultado.totalRegistros = 0;
        }

        return resultado;
    }

    private ResultadoArquivo processarEstadoCivil(String arquivo) throws IOException {
        return processarCategorico(arquivo, 7, 2);
    }

    private ResultadoArquivo processarCor(String arquivo) throws IOException {
        return processarCategorico(arquivo, 8, 2);
    }

    private ResultadoArquivo processarNacionalidade(String arquivo) throws IOException {
        return processarCategorico(arquivo, 9, 2);
    }

    private ResultadoArquivo processarMoradia(String arquivo) throws IOException {
        return processarCategorico(arquivo, 12, 2);
    }

    private ResultadoArquivo processarCategorico(String arquivo, int numeroArquivo, int indice) throws IOException {
        ResultadoArquivo resultado = new ResultadoArquivo(numeroArquivo, arquivo);

        try (BufferedReader br = getBufferedReader(arquivo)) {
            String linha;
            Map<String, AtomicInteger> contagens = new HashMap<>();
            int total = 0;

            br.readLine(); // Pular cabeçalho

            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(";");
                if (campos.length > indice) {
                    String categoria = campos[indice].trim();
                    if (!categoria.isEmpty()) {
                        contagens.computeIfAbsent(categoria, k -> new AtomicInteger()).incrementAndGet();
                        total++;
                    }
                }
            }

            for (Map.Entry<String, AtomicInteger> entry : contagens.entrySet()) {
                double porcentagem = total > 0 ? (entry.getValue().get() * 100.0) / total : 0.0;
                resultado.porcentagens.put(entry.getKey(), porcentagem);
            }
            resultado.totalRegistros = total;
        } catch (Exception e) {
            System.err.println("Erro no processamento categórico: " + e.getMessage());
            resultado.totalRegistros = 0;
        }

        return resultado;
    }

    private ResultadoArquivo processarEscolaridadePai(String arquivo) throws IOException {
        return processarEscolaridade(arquivo, 10, 2);
    }

    private ResultadoArquivo processarEscolaridadeMae(String arquivo) throws IOException {
        return processarEscolaridade(arquivo, 11, 2);
    }

    private ResultadoArquivo processarEscolaridade(String arquivo, int numeroArquivo, int indice) throws IOException {
        ResultadoArquivo resultado = new ResultadoArquivo(numeroArquivo, arquivo);

        try (BufferedReader br = getBufferedReader(arquivo)) {
            String linha;
            double soma = 0;
            int count = 0;

            br.readLine(); // Pular cabeçalho

            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(";");
                if (campos.length > indice) {
                    String valor = campos[indice].trim();
                    if (!valor.isEmpty() && ESCOLARIDADE_NUM_MAP.containsKey(valor)) {
                        soma += ESCOLARIDADE_NUM_MAP.get(valor);
                        count++;
                    }
                }
            }

            resultado.valorNumerico = count > 0 ? soma / count : 0.0;
            resultado.totalRegistros = count;
        } catch (Exception e) {
            System.err.println("Erro no processamento de escolaridade: " + e.getMessage());
            resultado.totalRegistros = 0;
        }

        return resultado;
    }

    private ResultadoArquivo processarPessoasFamilia(String arquivo) throws IOException {
        ResultadoArquivo resultado = new ResultadoArquivo(13, arquivo);

        try (BufferedReader br = getBufferedReader(arquivo)) {
            String linha;
            double soma = 0;
            int count = 0;

            br.readLine(); // Pular cabeçalho

            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(";");
                if (campos.length >= 3) {
                    String valor = campos[2].trim();
                    if (!valor.isEmpty() && PESSOAS_FAMILIA_MAP.containsKey(valor)) {
                        soma += PESSOAS_FAMILIA_MAP.get(valor);
                        count++;
                    }
                }
            }

            resultado.valorNumerico = count > 0 ? soma / count : 0.0;
            resultado.totalRegistros = count;
        } catch (Exception e) {
            System.err.println("Erro no processamento de pessoas da família: " + e.getMessage());
            resultado.totalRegistros = 0;
        }

        return resultado;
    }

    // Método auxiliar para obter BufferedReader tanto de arquivo quanto de recurso
    private BufferedReader getBufferedReader(String arquivo) throws IOException {
        InputStream resourceStream = getClass().getClassLoader().getResourceAsStream(arquivo);
        if (resourceStream != null) {
            return new BufferedReader(new InputStreamReader(resourceStream));
        } else {
            return new BufferedReader(new FileReader(arquivo));
        }
    }
}