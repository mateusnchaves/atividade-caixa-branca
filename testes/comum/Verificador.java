import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Mini-framework de teste sem dependências externas (só o JDK).
 *
 * <p>Cada caso registra: ID, método, caminho coberto, pré-condição, entrada, resultado
 * esperado, resultado observado e situação (PASSOU/FALHOU). O observado vem da execução
 * real; se a execução lançar exceção, o observado vira "exceção Tipo: mensagem".</p>
 *
 * <p>O resultado esperado é comparado como texto. Se terminar com {@code *}, basta o
 * observado começar com o texto antes do asterisco (útil para mensagens de exceção).</p>
 */
public final class Verificador {

    private final String titulo;
    private final List<String[]> resultados = new ArrayList<>();
    private int passou;
    private int falhou;

    public Verificador(String titulo) {
        this.titulo = titulo;
        System.out.println("==================================================================");
        System.out.println(titulo);
        System.out.println("Executado em: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("Java: " + System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")");
        System.out.println("==================================================================");
    }

    public void caso(String id, String metodo, String caminho, String preCondicao, String entrada,
                     String esperado, Callable<Object> execucao) {
        String observado;
        try {
            observado = String.valueOf(execucao.call());
        } catch (Exception e) {
            observado = "exceção " + e.getClass().getSimpleName()
                    + (e.getMessage() != null ? ": " + e.getMessage() : "");
        }
        boolean ok = esperado.endsWith("*")
                ? observado.startsWith(esperado.substring(0, esperado.length() - 1))
                : esperado.equals(observado);
        if (ok) {
            passou++;
        } else {
            falhou++;
        }
        String situacao = ok ? "PASSOU" : "FALHOU";
        resultados.add(new String[] {id, metodo, caminho, preCondicao, entrada, esperado, observado, situacao});

        System.out.println();
        System.out.println("[" + id + "] " + situacao + "  |  " + metodo + "  |  caminho: " + caminho);
        System.out.println("   Pré-condição: " + preCondicao);
        System.out.println("   Entrada.....: " + entrada);
        System.out.println("   Esperado....: " + esperado);
        System.out.println("   Observado...: " + observado);
    }

    /** Imprime o resumo, grava a tabela Markdown (se pedido) e devolve o número de falhas. */
    public int finalizar(String[] args) throws IOException {
        System.out.println();
        System.out.println("------------------------------------------------------------------");
        System.out.println("RESUMO: " + (passou + falhou) + " casos | " + passou + " passaram | " + falhou + " falharam");
        System.out.println("------------------------------------------------------------------");
        if (args.length > 0) {
            Path destino = Paths.get(args[0]);
            if (destino.getParent() != null) {
                Files.createDirectories(destino.getParent());
            }
            StringBuilder md = new StringBuilder();
            md.append("# ").append(titulo).append("\n\n");
            md.append("Gerado automaticamente em ")
              .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
              .append(" | Java ").append(System.getProperty("java.version")).append("\n\n");
            md.append("| ID | Método | Caminho | Pré-condição | Entrada | Esperado | Observado | Situação |\n");
            md.append("|---|---|---|---|---|---|---|---|\n");
            for (String[] r : resultados) {
                md.append("|");
                for (String celula : r) {
                    md.append(" ").append(celula.replace("|", "\\|")).append(" |");
                }
                md.append("\n");
            }
            md.append("\n**Resumo:** ").append(passou + falhou).append(" casos, ")
              .append(passou).append(" passaram, ").append(falhou).append(" falharam.\n");
            Files.write(destino, md.toString().getBytes(StandardCharsets.UTF_8));
            System.out.println("Tabela gravada em: " + destino);
        }
        return falhou;
    }

    // ------------------------------------------------------------------ formatação

    /**
     * Formata um double monetário. Se o valor cabe em 2 casas, mostra com 2 casas
     * ("50.00"); se tem mais casas (erro de ponto flutuante ou falta de arredondamento),
     * mostra o valor exato do double ("0.30000000000000004") para o defeito ficar visível.
     */
    public static String dinheiro(double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            return String.valueOf(valor);
        }
        BigDecimal bd = BigDecimal.valueOf(valor);
        return bd.scale() <= 2 ? bd.setScale(2).toPlainString() : bd.toPlainString();
    }

    public static String dinheiro(BigDecimal valor) {
        return valor == null ? "null" : valor.toPlainString();
    }
}
