import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Processa pedidos: soma os itens, aplica desconto VIP, soma o acréscimo da forma de
 * pagamento e registra o resultado. <b>Versão revisada</b> do código legado
 * (a cópia intacta está em {@code original/ProcessadorPedidos.java}).
 *
 * <h2>Regras de negócio preservadas do original</h2>
 * <ul>
 *   <li>PIX: sem acréscimo.</li>
 *   <li>CREDITO à vista (1 parcela): acréscimo de 3% sobre o subtotal.</li>
 *   <li>CREDITO parcelado (2 ou mais parcelas): acréscimo de 8% sobre o subtotal.</li>
 *   <li>Cliente VIP com subtotal <b>estritamente maior</b> que R$ 100,00 recebe 10% de
 *       desconto, aplicado <b>antes</b> do acréscimo (mesma ordem do original).</li>
 * </ul>
 *
 * <h2>Principais mudanças (detalhes no README, seção 8)</h2>
 * <ul>
 *   <li>Valores monetários em {@link BigDecimal}, arredondados para centavos (HALF_UP),
 *       em vez de {@code double}.</li>
 *   <li>Validação explícita da entrada: lista nula/vazia, preço negativo, NaN ou infinito,
 *       forma de pagamento desconhecida e número de parcelas inválido são <b>rejeitados</b>
 *       com motivo, em vez de ignorados ou "engolidos" por um {@code catch} vazio.</li>
 *   <li>O estado {@code aprovado} é reiniciado a cada chamada: um pedido inválido nunca
 *       devolve {@code true} herdado de um pedido anterior.</li>
 *   <li>Nenhum {@code catch} vazio: erros inesperados (defeitos de programação) se propagam.</li>
 * </ul>
 *
 * <p>Os métodos públicos são {@code synchronized} porque a classe guarda estado
 * (último resultado) e pode ser compartilhada entre threads.</p>
 */
public class ProcessadorPedidos {

    /** Acréscimo do crédito à vista (1 parcela): 3%. */
    public static final BigDecimal TAXA_CREDITO_A_VISTA = new BigDecimal("0.03");
    /** Acréscimo do crédito parcelado (2 ou mais parcelas): 8%. */
    public static final BigDecimal TAXA_CREDITO_PARCELADO = new BigDecimal("0.08");
    /** Subtotal a partir do qual (exclusive) o VIP ganha desconto. */
    public static final BigDecimal LIMITE_DESCONTO_VIP = new BigDecimal("100.00");
    /** Fator aplicado ao subtotal do VIP: 0,90 = 10% de desconto. */
    public static final BigDecimal FATOR_DESCONTO_VIP = new BigDecimal("0.90");
    /**
     * Máximo de parcelas no crédito. PREMISSA: o código original não define limite;
     * 12 foi adotado como valor usual de mercado e deve ser confirmado com o negócio.
     */
    public static final int MAX_PARCELAS_CREDITO = 12;

    private static final int CASAS_DECIMAIS = 2;
    private static final RoundingMode ARREDONDAMENTO = RoundingMode.HALF_UP;

    /** Total do último pedido APROVADO (não muda quando um pedido é rejeitado). */
    private BigDecimal ultimoTotal = BigDecimal.ZERO.setScale(CASAS_DECIMAIS);
    /** Resultado da última chamada de {@link #processar}. */
    private boolean aprovado;
    /** Motivo da última rejeição; {@code null} quando a última chamada foi aprovada. */
    private String motivoRejeicao;

    /**
     * Calcula o acréscimo cobrado pela forma de pagamento.
     *
     * @param pagamento forma de pagamento (obrigatória)
     * @param subtotal  subtotal já com desconto, não negativo (obrigatório)
     * @param parcelas  PIX: exatamente 1; CREDITO: de 1 a {@value #MAX_PARCELAS_CREDITO}
     * @return acréscimo em reais, com 2 casas decimais
     * @throws IllegalArgumentException se algum argumento for inválido
     */
    public BigDecimal calcularAcrescimo(FormaPagamento pagamento, BigDecimal subtotal, int parcelas) {
        if (pagamento == null) {
            throw new IllegalArgumentException("Forma de pagamento é obrigatória.");
        }
        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException("Subtotal deve ser informado e não pode ser negativo.");
        }
        String erroParcelas = validarParcelas(pagamento, parcelas);
        if (erroParcelas != null) {
            throw new IllegalArgumentException(erroParcelas);
        }

