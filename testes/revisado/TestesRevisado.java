import static java.lang.Double.NaN;
import static java.lang.Double.POSITIVE_INFINITY;

import java.math.BigDecimal;

/**
 * Testes do código REVISADO (revisado/ProcessadorPedidos.java).
 *
 * <p>CT01–CT29 repetem os cenários da bateria do original, com o mesmo resultado
 * esperado, adaptando só a chamada à nova API (enum {@link FormaPagamento} e
 * {@link BigDecimal}). CR01–CR10 cobrem regras e ramos que só existem na versão revisada.</p>
 */
public class TestesRevisado {

    private static final String NOVA = "instância nova";
    private static final String APOS_APROVADO = "instância que já aprovou {50.0}, PIX (ultimoTotal=50.00)";

    public static void main(String[] args) throws Exception {
        Verificador v = new Verificador("Bateria de testes — código REVISADO (ProcessadorPedidos corrigido)");

        // ---------------- calcularAcrescimo (mesmos cenários do original) ----------------
        v.caso("CT01", "calcularAcrescimo", "C1", NOVA, "(PIX, 100.00, 1)",
                "0.00", () -> acr("PIX", "100.00", 1));
        v.caso("CT02", "calcularAcrescimo", "C2", NOVA, "(CREDITO, 100.00, 3)",
                "8.00", () -> acr("CREDITO", "100.00", 3));
        v.caso("CT03", "calcularAcrescimo", "C3", NOVA, "(CREDITO, 100.00, 1)",
                "3.00", () -> acr("CREDITO", "100.00", 1));
        v.caso("CT04", "calcularAcrescimo", "C4", NOVA, "(\"BOLETO\" -> sem valor no enum, 100.00, 1)",
                "exceção IllegalArgumentException*", () -> acr("BOLETO", "100.00", 1));
        v.caso("CT05", "calcularAcrescimo", "C2 (limite parcelas=2)", NOVA, "(CREDITO, 100.00, 2)",
                "8.00", () -> acr("CREDITO", "100.00", 2));
        v.caso("CT06", "calcularAcrescimo", "C2", NOVA, "(\"credito\" -> CREDITO, 100.00, 3)",
                "8.00", () -> acr("credito", "100.00", 3));
        v.caso("CT07", "calcularAcrescimo", "validação", NOVA, "(null, 100.00, 1)",
                "exceção IllegalArgumentException*", () -> acr(null, "100.00", 1));
        v.caso("CT08", "calcularAcrescimo", "validação", NOVA, "(CREDITO, 100.00, 0)",
                "exceção IllegalArgumentException*", () -> acr("CREDITO", "100.00", 0));
        v.caso("CT09", "calcularAcrescimo", "validação", NOVA, "(CREDITO, -100.00, 3)",
                "exceção IllegalArgumentException*", () -> acr("CREDITO", "-100.00", 3));

        // ---------------- processar (mesmos cenários do original) ----------------
        v.caso("CT10", "processar", "CB1", NOVA, "({}, \"PIX\", false, 1) — pedido vazio",
                "retorno=false; ultimoTotal=0.00", () -> proc(new ProcessadorPedidos(), new double[] {}, "PIX", false, 1));
        v.caso("CT11", "processar", "CB2", NOVA, "({50.0}, \"PIX\", false, 1)",
                "retorno=true; ultimoTotal=50.00", () -> proc(new ProcessadorPedidos(), new double[] {50.0}, "PIX", false, 1));
        v.caso("CT12", "processar", "CB3", NOVA, "({-10.0}, \"PIX\", false, 1) — preço negativo",
                "retorno=false; ultimoTotal=0.00", () -> proc(new ProcessadorPedidos(), new double[] {-10.0}, "PIX", false, 1));
        v.caso("CT13", "processar", "CB4", NOVA, "({50.0}, \"PIX\", true, 1) — VIP abaixo do limite",
                "retorno=true; ultimoTotal=50.00", () -> proc(new ProcessadorPedidos(), new double[] {50.0}, "PIX", true, 1));
        v.caso("CT14", "processar", "CB5", NOVA, "({200.0}, \"PIX\", true, 1) — VIP com desconto",
                "retorno=true; ultimoTotal=180.00", () -> proc(new ProcessadorPedidos(), new double[] {200.0}, "PIX", true, 1));
        v.caso("CT15", "processar", "CB6 (cenário)", NOVA, "({+Infinity}, \"PIX\", false, 1)",
                "retorno=false; ultimoTotal=0.00", () -> proc(new ProcessadorPedidos(), new double[] {POSITIVE_INFINITY}, "PIX", false, 1));
        v.caso("CT16", "processar", "CB3 (NaN)", NOVA, "({NaN}, \"PIX\", false, 1)",
                "retorno=false; ultimoTotal=0.00", () -> proc(new ProcessadorPedidos(), new double[] {NaN}, "PIX", false, 1));
        v.caso("CT17", "processar", "CB7", NOVA, "(null, \"PIX\", false, 1)",
                "retorno=false; ultimoTotal=0.00", () -> proc(new ProcessadorPedidos(), null, "PIX", false, 1));
        v.caso("CT18", "processar", "CB7 + estado", APOS_APROVADO, "(null, \"PIX\", false, 1)",
                "retorno=false; ultimoTotal=50.00", () -> proc(jaAprovado(), null, "PIX", false, 1));
        v.caso("CT19", "processar + calcularAcrescimo", "CB8", NOVA, "({50.0}, null, false, 1)",
                "retorno=false; ultimoTotal=0.00", () -> proc(new ProcessadorPedidos(), new double[] {50.0}, null, false, 1));
        v.caso("CT20", "processar + calcularAcrescimo", "CB8 + estado", APOS_APROVADO, "({80.0}, null, false, 1)",
                "retorno=false; ultimoTotal=50.00", () -> proc(jaAprovado(), new double[] {80.0}, null, false, 1));
        v.caso("CT21", "processar", "CB4 (limite VIP = 100)", NOVA, "({100.0}, \"PIX\", true, 1)",
                "retorno=true; ultimoTotal=100.00", () -> proc(new ProcessadorPedidos(), new double[] {100.0}, "PIX", true, 1));
        v.caso("CT22", "processar", "CB5 (limite VIP = 100.01)", NOVA, "({100.01}, \"PIX\", true, 1)",
                "retorno=true; ultimoTotal=90.01", () -> proc(new ProcessadorPedidos(), new double[] {100.01}, "PIX", true, 1));
        v.caso("CT23", "processar + calcularAcrescimo", "CB2 + C2", NOVA, "({100.0}, \"CREDITO\", false, 3)",
                "retorno=true; ultimoTotal=108.00", () -> proc(new ProcessadorPedidos(), new double[] {100.0}, "CREDITO", false, 3));
        v.caso("CT24", "processar + calcularAcrescimo", "CB5 + C2", NOVA, "({200.0}, \"CREDITO\", true, 2)",
                "retorno=true; ultimoTotal=194.40", () -> proc(new ProcessadorPedidos(), new double[] {200.0}, "CREDITO", true, 2));
        v.caso("CT25", "processar + calcularAcrescimo", "CB2 + C3", NOVA, "({100.0}, \"CREDITO\", false, 1)",
                "retorno=true; ultimoTotal=103.00", () -> proc(new ProcessadorPedidos(), new double[] {100.0}, "CREDITO", false, 1));
        v.caso("CT26", "processar", "CB2 (precisão)", NOVA, "({0.1, 0.2}, \"PIX\", false, 1)",
                "retorno=true; ultimoTotal=0.30", () -> proc(new ProcessadorPedidos(), new double[] {0.1, 0.2}, "PIX", false, 1));
        v.caso("CT27", "processar + calcularAcrescimo", "CB2 + C4", NOVA, "({100.0}, \"BOLETO\", false, 1)",
                "retorno=false; ultimoTotal=0.00", () -> proc(new ProcessadorPedidos(), new double[] {100.0}, "BOLETO", false, 1));
        v.caso("CT28", "processar + calcularAcrescimo", "CB2 + C2", NOVA, "({100.0}, \"credito\", false, 3)",
                "retorno=true; ultimoTotal=108.00", () -> proc(new ProcessadorPedidos(), new double[] {100.0}, "credito", false, 3));

        v.caso("CT29", "processar + calcularAcrescimo (stub)", "CB8 via test double", "stub cujo calcularAcrescimo lança IllegalStateException",
                "({50.0}, \"PIX\", false, 1)", "exceção IllegalStateException*", () -> {
                    ProcessadorPedidos stub = new ProcessadorPedidos() {
                        @Override
                        public BigDecimal calcularAcrescimo(FormaPagamento pagamento, BigDecimal subtotal, int parcelas) {
                            throw new IllegalStateException("falha simulada no cálculo do acréscimo");
                        }
                    };
                    return proc(stub, new double[] {50.0}, "PIX", false, 1);
                });

        // ---------------- casos exclusivos da versão revisada ----------------
        v.caso("CR01", "processar", "rejeição com motivo", NOVA, "(null, \"PIX\", false, 1)",
                "O pedido deve ter ao menos um item.", () -> motivo(new ProcessadorPedidos(), null, "PIX", false, 1));
        v.caso("CR02", "processar / isAprovado", "estado reiniciado", APOS_APROVADO, "({-1.0}, \"PIX\", false, 1)",
                "isAprovado=false; ultimoTotal=50.00", () -> {
                    ProcessadorPedidos p = jaAprovado();
                    p.processar(new double[] {-1.0}, "PIX", false, 1);
                    return "isAprovado=" + p.isAprovado() + "; ultimoTotal=" + Verificador.dinheiro(p.getUltimoTotal());
                });
        v.caso("CR03", "processar", "parcelas PIX", NOVA, "({50.0}, \"PIX\", false, 3)",
                "PIX aceita somente 1 parcela*", () -> motivo(new ProcessadorPedidos(), new double[] {50.0}, "PIX", false, 3));
        v.caso("CR04", "processar + calcularAcrescimo", "limite máx. parcelas", NOVA, "({100.0}, \"CREDITO\", false, 12)",
                "retorno=true; ultimoTotal=108.00", () -> proc(new ProcessadorPedidos(), new double[] {100.0}, "CREDITO", false, 12));
        v.caso("CR05", "processar", "acima do máx. parcelas", NOVA, "({100.0}, \"CREDITO\", false, 13)",
                "Crédito aceita de 1 a 12 parcelas*", () -> motivo(new ProcessadorPedidos(), new double[] {100.0}, "CREDITO", false, 13));
        v.caso("CR06", "processar", "normalização do código", NOVA, "({50.0}, \"  pix \", false, 1)",
                "retorno=true; ultimoTotal=50.00", () -> proc(new ProcessadorPedidos(), new double[] {50.0}, "  pix ", false, 1));
        v.caso("CR07", "calcularAcrescimo", "validação subtotal", NOVA, "(CREDITO, null, 1)",
                "exceção IllegalArgumentException*", () -> new ProcessadorPedidos().calcularAcrescimo(FormaPagamento.CREDITO, null, 1));
        v.caso("CR08", "processar", "limite preço = 0", NOVA, "({0.0, 10.0}, \"PIX\", false, 1)",
                "retorno=true; ultimoTotal=10.00", () -> proc(new ProcessadorPedidos(), new double[] {0.0, 10.0}, "PIX", false, 1));
        v.caso("CR09", "processar", "vários itens + VIP", NOVA, "({60.0, 50.5}, \"PIX\", true, 1)",
                "retorno=true; ultimoTotal=99.45", () -> proc(new ProcessadorPedidos(), new double[] {60.0, 50.5}, "PIX", true, 1));
        v.caso("CR10", "processar / getMotivoRejeicao", "motivo limpo após aprovação", "instância que acabou de rejeitar null",
                "({50.0}, \"PIX\", false, 1)", "retorno=true; motivo=null", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    p.processar(null, "PIX", false, 1);
                    boolean r = p.processar(new double[] {50.0}, "PIX", false, 1);
                    return "retorno=" + r + "; motivo=" + p.getMotivoRejeicao();
                });

