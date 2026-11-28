import static java.lang.Double.NaN;
import static java.lang.Double.POSITIVE_INFINITY;

/**
 * Testes do código ORIGINAL (original/ProcessadorPedidos.java, sem alterações).
 *
 * <p>O "esperado" de cada caso é o comportamento CORRETO segundo as regras de negócio
 * (ver README, seção 7). Quando o legado diverge, o caso FALHA de propósito: a falha é a
 * evidência do defeito. Casos CT01–CT29 têm o mesmo ID na bateria do código revisado.</p>
 *
 * <p>Caminhos: C1–C4 = calcularAcrescimo; CB1–CB8 = processar (README, seção 6).</p>
 */
public class TestesOriginal {

    private static final String NOVA = "instância nova";
    private static final String APOS_APROVADO = "instância que já aprovou {50.0}, PIX (ultimoTotal=50.00)";

    public static void main(String[] args) throws Exception {
        Verificador v = new Verificador("Bateria de testes — código ORIGINAL (ProcessadorPedidos legado)");

        // ---------------- calcularAcrescimo: caminhos básicos C1..C4 ----------------
        v.caso("CT01", "calcularAcrescimo", "C1", NOVA, "(\"PIX\", 100.0, 1)",
                "0.00", () -> acr(new ProcessadorPedidos(), "PIX", 100.0, 1));
        v.caso("CT02", "calcularAcrescimo", "C2", NOVA, "(\"CREDITO\", 100.0, 3)",
                "8.00", () -> acr(new ProcessadorPedidos(), "CREDITO", 100.0, 3));
        v.caso("CT03", "calcularAcrescimo", "C3", NOVA, "(\"CREDITO\", 100.0, 1)",
                "3.00", () -> acr(new ProcessadorPedidos(), "CREDITO", 100.0, 1));
        v.caso("CT04", "calcularAcrescimo", "C4", NOVA, "(\"BOLETO\", 100.0, 1) — forma inexistente",
                "exceção IllegalArgumentException*", () -> acr(new ProcessadorPedidos(), "BOLETO", 100.0, 1));

        // ---------------- calcularAcrescimo: limites e entradas inválidas ----------------
        v.caso("CT05", "calcularAcrescimo", "C2 (limite parcelas=2)", NOVA, "(\"CREDITO\", 100.0, 2)",
                "8.00", () -> acr(new ProcessadorPedidos(), "CREDITO", 100.0, 2));
        v.caso("CT06", "calcularAcrescimo", "C4 (deveria ser C2)", NOVA, "(\"credito\", 100.0, 3) — minúsculas",
                "8.00", () -> acr(new ProcessadorPedidos(), "credito", 100.0, 3));
        v.caso("CT07", "calcularAcrescimo", "exceção no nó 2", NOVA, "(null, 100.0, 1)",
                "exceção IllegalArgumentException*", () -> acr(new ProcessadorPedidos(), null, 100.0, 1));
        v.caso("CT08", "calcularAcrescimo", "C3 (parcelas inválidas)", NOVA, "(\"CREDITO\", 100.0, 0)",
                "exceção IllegalArgumentException*", () -> acr(new ProcessadorPedidos(), "CREDITO", 100.0, 0));
        v.caso("CT09", "calcularAcrescimo", "C2 (subtotal negativo)", NOVA, "(\"CREDITO\", -100.0, 3)",
                "exceção IllegalArgumentException*", () -> acr(new ProcessadorPedidos(), "CREDITO", -100.0, 3));

        // ---------------- processar: caminhos básicos CB1..CB8 ----------------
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
        v.caso("CT15", "processar", "CB6 (tentativa; inviável)", NOVA, "({+Infinity}, \"PIX\", false, 1)",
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

        // ---------------- processar: limites ----------------
        v.caso("CT21", "processar", "CB4 (limite VIP = 100)", NOVA, "({100.0}, \"PIX\", true, 1)",
                "retorno=true; ultimoTotal=100.00", () -> proc(new ProcessadorPedidos(), new double[] {100.0}, "PIX", true, 1));
        v.caso("CT22", "processar", "CB5 (limite VIP = 100.01)", NOVA, "({100.01}, \"PIX\", true, 1)",
                "retorno=true; ultimoTotal=90.01", () -> proc(new ProcessadorPedidos(), new double[] {100.01}, "PIX", true, 1));

        // ---------------- interação processar -> calcularAcrescimo ----------------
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
        v.caso("CT28", "processar + calcularAcrescimo", "CB2 + C4 (deveria ser C2)", NOVA, "({100.0}, \"credito\", false, 3)",
                "retorno=true; ultimoTotal=108.00", () -> proc(new ProcessadorPedidos(), new double[] {100.0}, "credito", false, 3));

        // ---------------- test double: força a aresta excepcional e2 (nó 9 -> catch) ----------------
        v.caso("CT29", "processar + calcularAcrescimo (stub)", "CB8 via test double", "stub cujo calcularAcrescimo lança IllegalStateException",
                "({50.0}, \"PIX\", false, 1)", "exceção IllegalStateException*", () -> {
                    ProcessadorPedidos stub = new ProcessadorPedidos() {
                        @Override
                        public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
                            throw new IllegalStateException("falha simulada no cálculo do acréscimo");
                        }
                    };
                    return proc(stub, new double[] {50.0}, "PIX", false, 1);
                });

        // ---------------- test double: torna executável o caminho CB6 (nó 10 falso) ----------------
        v.caso("CT30", "processar + calcularAcrescimo (stub)", "CB6 via test double", "stub cujo calcularAcrescimo devolve -100.0",
                "({50.0}, \"PIX\", false, 1)", "retorno=false; ultimoTotal=0.00", () -> {
                    ProcessadorPedidos stub = new ProcessadorPedidos() {
                        @Override
                        public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
                            return -100.0; // impossível na implementação real (acréscimo >= 0)
                        }
                    };
                    return proc(stub, new double[] {50.0}, "PIX", false, 1);
                });

        int falhas = v.finalizar(args);
        // No legado, falhas são esperadas (demonstram defeitos). Código de saída = nº de falhas.
        System.exit(Math.min(falhas, 125));
    }

    private static String acr(ProcessadorPedidos p, String pagamento, double subtotal, int parcelas) {
        return Verificador.dinheiro(p.calcularAcrescimo(pagamento, subtotal, parcelas));
    }

    private static String proc(ProcessadorPedidos p, double[] precos, String pagamento, boolean vip, int parcelas) {
        boolean retorno = p.processar(precos, pagamento, vip, parcelas);
        return "retorno=" + retorno + "; ultimoTotal=" + Verificador.dinheiro(p.getUltimoTotal());
    }

    /** Pré-condição de estado: instância que já aprovou um pedido de R$ 50,00. */
    private static ProcessadorPedidos jaAprovado() {
        ProcessadorPedidos p = new ProcessadorPedidos();
        if (!p.processar(new double[] {50.0}, "PIX", false, 1)) {
            throw new IllegalStateException("pré-condição não atendida");
        }
        return p;
    }
}