        BigDecimal taxa;
        switch (pagamento) {
            case PIX:
                taxa = BigDecimal.ZERO;
                break;
            case CREDITO:
                taxa = parcelas > 1 ? TAXA_CREDITO_PARCELADO : TAXA_CREDITO_A_VISTA;
                break;
            default:
                // Só acontece se alguém criar uma nova forma no enum sem definir a regra:
                // falha alta em vez de cobrar zero em silêncio (defeito do original).
                throw new IllegalStateException("Forma de pagamento sem regra de acréscimo: " + pagamento);
        }
        return subtotal.multiply(taxa).setScale(CASAS_DECIMAIS, ARREDONDAMENTO);
    }

    /**
     * Valida e processa um pedido.
     *
     * <p>Se a entrada for inválida, o pedido é rejeitado: o método devolve {@code false},
     * {@link #getMotivoRejeicao()} informa o motivo e {@link #getUltimoTotal()} continua com
     * o total do último pedido aprovado. Nenhuma exceção é capturada e descartada.</p>
     *
     * @param precos    preços dos itens: ao menos um, todos finitos e não negativos
     * @param pagamento código da forma de pagamento ("PIX" ou "CREDITO"; ignora caixa e espaços)
     * @param vip       se o cliente é VIP
     * @param parcelas  número de parcelas (ver {@link #calcularAcrescimo})
     * @return {@code true} se o pedido foi aprovado nesta chamada
     */
    public synchronized boolean processar(double[] precos, String pagamento, boolean vip, int parcelas) {
        aprovado = false;          // nunca herdar a aprovação de um pedido anterior
        motivoRejeicao = null;

        Optional<FormaPagamento> forma = FormaPagamento.deCodigo(pagamento);
        String erro = validarPedido(precos, forma, pagamento, parcelas);
        if (erro != null) {
            motivoRejeicao = erro;
            return false;
        }

        BigDecimal subtotal = somarItens(precos);
        if (vip && subtotal.compareTo(LIMITE_DESCONTO_VIP) > 0) {
            subtotal = subtotal.multiply(FATOR_DESCONTO_VIP).setScale(CASAS_DECIMAIS, ARREDONDAMENTO);
        }
        BigDecimal total = subtotal.add(calcularAcrescimo(forma.get(), subtotal, parcelas));

        ultimoTotal = total;
        aprovado = true;
        return true;
    }

    /** @return total do último pedido aprovado (R$ 0,00 se nenhum foi aprovado ainda) */
    public synchronized BigDecimal getUltimoTotal() {
        return ultimoTotal;
    }

    /** @return resultado da última chamada de {@link #processar} */
    public synchronized boolean isAprovado() {
        return aprovado;
    }

    /** @return motivo da última rejeição, ou {@code null} se a última chamada foi aprovada */
    public synchronized String getMotivoRejeicao() {
        return motivoRejeicao;
    }

    // ------------------------------------------------------------------ auxiliares

    /** Devolve a mensagem do primeiro problema encontrado, ou {@code null} se estiver tudo certo. */
    private static String validarPedido(double[] precos, Optional<FormaPagamento> forma,
                                        String codigoInformado, int parcelas) {
        if (precos == null || precos.length == 0) {
            return "O pedido deve ter ao menos um item.";
        }
        for (int i = 0; i < precos.length; i++) {
            double preco = precos[i];
            if (Double.isNaN(preco) || Double.isInfinite(preco) || preco < 0) {
                return "Preço inválido no item " + i + ": " + preco
                        + " (deve ser um número finito e não negativo).";
            }
        }
        if (!forma.isPresent()) {
            return "Forma de pagamento inválida: '" + codigoInformado + "'. Aceitas: PIX, CREDITO.";
        }
        return validarParcelas(forma.get(), parcelas);
    }

    /** Regras de parcelas compartilhadas por {@link #processar} e {@link #calcularAcrescimo}. */
    private static String validarParcelas(FormaPagamento forma, int parcelas) {
        if (forma == FormaPagamento.PIX && parcelas != 1) {
            return "PIX aceita somente 1 parcela (informado: " + parcelas + ").";
        }
        if (forma == FormaPagamento.CREDITO && (parcelas < 1 || parcelas > MAX_PARCELAS_CREDITO)) {
            return "Crédito aceita de 1 a " + MAX_PARCELAS_CREDITO + " parcelas (informado: " + parcelas + ").";
        }
        return null;
    }

    /** Soma em BigDecimal; {@code BigDecimal.valueOf} evita levar o erro binário do double (0.1 vira "0.1"). */
    private static BigDecimal somarItens(double[] precos) {
        BigDecimal soma = BigDecimal.ZERO;
        for (double preco : precos) {
            soma = soma.add(BigDecimal.valueOf(preco));
        }
        return soma.setScale(CASAS_DECIMAIS, ARREDONDAMENTO);
    }
}
