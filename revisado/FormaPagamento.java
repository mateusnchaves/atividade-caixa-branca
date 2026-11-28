import java.util.Locale;
import java.util.Optional;

/**
 * Formas de pagamento aceitas pelo {@link ProcessadorPedidos}.
 *
 * <p>Substitui as strings soltas ("PIX", "CREDITO") do código original. Com um
 * enum, o compilador impede valores inexistentes e o {@code default} silencioso
 * do switch original (que dava acréscimo zero para qualquer texto desconhecido)
 * deixa de existir.</p>
 */
public enum FormaPagamento {
    PIX,
    CREDITO;

    /**
     * Converte o código textual recebido de fora (tela, API, arquivo) para o enum.
     *
     * <p>Espaços nas pontas são removidos e a comparação ignora maiúsculas/minúsculas,
     * para que "credito" não escape do acréscimo como acontecia no original.</p>
     *
     * @param codigo texto informado pelo chamador (pode ser {@code null})
     * @return a forma de pagamento correspondente, ou {@code Optional.empty()} se o
     *         código for nulo, vazio ou desconhecido
     */
    public static Optional<FormaPagamento> deCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        String normalizado = codigo.trim().toUpperCase(Locale.ROOT);
        for (FormaPagamento forma : values()) {
            if (forma.name().equals(normalizado)) {
                return Optional.of(forma);
            }
        }
        return Optional.empty();
    }
}
