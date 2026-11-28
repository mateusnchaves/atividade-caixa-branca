# Bateria de testes — código ORIGINAL (ProcessadorPedidos legado)

Gerado automaticamente em 2026-11-28 17:25:35 | Java 21.0.13.1

| ID | Método | Caminho | Pré-condição | Entrada | Esperado | Observado | Situação |
|---|---|---|---|---|---|---|---|
| CT01 | calcularAcrescimo | C1 | instância nova | ("PIX", 100.0, 1) | 0.00 | 0.00 | PASSOU |
| CT02 | calcularAcrescimo | C2 | instância nova | ("CREDITO", 100.0, 3) | 8.00 | 8.00 | PASSOU |
| CT03 | calcularAcrescimo | C3 | instância nova | ("CREDITO", 100.0, 1) | 3.00 | 3.00 | PASSOU |
| CT04 | calcularAcrescimo | C4 | instância nova | ("BOLETO", 100.0, 1) — forma inexistente | exceção IllegalArgumentException* | 0.00 | FALHOU |
| CT05 | calcularAcrescimo | C2 (limite parcelas=2) | instância nova | ("CREDITO", 100.0, 2) | 8.00 | 8.00 | PASSOU |
| CT06 | calcularAcrescimo | C4 (deveria ser C2) | instância nova | ("credito", 100.0, 3) — minúsculas | 8.00 | 0.00 | FALHOU |
| CT07 | calcularAcrescimo | exceção no nó 2 | instância nova | (null, 100.0, 1) | exceção IllegalArgumentException* | exceção NullPointerException: Cannot invoke "String.hashCode()" because "<local7>" is null | FALHOU |
| CT08 | calcularAcrescimo | C3 (parcelas inválidas) | instância nova | ("CREDITO", 100.0, 0) | exceção IllegalArgumentException* | 3.00 | FALHOU |
| CT09 | calcularAcrescimo | C2 (subtotal negativo) | instância nova | ("CREDITO", -100.0, 3) | exceção IllegalArgumentException* | -8.00 | FALHOU |
| CT10 | processar | CB1 | instância nova | ({}, "PIX", false, 1) — pedido vazio | retorno=false; ultimoTotal=0.00 | retorno=true; ultimoTotal=0.00 | FALHOU |
| CT11 | processar | CB2 | instância nova | ({50.0}, "PIX", false, 1) | retorno=true; ultimoTotal=50.00 | retorno=true; ultimoTotal=50.00 | PASSOU |
| CT12 | processar | CB3 | instância nova | ({-10.0}, "PIX", false, 1) — preço negativo | retorno=false; ultimoTotal=0.00 | retorno=true; ultimoTotal=0.00 | FALHOU |
| CT13 | processar | CB4 | instância nova | ({50.0}, "PIX", true, 1) — VIP abaixo do limite | retorno=true; ultimoTotal=50.00 | retorno=true; ultimoTotal=50.00 | PASSOU |
| CT14 | processar | CB5 | instância nova | ({200.0}, "PIX", true, 1) — VIP com desconto | retorno=true; ultimoTotal=180.00 | retorno=true; ultimoTotal=180.00 | PASSOU |
| CT15 | processar | CB6 (tentativa; inviável) | instância nova | ({+Infinity}, "PIX", false, 1) | retorno=false; ultimoTotal=0.00 | retorno=true; ultimoTotal=Infinity | FALHOU |
| CT16 | processar | CB3 (NaN) | instância nova | ({NaN}, "PIX", false, 1) | retorno=false; ultimoTotal=0.00 | retorno=true; ultimoTotal=0.00 | FALHOU |
| CT17 | processar | CB7 | instância nova | (null, "PIX", false, 1) | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |
| CT18 | processar | CB7 + estado | instância que já aprovou {50.0}, PIX (ultimoTotal=50.00) | (null, "PIX", false, 1) | retorno=false; ultimoTotal=50.00 | retorno=true; ultimoTotal=50.00 | FALHOU |
| CT19 | processar + calcularAcrescimo | CB8 | instância nova | ({50.0}, null, false, 1) | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |
| CT20 | processar + calcularAcrescimo | CB8 + estado | instância que já aprovou {50.0}, PIX (ultimoTotal=50.00) | ({80.0}, null, false, 1) | retorno=false; ultimoTotal=50.00 | retorno=true; ultimoTotal=50.00 | FALHOU |
| CT21 | processar | CB4 (limite VIP = 100) | instância nova | ({100.0}, "PIX", true, 1) | retorno=true; ultimoTotal=100.00 | retorno=true; ultimoTotal=100.00 | PASSOU |
| CT22 | processar | CB5 (limite VIP = 100.01) | instância nova | ({100.01}, "PIX", true, 1) | retorno=true; ultimoTotal=90.01 | retorno=true; ultimoTotal=90.009 | FALHOU |
| CT23 | processar + calcularAcrescimo | CB2 + C2 | instância nova | ({100.0}, "CREDITO", false, 3) | retorno=true; ultimoTotal=108.00 | retorno=true; ultimoTotal=108.00 | PASSOU |
| CT24 | processar + calcularAcrescimo | CB5 + C2 | instância nova | ({200.0}, "CREDITO", true, 2) | retorno=true; ultimoTotal=194.40 | retorno=true; ultimoTotal=194.40 | PASSOU |
| CT25 | processar + calcularAcrescimo | CB2 + C3 | instância nova | ({100.0}, "CREDITO", false, 1) | retorno=true; ultimoTotal=103.00 | retorno=true; ultimoTotal=103.00 | PASSOU |
| CT26 | processar | CB2 (precisão) | instância nova | ({0.1, 0.2}, "PIX", false, 1) | retorno=true; ultimoTotal=0.30 | retorno=true; ultimoTotal=0.30000000000000004 | FALHOU |
| CT27 | processar + calcularAcrescimo | CB2 + C4 | instância nova | ({100.0}, "BOLETO", false, 1) | retorno=false; ultimoTotal=0.00 | retorno=true; ultimoTotal=100.00 | FALHOU |
| CT28 | processar + calcularAcrescimo | CB2 + C4 (deveria ser C2) | instância nova | ({100.0}, "credito", false, 3) | retorno=true; ultimoTotal=108.00 | retorno=true; ultimoTotal=100.00 | FALHOU |
| CT29 | processar + calcularAcrescimo (stub) | CB8 via test double | stub cujo calcularAcrescimo lança IllegalStateException | ({50.0}, "PIX", false, 1) | exceção IllegalStateException* | retorno=false; ultimoTotal=0.00 | FALHOU |
| CT30 | processar + calcularAcrescimo (stub) | CB6 via test double | stub cujo calcularAcrescimo devolve -100.0 | ({50.0}, "PIX", false, 1) | retorno=false; ultimoTotal=0.00 | retorno=false; ultimoTotal=0.00 | PASSOU |

**Resumo:** 30 casos, 14 passaram, 16 falharam.
