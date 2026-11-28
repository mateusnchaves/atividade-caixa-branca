# Bateria de testes — código REVISADO (ProcessadorPedidos corrigido)

Gerado automaticamente em 2026-11-28 17:25:35 | Java 21.0.13.1

| ID | Método | Caminho | Pré-condição | Entrada | Esperado | Observado | Situação |
|---|---|---|---|---|---|---|---|
| CT01 | calcularAcrescimo | C1 | instância nova | (PIX, 100.00, 1) | 0.00 | 0.00 | PASSOU |
| CT02 | calcularAcrescimo | C2 | instância nova | (CREDITO, 100.00, 3) | 8.00 | 8.00 | PASSOU |
| CT03 | calcularAcrescimo | C3 | instância nova | (CREDITO, 100.00, 1) | 3.00 | 3.00 | PASSOU |
| CT04 | calcularAcrescimo | C4 | instância nova | ("BOLETO" -> sem valor no enum, 100.00, 1) | exceção IllegalArgumentException* | exceção IllegalArgumentException: Forma de pagamento é obrigatória. | PASSOU |
| CT05 | calcularAcrescimo | C2 (limite parcelas=2) | instância nova | (CREDITO, 100.00, 2) | 8.00 | 8.00 | PASSOU |
| CT06 | calcularAcrescimo | C2 | instância nova | ("credito" -> CREDITO, 100.00, 3) | 8.00 | 8.00 | PASSOU |
| CT07 | calcularAcrescimo | validação | instância nova | (null, 100.00, 1) | exceção IllegalArgumentException* | exceção IllegalArgumentException: Forma de pagamento é obrigatória. | PASSOU |
| CT08 | calcularAcrescimo | validação | instância nova | (CREDITO, 100.00, 0) | exceção IllegalArgumentException* | exceção IllegalArgumentException: Crédito aceita de 1 a 12 parcelas (informado: 0). | PASSOU |
| CT09 | calcularAcrescimo | validação | instância nova | (CREDITO, -100.00, 3) | exceção IllegalArgumentException* | exceção IllegalArgumentException: Subtotal deve ser informado e não pode ser negativo. | PASSOU |
| CT10 | processar | CB1 | instância nova | ({}, "PIX", false, 1) — pedido vazio | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |
| CT11 | processar | CB2 | instância nova | ({50.0}, "PIX", false, 1) | retorno=true; ultimoTotal=50.00 | retorno=true; ultimoTotal=50.00 | PASSOU |
| CT12 | processar | CB3 | instância nova | ({-10.0}, "PIX", false, 1) — preço negativo | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |
| CT13 | processar | CB4 | instância nova | ({50.0}, "PIX", true, 1) — VIP abaixo do limite | retorno=true; ultimoTotal=50.00 | retorno=true; ultimoTotal=50.00 | PASSOU |
| CT14 | processar | CB5 | instância nova | ({200.0}, "PIX", true, 1) — VIP com desconto | retorno=true; ultimoTotal=180.00 | retorno=true; ultimoTotal=180.00 | PASSOU |
| CT15 | processar | CB6 (cenário) | instância nova | ({+Infinity}, "PIX", false, 1) | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |
| CT16 | processar | CB3 (NaN) | instância nova | ({NaN}, "PIX", false, 1) | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |
| CT17 | processar | CB7 | instância nova | (null, "PIX", false, 1) | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |
| CT18 | processar | CB7 + estado | instância que já aprovou {50.0}, PIX (ultimoTotal=50.00) | (null, "PIX", false, 1) | retorno=false; ultimoTotal=50.00 | retorno=false; ultimoTotal=50.00 | PASSOU |
| CT19 | processar + calcularAcrescimo | CB8 | instância nova | ({50.0}, null, false, 1) | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |
| CT20 | processar + calcularAcrescimo | CB8 + estado | instância que já aprovou {50.0}, PIX (ultimoTotal=50.00) | ({80.0}, null, false, 1) | retorno=false; ultimoTotal=50.00 | retorno=false; ultimoTotal=50.00 | PASSOU |
| CT21 | processar | CB4 (limite VIP = 100) | instância nova | ({100.0}, "PIX", true, 1) | retorno=true; ultimoTotal=100.00 | retorno=true; ultimoTotal=100.00 | PASSOU |
| CT22 | processar | CB5 (limite VIP = 100.01) | instância nova | ({100.01}, "PIX", true, 1) | retorno=true; ultimoTotal=90.01 | retorno=true; ultimoTotal=90.01 | PASSOU |
| CT23 | processar + calcularAcrescimo | CB2 + C2 | instância nova | ({100.0}, "CREDITO", false, 3) | retorno=true; ultimoTotal=108.00 | retorno=true; ultimoTotal=108.00 | PASSOU |
| CT24 | processar + calcularAcrescimo | CB5 + C2 | instância nova | ({200.0}, "CREDITO", true, 2) | retorno=true; ultimoTotal=194.40 | retorno=true; ultimoTotal=194.40 | PASSOU |
| CT25 | processar + calcularAcrescimo | CB2 + C3 | instância nova | ({100.0}, "CREDITO", false, 1) | retorno=true; ultimoTotal=103.00 | retorno=true; ultimoTotal=103.00 | PASSOU |
| CT26 | processar | CB2 (precisão) | instância nova | ({0.1, 0.2}, "PIX", false, 1) | retorno=true; ultimoTotal=0.30 | retorno=true; ultimoTotal=0.30 | PASSOU |
| CT27 | processar + calcularAcrescimo | CB2 + C4 | instância nova | ({100.0}, "BOLETO", false, 1) | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |
| CT28 | processar + calcularAcrescimo | CB2 + C2 | instância nova | ({100.0}, "credito", false, 3) | retorno=true; ultimoTotal=108.00 | retorno=true; ultimoTotal=108.00 | PASSOU |
| CT29 | processar + calcularAcrescimo (stub) | CB8 via test double | stub cujo calcularAcrescimo lança IllegalStateException | ({50.0}, "PIX", false, 1) | exceção IllegalStateException* | exceção IllegalStateException: falha simulada no cálculo do acréscimo | PASSOU |
| CR01 | processar | rejeição com motivo | instância nova | (null, "PIX", false, 1) | O pedido deve ter ao menos um item. | O pedido deve ter ao menos um item. | PASSOU |
| CR02 | processar / isAprovado | estado reiniciado | instância que já aprovou {50.0}, PIX (ultimoTotal=50.00) | ({-1.0}, "PIX", false, 1) | isAprovado=false; ultimoTotal=50.00 | isAprovado=false; ultimoTotal=50.00 | PASSOU |
| CR03 | processar | parcelas PIX | instância nova | ({50.0}, "PIX", false, 3) | PIX aceita somente 1 parcela* | PIX aceita somente 1 parcela (informado: 3). | PASSOU |
| CR04 | processar + calcularAcrescimo | limite máx. parcelas | instância nova | ({100.0}, "CREDITO", false, 12) | retorno=true; ultimoTotal=108.00 | retorno=true; ultimoTotal=108.00 | PASSOU |
| CR05 | processar | acima do máx. parcelas | instância nova | ({100.0}, "CREDITO", false, 13) | Crédito aceita de 1 a 12 parcelas* | Crédito aceita de 1 a 12 parcelas (informado: 13). | PASSOU |
| CR06 | processar | normalização do código | instância nova | ({50.0}, "  pix ", false, 1) | retorno=true; ultimoTotal=50.00 | retorno=true; ultimoTotal=50.00 | PASSOU |
| CR07 | calcularAcrescimo | validação subtotal | instância nova | (CREDITO, null, 1) | exceção IllegalArgumentException* | exceção IllegalArgumentException: Subtotal deve ser informado e não pode ser negativo. | PASSOU |
| CR08 | processar | limite preço = 0 | instância nova | ({0.0, 10.0}, "PIX", false, 1) | retorno=true; ultimoTotal=10.00 | retorno=true; ultimoTotal=10.00 | PASSOU |
| CR09 | processar | vários itens + VIP | instância nova | ({60.0, 50.5}, "PIX", true, 1) | retorno=true; ultimoTotal=99.45 | retorno=true; ultimoTotal=99.45 | PASSOU |
| CR10 | processar / getMotivoRejeicao | motivo limpo após aprovação | instância que acabou de rejeitar null | ({50.0}, "PIX", false, 1) | retorno=true; motivo=null | retorno=true; motivo=null | PASSOU |

**Resumo:** 39 casos, 39 passaram, 0 falharam.