        int falhas = v.finalizar(args);
        System.exit(Math.min(falhas, 125));
    }

    /** Converte o código como o processar faz; código desconhecido vira null e o método rejeita. */
    private static String acr(String codigo, String subtotal, int parcelas) {
        FormaPagamento forma = FormaPagamento.deCodigo(codigo).orElse(null);
        return Verificador.dinheiro(new ProcessadorPedidos().calcularAcrescimo(forma, new BigDecimal(subtotal), parcelas));
    }

    private static String proc(ProcessadorPedidos p, double[] precos, String pagamento, boolean vip, int parcelas) {
        boolean retorno = p.processar(precos, pagamento, vip, parcelas);
        return "retorno=" + retorno + "; ultimoTotal=" + Verificador.dinheiro(p.getUltimoTotal());
    }

    private static String motivo(ProcessadorPedidos p, double[] precos, String pagamento, boolean vip, int parcelas) {
        boolean retorno = p.processar(precos, pagamento, vip, parcelas);
        return retorno ? "aprovado (sem motivo)" : p.getMotivoRejeicao();
    }

    private static ProcessadorPedidos jaAprovado() {
        ProcessadorPedidos p = new ProcessadorPedidos();
        if (!p.processar(new double[] {50.0}, "PIX", false, 1)) {
            throw new IllegalStateException("pré-condição não atendida");
        }
        return p;
    }
}
