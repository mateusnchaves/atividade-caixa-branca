# Atividade de Teste de Caixa Branca — Cenário 3: Processamento de Pedidos

- **Aluno:** Mateus Novais Chaves — Análise e Desenvolvimento de Sistemas (Facens)
- **Repositório:** https://github.com/mateusnchaves/atividade-caixa-branca
- **Código-base:** `ProcessadorPedidos` (Java) — métodos `calcularAcrescimo(...)` e `processar(...)`
- **Modalidade:** individual

Este README é o relatório técnico da atividade. A análise estática detalhada está na planilha [`PLANO_DE_TESTE.xlsx`](PLANO_DE_TESTE.xlsx), aba **CAIXA BRANCA (ESTÁTICO)**.

## Sumário

1. [Introdução e identificação do cenário](#1-introdução-e-identificação-do-cenário)
2. [Instruções de execução](#2-instruções-de-execução)
3. [Análise estática](#3-análise-estática-etapa-1)
4. [Grafos de fluxo de controle e convenções](#4-grafos-de-fluxo-de-controle-e-convenções)
5. [Cálculo de V(G) por método](#5-cálculo-de-vg-por-método)
6. [Caminhos básicos independentes](#6-caminhos-básicos-independentes)
7. [Matriz de casos de teste e resultados](#7-matriz-de-casos-de-teste-e-resultados)
8. [Correções implementadas e comparação antes/depois](#8-correções-implementadas-e-comparação-antesdepois)
9. [Limitações](#9-limitações)
10. [Conclusão e referências](#10-conclusão-e-referências)

---

## 1. Introdução e identificação do cenário

O cenário atribuído é o **3 — processamento de pedidos**. A classe legada `ProcessadorPedidos` tem dois métodos principais:

- `calcularAcrescimo(String pagamento, double subtotal, int parcelas)`: devolve o acréscimo da forma de pagamento. PIX tem 0%, CREDITO à vista tem 3% e CREDITO parcelado (mais de 1 parcela) tem 8%. Qualquer outro valor cai no `default`, com 0%.
- `processar(double[] precos, String pagamento, boolean vip, int parcelas)`: soma os preços não negativos e aplica 10% de desconto se o cliente for VIP e o subtotal for maior que 100. Depois soma o acréscimo devolvido por `calcularAcrescimo` (**é aqui que os dois métodos interagem**), grava `ultimoTotal` e `aprovado` e devolve `aprovado`. Toda `RuntimeException` é capturada por um `catch` vazio.

O objetivo foi inspecionar o código, modelar o fluxo de controle, calcular a complexidade ciclomática, derivar os caminhos básicos, testar, corrigir e comparar. O código original foi transcrito sem alterações em [`original/ProcessadorPedidos.java`](original/ProcessadorPedidos.java), com **a mesma numeração de linhas do enunciado** (a linha 1 fica em branco, como no recorte fornecido). Todas as referências "Lxx" deste relatório usam essa numeração.

### Estrutura do repositório

```
atividade-caixa-branca/
├── original/                  # código-base sem alterações (versão de referência)
│   └── ProcessadorPedidos.java
├── revisado/                  # código revisado e comentado
│   ├── FormaPagamento.java
│   └── ProcessadorPedidos.java
├── testes/                    # programa de testes repetível + scripts
│   ├── comum/Verificador.java     # mini-framework de teste (só JDK)
│   ├── original/TestesOriginal.java
│   ├── revisado/TestesRevisado.java
│   ├── run-tests.sh               # Linux / macOS / Git Bash
│   └── run-tests.bat              # Windows
├── diagramas/                 # grafos: fonte (.dot) e imagens (.png/.svg)
├── evidencias/                # saídas reais da execução dos testes e da métrica de V(G)
│   └── windows/                   # saídas da execução no Windows (testes\run-tests.bat)
├── PLANO_DE_TESTE.xlsx        # aba CAIXA BRANCA (ESTÁTICO) preenchida
└── README.md                  # este relatório
```

---

## 2. Instruções de execução

**Pré-requisito:** JDK 11 ou superior. Não há dependências externas nem banco de dados. No Windows, se o `javac` não estiver no PATH, o `run-tests.bat` procura sozinho um JDK em `JAVA_HOME`, no JDK que acompanha o Apache NetBeans e nas pastas usuais de instalação (Java, Eclipse Adoptium, Microsoft, Zulu, Amazon Corretto).

### Windows (Prompt de Comando ou PowerShell)

```bat
git clone https://github.com/mateusnchaves/atividade-caixa-branca.git
cd atividade-caixa-branca
testes\run-tests.bat
```

### Linux / macOS / Git Bash

```bash
git clone https://github.com/mateusnchaves/atividade-caixa-branca.git
cd atividade-caixa-branca
bash testes/run-tests.sh
```

O script:

1. compila `original/` + testes do original em `build/original` e `revisado/` + testes do revisado em `build/revisado`. São separados porque as duas classes têm o mesmo nome;
2. roda a bateria do **original**. Nela, as falhas são esperadas e demonstram os defeitos do legado;
3. roda a bateria do **revisado**, onde todos os casos devem passar;
4. regrava as evidências: `saida_testes_*.txt` (saída do terminal) e `resultado_testes_*.md` (tabela). O `run-tests.sh` grava em `evidencias/` e o `run-tests.bat` grava em `evidencias/windows/`, para que as duas execuções fiquem registradas lado a lado.

O código de saída do script é o número de falhas do **revisado**, então `0` significa sucesso.

### Execução manual (sem script)

```bash
# versão revisada + testes
javac --release 11 -encoding UTF-8 -d build/revisado revisado/*.java testes/comum/Verificador.java testes/revisado/TestesRevisado.java
java -cp build/revisado TestesRevisado

# versão original + testes
javac --release 11 -encoding UTF-8 -d build/original original/ProcessadorPedidos.java testes/comum/Verificador.java testes/original/TestesOriginal.java
java -cp build/original TestesOriginal
```

### Regenerar diagramas e métrica (opcional)

```bash
dot -Tpng -Gdpi=150 diagramas/grafo_processar.dot -o diagramas/grafo_processar.png       # Graphviz
dot -Tpng -Gdpi=150 diagramas/grafo_calcularAcrescimo.dot -o diagramas/grafo_calcularAcrescimo.png
pip install lizard && lizard original/ProcessadorPedidos.java revisado/*.java          # V(G) por ferramenta
```

**O que foi realmente executado:**

- **Linux:** as duas baterias rodaram em OpenJDK 21.0.13, compiladas com `--release 11`. As saídas estão em [`evidencias/`](evidencias/), e as tabelas da seção 7 foram geradas a partir delas.
- **Windows:** as baterias também rodaram no computador do aluno (Windows), em 29/11/2026, pelo `testes\run-tests.bat`, com o JDK 25.0.2 (Eclipse Adoptium) que acompanha o Apache NetBeans. Resultado: original 14/30 e revisado 39/39, **caso a caso idênticos** aos do Linux. As saídas estão em [`evidencias/windows/`](evidencias/windows/), e `compilacao.txt` registra o JDK usado.

 Resultado: original **14/30** casos passaram (16 falhas que evidenciam defeitos); revisado **39/39** casos passaram.

---

## 3. Análise estática (Etapa 1)

A inspeção completa, com localização, trecho, descrição, categoria, severidade e justificativa, risco, recomendação, situação na versão revisada e teste que evidencia, está em **[`PLANO_DE_TESTE.xlsx`](PLANO_DE_TESTE.xlsx), aba CAIXA BRANCA (ESTÁTICO)**. A tabela abaixo resume os 25 achados.

**Como a planilha está organizada.** Ela usa o modelo oficial da disciplina. Só a aba CAIXA BRANCA (ESTÁTICO) foi preenchida; as outras abas continuam como no modelo. O checklist do modelo (ID, ITEM, STATUS, ARTEFATO COM ERRO, CORREÇÕES A SEREM REALIZADAS) foi mantido. Os 8 itens originais foram respondidos para este código e outros 14 foram acrescentados, totalizando 22 itens verificados, dos quais 19 têm ocorrência. Para cobrir o que o enunciado exige, foram acrescentadas as colunas DESCRIÇÃO DA OCORRÊNCIA / EVIDÊNCIA, CATEGORIA, SEVERIDADE, JUSTIFICATIVA DA SEVERIDADE, RISCO / CONSEQUÊNCIA e REF. README / TESTES. Seguindo a convenção de cores do modelo, linhas vermelhas são ocorrências e linhas azuis são itens verificados sem problema. Alguns itens da planilha agrupam mais de um achado desta tabela; o vínculo está na coluna REF., que aponta para os IDs E01–E25 e para os testes.

**Escala de severidade usada:**
- **Baixa:** estilo ou manutenção, sem efeito no resultado.
- **Média:** resultado incorreto em entrada atípica, ou risco condicional.
- **Alta:** valor ou aprovação incorretos com entrada plausível.
- **Crítica:** aprova pedidos inválidos ou esconde falhas de forma sistemática.

**Totais:** 2 críticas · 7 altas · 8 médias · 8 baixas.

| ID | Localização | Categoria | Severidade | Ocorrência (resumo) | Teste |
|---|---|---|---|---|---|
| E01 | Classe e métodos (L2, L6, L25, L47) | Documentação | **Baixa** | Ausência total de documentação: não há descrição do contrato dos métodos, das regras de negócio nem do significado do retorno de processar. | — |
| E02 | calcularAcrescimo L14, L16; processar L33, L34 | Legibilidade / Manutenibilidade | **Média** | Números mágicos: taxas, limite VIP e fator de desconto estão espalhados como literais. | — |
| E03 | calcularAcrescimo L6, L8–L12 | Validação de entrada / Projeto | **Alta** | Forma de pagamento tipada como String e comparada com diferenciação de maiúsculas: "credito" ou " PIX" não casam com nenhum case. | CT06, CT28 |
| E04 | calcularAcrescimo L19–L20 | Falha lógica / Validação | **Alta** | O default trata QUALQUER forma desconhecida ("BOLETO", "DEBITO", erro de digitação) como acréscimo zero, em silêncio. | CT04, CT27 |
| E05 | calcularAcrescimo L8 | Validação de entrada / Exceções | **Média** | switch sobre String nula lança NullPointerException ("String.hashCode()"), sem mensagem de negócio. | CT07, CT19 |
| E06 | calcularAcrescimo L6, L13 | Validação de entrada / Condições de borda | **Média** | parcelas não é validado: 0 ou negativo cai no else (taxa à vista); não há limite máximo; PIX aceita qualquer número de parcelas. | CT08, CR03, CR04, CR05 |
| E07 | calcularAcrescimo L6, L14, L16 | Validação de entrada | **Média** | subtotal não é validado: valor negativo gera acréscimo negativo (desconto); NaN/Infinity se propagam. | CT09, CR07 |
| E08 | calcularAcrescimo L7, L10, L20 | Redundância | **Baixa** | Atribuições redundantes: acrescimo já começa em 0 e é reatribuído a 0 nos casos PIX e default. | — |
| E09 | Atributos L3; calcularAcrescimo L14, L16; processar L26, L30, L34, L36 | Boas práticas / Confiabilidade | **Alta** | Valores monetários em double: erro de representação binária e nenhum arredondamento para centavos. | CT22, CT26 |
| E10 | processar L28 | Validação de entrada / Exceções | **Alta** | Lista de preços nula provoca NullPointerException na condição do laço, que é engolida pelo catch vazio. | CT17, CT18, CR01 |
| E11 | processar L29–L31 | Falha lógica / Validação | **Alta** | Preços negativos são ignorados em silêncio em vez de rejeitar o pedido. | CT12, CR02 |
| E12 | processar L29 | Condições de borda | **Média** | NaN é ignorado (NaN >= 0 é falso) e +Infinity é aceito, gerando total infinito aprovado. | CT15, CT16 |
| E13 | processar L28–L40 | Falha lógica | **Alta** | Pedido sem nenhum item é aprovado. | CT10 |
| E14 | processar L33 | Condições de borda / Documentação | **Baixa** | Limite do desconto VIP é estritamente maior que 100: subtotal exatamente 100,00 não ganha desconto. Regra não documentada. | CT21, CT22 |
| E15 | processar L33–L36 | Documentação / Regra de negócio | **Baixa** | O acréscimo é calculado sobre o subtotal já com desconto; a ordem das operações não está documentada. | CT24 |
| E16 | processar L37 | Falha lógica / Redundância | **Média** | Condição sempre verdadeira: subtotal soma só valores >= 0 e o acréscimo é subtotal × taxa >= 0. O ramo falso é inalcançável (caminho CB6 inviável) — falsa sensação de validação. | CT15 |
| E17 | Atributo L4; processar L39, L44 | Estado dos atributos / Retorno | **Crítica** | aprovado nunca volta a false. Depois do primeiro pedido aprovado, qualquer chamada que falhar devolve true. | CT18, CT20, CR02 |
| E18 | processar L41–L43 | Tratamento de exceções | **Crítica** | Captura genérica e vazia: engole NPE e qualquer outro erro (inclusive defeitos de programação), sem log nem sinalização. | CT29 |
| E19 | Atributo L3; processar L38; getUltimoTotal L47–L49 | Estado dos atributos / Retorno | **Média** | Quando o pedido falha, getUltimoTotal() continua devolvendo o total de um pedido anterior, e não há como saber o motivo da falha. | CR01, CR02, CR10 |
| E20 | processar L25–L45 | Organização / Responsabilidades / Nomenclatura | **Baixa** | Método com muitas responsabilidades (somar, descontar, calcular acréscimo, aprovar, guardar estado); parâmetro booleano 'vip' (flag argument); nome não indica que o retorno é a aprovação. | — |
| E21 | Atributos L3–L4; processar | Confiabilidade / Concorrência | **Média** | A instância guarda estado (ultimoTotal, aprovado) sem sincronização; se compartilhada entre threads, um pedido pode ler o resultado de outro. | — |
| E22 | Atributos L3–L4 | Boas práticas | **Baixa** | Inicializações explícitas redundantes com os valores padrão da linguagem. | — |
| E23 | Arquivo L1–L2 | Organização | **Baixa** | Classe no pacote padrão (default package). | — |
| E24 | calcularAcrescimo L8–L20 + processar L36 | Segurança | **Alta** | Segurança (lógica de negócio): quem controla o campo de pagamento pode evitar a taxa do crédito enviando um valor não reconhecido; não há trilha de auditoria das rejeições. | CT04, CT06, CT27, CT28 |
| E25 | Classe inteira | Recursos externos | **Baixa** | Não há recursos externos (arquivo, conexão, stream) a abrir ou fechar neste cenário; o único tratamento de exceção existente é o catch vazio (E18). | — |

### Discussão por eixo exigido

**Documentação, nomenclatura, organização, legibilidade e responsabilidades.** Não há nenhum comentário além do que acompanha o `catch` vazio (E01). As regras de negócio só existem como literais: `0.08`, `0.03`, `100` e `0.90` (E02). `processar` acumula cinco responsabilidades: somar, descontar, calcular acréscimo, aprovar e guardar estado. Recebe ainda um parâmetro booleano de controle (`vip`) e tem um nome que não diz que o retorno é a aprovação (E20). A classe fica no pacote padrão (E23).

**Validação de entrada, estado dos atributos, condições de borda e retornos.** Nenhum parâmetro é validado: `pagamento` nulo, desconhecido ou em minúsculas (E03, E04, E05), `parcelas` ≤ 0 (E06), `subtotal` negativo (E07), `precos` nulo, vazio, negativo, NaN ou infinito (E10–E13). O defeito mais grave é de **estado**: `aprovado` nunca volta a `false` (L4, L39, L44). Depois do primeiro pedido aprovado, toda chamada que falhar devolve `true` (E17). `ultimoTotal` fica com o valor de um pedido anterior (E19). A condição `total >= 0` (L37) é sempre verdadeira, então o ramo falso é inalcançável (E16). O limite VIP é `> 100`, então 100,00 não ganha desconto, e a regra não está documentada (E14).

**Recursos externos, fechamento e tratamento de exceções.** Não há arquivos nem conexões neste cenário (E25, informativo). O tratamento de exceções existente é um `catch (RuntimeException e)` **vazio** (L41–L43). Ele engole o `NullPointerException` de `precos.length` (L28) e o de `switch (pagamento)` (L8, propagado de `calcularAcrescimo`), além de qualquer defeito de programação, sem log (E18).

**Segurança, falhas lógicas, redundâncias e boas práticas.** Dinheiro em `double`: `0.1 + 0.2 = 0.30000000000000004` e não há arredondamento para centavos (E09). Quem controla o campo de pagamento escapa da taxa do crédito enviando `"credito"` ou um valor inexistente, e nada é registrado (E24, falha de lógica de negócio). Há atribuições redundantes `acrescimo = 0` (E08) e inicializações redundantes dos atributos (E22). Como a instância guarda estado mutável sem sincronização, ela não é segura para uso concorrente (E21).

---

## 4. Grafos de fluxo de controle e convenções

### Convenções adotadas

1. **Versão de referência:** os grafos, V(G) e caminhos foram calculados sobre o **código original**, antes das correções.
2. **Nós:** a entrada, cada bloco de comandos sequenciais, cada decisão explícita (`if`, `for`, `switch`) e a saída. Comandos sequenciais consecutivos ficam no mesmo nó. Exemplos: o nó 1 de `processar` agrupa `subtotal = 0`, o início do `try` e a inicialização `i = 0` do `for`; o nó 11 agrupa `ultimoTotal = total; aprovado = true`.
3. **Laço `for`:** o nó 2 de `processar` é a condição `i < precos.length`. A aresta F (b7) é o **término do laço** e o incremento `i++` é um nó próprio (5), com aresta de volta (b6).
4. **`switch`:** o nó do `switch` tem uma aresta por rótulo, ou seja, `"PIX"`, `"CREDITO"` e `default`. Cada `break` está contabilizado como aresta para o nó após o `switch` (a9, a10). O `default` não tem `break`, mas é o último rótulo e segue direto para o mesmo nó (a11).
5. **`return`:** cada método tem um único `return`, que é o nó de saída (nó 9 de `calcularAcrescimo`, nó 13 de `processar`).
6. **Condição composta:** `vip && subtotal > 100` (L33) foi **dividida em dois nós predicados** (6 e 7), conforme Pressman, porque o `&&` faz curto-circuito e cria dois desvios reais. Sem essa divisão, V(G) de `processar` seria 7.
7. **Fluxo excepcional (try/catch):** foram modeladas **as exceções que podem realmente ocorrer** e cair no `catch`:
   - **e1:** nó 2 → nó 12. `NullPointerException` ao avaliar `precos.length` com `precos == null`.
   - **e2:** nó 9 → nó 12. `NullPointerException` lançada dentro de `calcularAcrescimo` quando `pagamento == null` (o `switch` sobre `String` chama `hashCode()`) e propagada até o `catch` de `processar`.
   - **e3:** nó 12 → nó 13. Saída do `catch` vazio para o `return aprovado`.

   **Não modeladas:** `ArrayIndexOutOfBoundsException` em `precos[i]` (impossível, porque `i < precos.length` é checado antes), exceções aritméticas (operações com `double` não lançam exceção) e `Error`s como `OutOfMemoryError` (não são `RuntimeException`, então o `catch` não as captura).
8. **`calcularAcrescimo` não tem `try/catch`.** O NPE com `pagamento == null` sai do método de forma anormal e é representado **no grafo de `processar`** (aresta e2), onde é capturado. No grafo de `calcularAcrescimo` ele não é aresta, para não criar um nó de saída excepcional artificial. Os casos CT07 e CT19 testam esse cenário.
9. Arestas normais: `a1..a11` em `calcularAcrescimo` e `b1..b16` em `processar`. Arestas excepcionais: `e1..e3`, **tracejadas em vermelho**.

### Grafo 1 — `calcularAcrescimo(...)` (original)

![Grafo de fluxo de controle de calcularAcrescimo](diagramas/grafo_calcularAcrescimo.png)

| Nó | Linhas | Conteúdo |
|---|---|---|
| 1 | L7 | entrada; `acrescimo = 0` |
| 2 | L8 | **decisão** `switch (pagamento)` |
| 3 | L9–L11 | `case "PIX"`: `acrescimo = 0; break;` |
| 4 | L12–L13 | `case "CREDITO"`: **decisão** `if (parcelas > 1)` |
| 5 | L14 | `acrescimo = subtotal * 0.08` |
| 6 | L16 | `acrescimo = subtotal * 0.03` |
| 7 | L17–L18 | fim do `if`; `break;` |
| 8 | L19–L20 | `default`: `acrescimo = 0` |
| 9 | L21–L22 | fim do `switch`; `return acrescimo` (saída) |

**Arestas (11):** a1 (1→2), a2 (2→3, "PIX"), a3 (2→4, "CREDITO"), a4 (2→8, default), a5 (4→5, V), a6 (4→6, F), a7 (5→7), a8 (6→7), a9 (3→9, break), a10 (7→9, break), a11 (8→9).

### Grafo 2 — `processar(...)` (original)

![Grafo de fluxo de controle de processar](diagramas/grafo_processar.png)

| Nó | Linhas | Conteúdo |
|---|---|---|
| 1 | L26–L28 | entrada; `subtotal = 0`; início do `try`; `int i = 0` |
| 2 | L28 | **decisão** do laço `i < precos.length` (pode lançar NPE → e1) |
| 3 | L29 | **decisão** `if (precos[i] >= 0)` |
| 4 | L30 | `subtotal += precos[i]` |
| 5 | L28 | `i++` |
| 6 | L33 | **decisão** `vip` (1ª parte do `&&`) |
| 7 | L33 | **decisão** `subtotal > 100` (2ª parte do `&&`) |
| 8 | L34 | `subtotal = subtotal * 0.90` |
| 9 | L36 | `total = subtotal + calcularAcrescimo(...)`, **chamada que liga os dois métodos** (pode lançar NPE → e2) |
| 10 | L37 | **decisão** `if (total >= 0)` |
| 11 | L38–L39 | `ultimoTotal = total; aprovado = true` |
| 12 | L41–L42 | `catch (RuntimeException e)` vazio |
| 13 | L44 | `return aprovado` (saída) |

**Arestas (19 = 16 normais + 3 excepcionais):** b1 (1→2), b2 (2→3, V), b3 (3→4, V), b4 (3→5, F), b5 (4→5), b6 (5→2, volta), b7 (2→6, F = fim do laço), b8 (6→7, V), b9 (6→9, F), b10 (7→8, V), b11 (7→9, F), b12 (8→9), b13 (9→10), b14 (10→11, V), b15 (10→13, F), b16 (11→13), **e1** (2→12), **e2** (9→12), **e3** (12→13).

As contagens acima foram conferidas automaticamente a partir dos arquivos-fonte `.dot`, que são exatamente os grafos desenhados nas imagens.

---

## 5. Cálculo de V(G) por método

Fórmula: **V(G) = E − N + 2P**, com P = 1, porque cada grafo de método é um único componente conectado.

| Método | N (nós) | E (arestas) | P | V(G) = E − N + 2P | Verificação por decisões | Verificação por regiões |
|---|---|---|---|---|---|---|
| `calcularAcrescimo` | 9 | 11 | 1 | 11 − 9 + 2 = **4** | 3 + 1 = 4 | 4 |
| `processar` | 13 | 19 | 1 | 19 − 13 + 2 = **8** | 7 + 1 = 8 | 8 |

### `calcularAcrescimo`: checagens

- **Por decisões:** a convenção para o `switch` é que um nó com *k* saídas vale *k − 1* decisões binárias. O `switch` (nó 2) tem 3 saídas e vale 2; o `if` (nó 4) vale 1. Total: 3 decisões → V(G) = 3 + 1 = **4**.
- **Por regiões** (grafo planar como desenhado): R1 = 2→3→9 com 2→4→5→7→9; R2 = 4→5→7 com 4→6→7; R3 = 2→4→6→7→9 com 2→8→9; R4 = região externa. Total = **4**.

### `processar`: checagens

- **Por decisões** (soma de *saídas − 1* dos nós com mais de uma saída):

  | Nó | Saídas | Contribuição |
  |---|---|---|
  | 2 (`for`) | 3 (V, F, exceção e1) | 2 |
  | 3, 6, 7, 10 | 2 cada | 1 cada = 4 |
  | 9 (chamada) | 2 (normal, exceção e2) | 1 |

  Total: 7 → V(G) = 7 + 1 = **8**.
- **Por regiões:** (a) 3→4→5 com 3→5; (b) 2→3→5→2 (b2, b4, b6); (c) 6→7→9 com 6→9; (d) 7→8→9 com 7→9; (e) 10→11→13 com 10→13; (f) 2→6→9→12 com 2→12 (b7, b9, e2, e1); (g) 9→10→11→13 com 9→12→13 (b13, b14, b16, e3, e2); (h) externa. Total = **8**.

### Efeito das convenções no valor

| Variante | V(G) de `processar` |
|---|---|
| Sem arestas excepcionais e sem dividir o `&&` | 6 |
| Sem arestas excepcionais, com `&&` dividido | 7 |
| Com arestas excepcionais, sem dividir o `&&` | 7 |
| **Com arestas excepcionais e `&&` dividido (adotado)** | **8** |

**Conferência com ferramenta independente.** A ferramenta [lizard](https://github.com/terryyin/lizard) ([`evidencias/complexidade_lizard.txt`](evidencias/complexidade_lizard.txt)) dá **4** para `calcularAcrescimo`, igual ao grafo, e **7** para `processar`. A diferença de 1 é de convenção: o lizard soma +1 por `catch`, enquanto o grafo adotado modela **dois pontos distintos** que desviam para o `catch` (e1 e e2), cada um gerando um caminho independente.

---

## 6. Caminhos básicos independentes

Os conjuntos abaixo têm exatamente V(G) caminhos. Na ordem apresentada, **cada caminho introduz ao menos uma aresta nova**, o que garante independência linear. Não são todos os caminhos possíveis: o laço gera infinitos caminhos, e a base usa só 0 ou 1 iteração.

### `calcularAcrescimo`: V(G) = 4

| Caminho | Nós percorridos | Arestas novas | Condição de execução | Testes |
|---|---|---|---|---|
| C1 | 1 → 2 → 3 → 9 | a1, a2, a9 | `pagamento = "PIX"` | CT01 |
| C2 | 1 → 2 → 4 → 5 → 7 → 9 | a3, a5, a7, a10 | `pagamento = "CREDITO"` e `parcelas > 1` | CT02, CT05 (borda `parcelas = 2`) |
| C3 | 1 → 2 → 4 → 6 → 7 → 9 | a6, a8 | `pagamento = "CREDITO"` e `parcelas ≤ 1` | CT03, CT08 (`parcelas = 0`) |
| C4 | 1 → 2 → 8 → 9 | a4, a11 | `pagamento` não nulo e diferente de `"PIX"`/`"CREDITO"` (ex.: `"BOLETO"`, `"credito"`) | CT04, CT06 |

Fora da base: `pagamento == null` lança NPE no nó 2. É testado em CT07 e modelado como aresta e2 no grafo de `processar`.

### `processar`: V(G) = 8

| Caminho | Nós percorridos | Arestas novas | Condição de execução (decisões, iterações, exceções) | Testes |
|---|---|---|---|---|
| CB1 | 1 → 2 → 6 → 9 → 10 → 11 → 13 | b1, b7, b9, b13, b14, b16 | `precos` vazio (laço com **0 iterações**), `vip = false`, pagamento válido | CT10 |
| CB2 | 1 → 2 → 3 → 4 → 5 → 2 → 6 → 9 → 10 → 11 → 13 | b2, b3, b5, b6 | **1 iteração** com preço ≥ 0; `vip = false` | CT11, CT23, CT25, CT26 |
| CB3 | 1 → 2 → 3 → 5 → 2 → 6 → 9 → 10 → 11 → 13 | b4 | 1 iteração com preço < 0 (ou NaN, pois `NaN >= 0` é falso) | CT12, CT16 |
| CB4 | 1 → 2 → 3 → 4 → 5 → 2 → 6 → 7 → 9 → 10 → 11 → 13 | b8, b11 | `vip = true` e `subtotal ≤ 100` | CT13, CT21 (borda 100) |
| CB5 | 1 → 2 → 3 → 4 → 5 → 2 → 6 → 7 → 8 → 9 → 10 → 11 → 13 | b10, b12 | `vip = true` e `subtotal > 100` | CT14, CT22 (borda 100,01), CT24 |
| CB6 | 1 → 2 → 3 → 4 → 5 → 2 → 6 → 9 → 10 → 13 | b15 | `total < 0`. **Inviável com a implementação real** (ver abaixo) | CT15 (tentativa), CT30 (com *stub*) |
| CB7 | 1 → 2 → 12 → 13 | e1, e3 | `precos == null`: NPE na condição do laço, capturado pelo `catch` | CT17, CT18 |
| CB8 | 1 → 2 → 3 → 4 → 5 → 2 → 6 → 9 → 12 → 13 | e2 | `pagamento == null`: NPE dentro de `calcularAcrescimo`, capturado em `processar` | CT19, CT20, CT29 (com *stub*) |

### Caminho inviável CB6 e cobertura

A aresta b15 (`total >= 0` falso) nunca é percorrida pela implementação real. `subtotal` só soma valores ≥ 0, que podem ser `+Infinity` mas nunca `NaN`, porque `NaN` é descartado pelo nó 3. O acréscimo é `subtotal × taxa ≥ 0`. Mesmo com `+Infinity` (CT15), `total` vale `Infinity` e `Infinity >= 0` é verdadeiro. Qualquer base precisa conter b15, porque ela é uma aresta do grafo. Portanto **o código original não admite 100% de cobertura de arestas sem test double**: com a implementação real, a cobertura máxima é 18/19 arestas (94,7%). O caso **CT30** substitui `calcularAcrescimo` por um *stub* que devolve −100 e executa CB6. Assim as 19 arestas são cobertas, e fica evidente que o `if` da L37 é código morto (achado E16).

### Caminhos que dependem de condições difíceis de induzir e estratégias (item 2.6)

| Situação | Por que é difícil | Estratégia usada / sugerida |
|---|---|---|
| CB6: `total < 0` | Impossível com a implementação real | **Stub** por subclasse anônima que sobrescreve `calcularAcrescimo` (é público e não final) e devolve valor negativo (CT30) |
| e2: exceção vinda de `calcularAcrescimo` por motivo diferente de `pagamento == null` | Exigiria defeito real no cálculo | **Stub** que lança `IllegalStateException` (CT29). Prova que o original engole o erro e o revisado o propaga |
| Interação com estado (`aprovado` herdado) | Depende da ordem das chamadas | **Fixture de pré-condição** `jaAprovado()`, que aprova um pedido antes do caso (CT18, CT20) |
| Concorrência (E21) | Intercalação de threads não é determinística | Teste de estresse com `ExecutorService` e várias threads compartilhando a instância, ou ferramenta dedicada (jcstress). Não automatizado aqui (ver Limitações) |
| Recursos externos | Inexistentes neste cenário | Não se aplica. Num cenário com repositório/JDBC, o recomendado seria *fake* em memória ou *mock* (ex.: Mockito) |

---

## 7. Matriz de casos de teste e resultados

- **Resultado esperado** = comportamento **correto** pelas regras de negócio, e é o mesmo para as duas versões. No original, o caso **falha de propósito** quando o legado diverge, e a falha é a evidência técnica do defeito.
- **Caminho** refere-se aos grafos do **original** (seção 6).
- Valores do original são formatados com 2 casas quando cabem; quando o `double` tem mais casas, o valor exato é mostrado (ex.: `0.30000000000000004`) para o defeito ficar visível.
- As tabelas abaixo foram **geradas a partir da execução real**. Fontes: [`evidencias/resultado_testes_original.md`](evidencias/resultado_testes_original.md), [`evidencias/resultado_testes_revisado.md`](evidencias/resultado_testes_revisado.md) e as saídas de terminal `evidencias/saida_testes_*.txt`.
- **Evidência reproduzível:** `testes/run-tests.bat` (Windows) ou `bash testes/run-tests.sh`. Cada caso é um `v.caso("CTxx", ...)` em `testes/original/TestesOriginal.java` e `testes/revisado/TestesRevisado.java`.
- **Coluna Evidência:** cada link abre a linha exata do log de execução (`evidencias/saida_testes_*.txt`) onde aparecem o caso, a pré-condição, a entrada, o esperado, o observado e a situação.

**Tipos de caso:**
- **normais:** CT01–CT03, CT11, CT13, CT14, CT23–CT25;
- **limites:** CT05, CT21, CT22, CR04, CR08;
- **erros e entradas inválidas:** CT04, CT06–CT10, CT12, CT15–CT20, CT26–CT28;
- **test doubles:** CT29, CT30;
- **estado:** CT18, CT20, CR02, CR10.

### 7.1 Casos executados nas duas versões

| ID | Método | Caminho | Pré-condição | Entrada | Resultado esperado | Observado — original | Situação | Observado — revisado | Situação | Evidência |
|---|---|---|---|---|---|---|---|---|---|---|
| CT01 | calcularAcrescimo | C1 | instância nova | `("PIX", 100.0, 1)` | `0.00` | `0.00` | ✅ passou | `0.00` | ✅ passou | [original L7](evidencias/saida_testes_original.txt#L7)<br>[revisado L7](evidencias/saida_testes_revisado.txt#L7) |
| CT02 | calcularAcrescimo | C2 | instância nova | `("CREDITO", 100.0, 3)` | `8.00` | `8.00` | ✅ passou | `8.00` | ✅ passou | [original L13](evidencias/saida_testes_original.txt#L13)<br>[revisado L13](evidencias/saida_testes_revisado.txt#L13) |
| CT03 | calcularAcrescimo | C3 | instância nova | `("CREDITO", 100.0, 1)` | `3.00` | `3.00` | ✅ passou | `3.00` | ✅ passou | [original L19](evidencias/saida_testes_original.txt#L19)<br>[revisado L19](evidencias/saida_testes_revisado.txt#L19) |
| CT04 | calcularAcrescimo | C4 | instância nova | `("BOLETO", 100.0, 1) — forma inexistente` | `exceção IllegalArgumentException*` | `0.00` | ❌ falhou | `exceção IllegalArgumentException: Forma de pagamento é obrigatória.` | ✅ passou | [original L25](evidencias/saida_testes_original.txt#L25)<br>[revisado L25](evidencias/saida_testes_revisado.txt#L25) |
| CT05 | calcularAcrescimo | C2 (limite parcelas=2) | instância nova | `("CREDITO", 100.0, 2)` | `8.00` | `8.00` | ✅ passou | `8.00` | ✅ passou | [original L31](evidencias/saida_testes_original.txt#L31)<br>[revisado L31](evidencias/saida_testes_revisado.txt#L31) |
| CT06 | calcularAcrescimo | C4 (deveria ser C2) | instância nova | `("credito", 100.0, 3) — minúsculas` | `8.00` | `0.00` | ❌ falhou | `8.00` | ✅ passou | [original L37](evidencias/saida_testes_original.txt#L37)<br>[revisado L37](evidencias/saida_testes_revisado.txt#L37) |
| CT07 | calcularAcrescimo | exceção no nó 2 | instância nova | `(null, 100.0, 1)` | `exceção IllegalArgumentException*` | `exceção NullPointerException: Cannot invoke "String.hashCode()" because "<local7>" is null` | ❌ falhou | `exceção IllegalArgumentException: Forma de pagamento é obrigatória.` | ✅ passou | [original L43](evidencias/saida_testes_original.txt#L43)<br>[revisado L43](evidencias/saida_testes_revisado.txt#L43) |
| CT08 | calcularAcrescimo | C3 (parcelas inválidas) | instância nova | `("CREDITO", 100.0, 0)` | `exceção IllegalArgumentException*` | `3.00` | ❌ falhou | `exceção IllegalArgumentException: Crédito aceita de 1 a 12 parcelas (informado: 0).` | ✅ passou | [original L49](evidencias/saida_testes_original.txt#L49)<br>[revisado L49](evidencias/saida_testes_revisado.txt#L49) |
| CT09 | calcularAcrescimo | C2 (subtotal negativo) | instância nova | `("CREDITO", -100.0, 3)` | `exceção IllegalArgumentException*` | `-8.00` | ❌ falhou | `exceção IllegalArgumentException: Subtotal deve ser informado e não pode ser negativo.` | ✅ passou | [original L55](evidencias/saida_testes_original.txt#L55)<br>[revisado L55](evidencias/saida_testes_revisado.txt#L55) |
| CT10 | processar | CB1 | instância nova | `({}, "PIX", false, 1) — pedido vazio` | `retorno=false; ultimoTotal=0.00` | `retorno=true; ultimoTotal=0.00` | ❌ falhou | `retorno=false; ultimoTotal=0.00` | ✅ passou | [original L61](evidencias/saida_testes_original.txt#L61)<br>[revisado L61](evidencias/saida_testes_revisado.txt#L61) |
| CT11 | processar | CB2 | instância nova | `({50.0}, "PIX", false, 1)` | `retorno=true; ultimoTotal=50.00` | `retorno=true; ultimoTotal=50.00` | ✅ passou | `retorno=true; ultimoTotal=50.00` | ✅ passou | [original L67](evidencias/saida_testes_original.txt#L67)<br>[revisado L67](evidencias/saida_testes_revisado.txt#L67) |
| CT12 | processar | CB3 | instância nova | `({-10.0}, "PIX", false, 1) — preço negativo` | `retorno=false; ultimoTotal=0.00` | `retorno=true; ultimoTotal=0.00` | ❌ falhou | `retorno=false; ultimoTotal=0.00` | ✅ passou | [original L73](evidencias/saida_testes_original.txt#L73)<br>[revisado L73](evidencias/saida_testes_revisado.txt#L73) |
| CT13 | processar | CB4 | instância nova | `({50.0}, "PIX", true, 1) — VIP abaixo do limite` | `retorno=true; ultimoTotal=50.00` | `retorno=true; ultimoTotal=50.00` | ✅ passou | `retorno=true; ultimoTotal=50.00` | ✅ passou | [original L79](evidencias/saida_testes_original.txt#L79)<br>[revisado L79](evidencias/saida_testes_revisado.txt#L79) |
| CT14 | processar | CB5 | instância nova | `({200.0}, "PIX", true, 1) — VIP com desconto` | `retorno=true; ultimoTotal=180.00` | `retorno=true; ultimoTotal=180.00` | ✅ passou | `retorno=true; ultimoTotal=180.00` | ✅ passou | [original L85](evidencias/saida_testes_original.txt#L85)<br>[revisado L85](evidencias/saida_testes_revisado.txt#L85) |
| CT15 | processar | CB6 (tentativa; inviável) | instância nova | `({+Infinity}, "PIX", false, 1)` | `retorno=false; ultimoTotal=0.00` | `retorno=true; ultimoTotal=Infinity` | ❌ falhou | `retorno=false; ultimoTotal=0.00` | ✅ passou | [original L91](evidencias/saida_testes_original.txt#L91)<br>[revisado L91](evidencias/saida_testes_revisado.txt#L91) |
| CT16 | processar | CB3 (NaN) | instância nova | `({NaN}, "PIX", false, 1)` | `retorno=false; ultimoTotal=0.00` | `retorno=true; ultimoTotal=0.00` | ❌ falhou | `retorno=false; ultimoTotal=0.00` | ✅ passou | [original L97](evidencias/saida_testes_original.txt#L97)<br>[revisado L97](evidencias/saida_testes_revisado.txt#L97) |
| CT17 | processar | CB7 | instância nova | `(null, "PIX", false, 1)` | `retorno=false; ultimoTotal=0.00` | `retorno=false; ultimoTotal=0.00` | ✅ passou | `retorno=false; ultimoTotal=0.00` | ✅ passou | [original L103](evidencias/saida_testes_original.txt#L103)<br>[revisado L103](evidencias/saida_testes_revisado.txt#L103) |
| CT18 | processar | CB7 + estado | instância que já aprovou {50.0}, PIX (ultimoTotal=50.00) | `(null, "PIX", false, 1)` | `retorno=false; ultimoTotal=50.00` | `retorno=true; ultimoTotal=50.00` | ❌ falhou | `retorno=false; ultimoTotal=50.00` | ✅ passou | [original L109](evidencias/saida_testes_original.txt#L109)<br>[revisado L109](evidencias/saida_testes_revisado.txt#L109) |
| CT19 | processar + calcularAcrescimo | CB8 | instância nova | `({50.0}, null, false, 1)` | `retorno=false; ultimoTotal=0.00` | `retorno=false; ultimoTotal=0.00` | ✅ passou | `retorno=false; ultimoTotal=0.00` | ✅ passou | [original L115](evidencias/saida_testes_original.txt#L115)<br>[revisado L115](evidencias/saida_testes_revisado.txt#L115) |
| CT20 | processar + calcularAcrescimo | CB8 + estado | instância que já aprovou {50.0}, PIX (ultimoTotal=50.00) | `({80.0}, null, false, 1)` | `retorno=false; ultimoTotal=50.00` | `retorno=true; ultimoTotal=50.00` | ❌ falhou | `retorno=false; ultimoTotal=50.00` | ✅ passou | [original L121](evidencias/saida_testes_original.txt#L121)<br>[revisado L121](evidencias/saida_testes_revisado.txt#L121) |
| CT21 | processar | CB4 (limite VIP = 100) | instância nova | `({100.0}, "PIX", true, 1)` | `retorno=true; ultimoTotal=100.00` | `retorno=true; ultimoTotal=100.00` | ✅ passou | `retorno=true; ultimoTotal=100.00` | ✅ passou | [original L127](evidencias/saida_testes_original.txt#L127)<br>[revisado L127](evidencias/saida_testes_revisado.txt#L127) |
| CT22 | processar | CB5 (limite VIP = 100.01) | instância nova | `({100.01}, "PIX", true, 1)` | `retorno=true; ultimoTotal=90.01` | `retorno=true; ultimoTotal=90.009` | ❌ falhou | `retorno=true; ultimoTotal=90.01` | ✅ passou | [original L133](evidencias/saida_testes_original.txt#L133)<br>[revisado L133](evidencias/saida_testes_revisado.txt#L133) |
| CT23 | processar + calcularAcrescimo | CB2 + C2 | instância nova | `({100.0}, "CREDITO", false, 3)` | `retorno=true; ultimoTotal=108.00` | `retorno=true; ultimoTotal=108.00` | ✅ passou | `retorno=true; ultimoTotal=108.00` | ✅ passou | [original L139](evidencias/saida_testes_original.txt#L139)<br>[revisado L139](evidencias/saida_testes_revisado.txt#L139) |
| CT24 | processar + calcularAcrescimo | CB5 + C2 | instância nova | `({200.0}, "CREDITO", true, 2)` | `retorno=true; ultimoTotal=194.40` | `retorno=true; ultimoTotal=194.40` | ✅ passou | `retorno=true; ultimoTotal=194.40` | ✅ passou | [original L145](evidencias/saida_testes_original.txt#L145)<br>[revisado L145](evidencias/saida_testes_revisado.txt#L145) |
| CT25 | processar + calcularAcrescimo | CB2 + C3 | instância nova | `({100.0}, "CREDITO", false, 1)` | `retorno=true; ultimoTotal=103.00` | `retorno=true; ultimoTotal=103.00` | ✅ passou | `retorno=true; ultimoTotal=103.00` | ✅ passou | [original L151](evidencias/saida_testes_original.txt#L151)<br>[revisado L151](evidencias/saida_testes_revisado.txt#L151) |
| CT26 | processar | CB2 (precisão) | instância nova | `({0.1, 0.2}, "PIX", false, 1)` | `retorno=true; ultimoTotal=0.30` | `retorno=true; ultimoTotal=0.30000000000000004` | ❌ falhou | `retorno=true; ultimoTotal=0.30` | ✅ passou | [original L157](evidencias/saida_testes_original.txt#L157)<br>[revisado L157](evidencias/saida_testes_revisado.txt#L157) |
| CT27 | processar + calcularAcrescimo | CB2 + C4 | instância nova | `({100.0}, "BOLETO", false, 1)` | `retorno=false; ultimoTotal=0.00` | `retorno=true; ultimoTotal=100.00` | ❌ falhou | `retorno=false; ultimoTotal=0.00` | ✅ passou | [original L163](evidencias/saida_testes_original.txt#L163)<br>[revisado L163](evidencias/saida_testes_revisado.txt#L163) |
| CT28 | processar + calcularAcrescimo | CB2 + C4 (deveria ser C2) | instância nova | `({100.0}, "credito", false, 3)` | `retorno=true; ultimoTotal=108.00` | `retorno=true; ultimoTotal=100.00` | ❌ falhou | `retorno=true; ultimoTotal=108.00` | ✅ passou | [original L169](evidencias/saida_testes_original.txt#L169)<br>[revisado L169](evidencias/saida_testes_revisado.txt#L169) |
| CT29 | processar + calcularAcrescimo (stub) | CB8 via test double | stub cujo calcularAcrescimo lança IllegalStateException | `({50.0}, "PIX", false, 1)` | `exceção IllegalStateException*` | `retorno=false; ultimoTotal=0.00` | ❌ falhou | `exceção IllegalStateException: falha simulada no cálculo do acréscimo` | ✅ passou | [original L175](evidencias/saida_testes_original.txt#L175)<br>[revisado L175](evidencias/saida_testes_revisado.txt#L175) |
| CT30 | processar + calcularAcrescimo (stub) | CB6 via test double | stub cujo calcularAcrescimo devolve -100.0 | `({50.0}, "PIX", false, 1)` | `retorno=false; ultimoTotal=0.00` | `retorno=false; ultimoTotal=0.00` | ✅ passou | N/A (ramo removido) | — | [original L181](evidencias/saida_testes_original.txt#L181) |

**Observação:** CT17 e CT19 passam no original só porque a instância é nova (`aprovado` ainda é `false`). A exceção foi engolida do mesmo jeito. CT18 e CT20 repetem os cenários com uma instância que já aprovou um pedido e expõem o defeito.

**Resumo:** original **14/30** passaram (16 falhas, todas explicadas pelos achados da seção 3); revisado **39/39** passaram, contando também os casos CR da tabela 7.2.

### 7.2 Casos exclusivos da versão revisada

Cobrem as regras e os ramos novos: motivo de rejeição, reinício de estado, limites de parcelas e normalização do código.

| ID | Método | Objetivo | Pré-condição | Entrada | Resultado esperado | Observado | Situação | Evidência |
|---|---|---|---|---|---|---|---|---|
| CR01 | processar | rejeição com motivo | instância nova | `(null, "PIX", false, 1)` | `O pedido deve ter ao menos um item.` | `O pedido deve ter ao menos um item.` | ✅ passou | [revisado L181](evidencias/saida_testes_revisado.txt#L181) |
| CR02 | processar / isAprovado | estado reiniciado | instância que já aprovou {50.0}, PIX (ultimoTotal=50.00) | `({-1.0}, "PIX", false, 1)` | `isAprovado=false; ultimoTotal=50.00` | `isAprovado=false; ultimoTotal=50.00` | ✅ passou | [revisado L187](evidencias/saida_testes_revisado.txt#L187) |
| CR03 | processar | parcelas PIX | instância nova | `({50.0}, "PIX", false, 3)` | `PIX aceita somente 1 parcela*` | `PIX aceita somente 1 parcela (informado: 3).` | ✅ passou | [revisado L193](evidencias/saida_testes_revisado.txt#L193) |
| CR04 | processar + calcularAcrescimo | limite máx. parcelas | instância nova | `({100.0}, "CREDITO", false, 12)` | `retorno=true; ultimoTotal=108.00` | `retorno=true; ultimoTotal=108.00` | ✅ passou | [revisado L199](evidencias/saida_testes_revisado.txt#L199) |
| CR05 | processar | acima do máx. parcelas | instância nova | `({100.0}, "CREDITO", false, 13)` | `Crédito aceita de 1 a 12 parcelas*` | `Crédito aceita de 1 a 12 parcelas (informado: 13).` | ✅ passou | [revisado L205](evidencias/saida_testes_revisado.txt#L205) |
| CR06 | processar | normalização do código | instância nova | `({50.0}, "  pix ", false, 1)` | `retorno=true; ultimoTotal=50.00` | `retorno=true; ultimoTotal=50.00` | ✅ passou | [revisado L211](evidencias/saida_testes_revisado.txt#L211) |
| CR07 | calcularAcrescimo | validação subtotal | instância nova | `(CREDITO, null, 1)` | `exceção IllegalArgumentException*` | `exceção IllegalArgumentException: Subtotal deve ser informado e não pode ser negativo.` | ✅ passou | [revisado L217](evidencias/saida_testes_revisado.txt#L217) |
| CR08 | processar | limite preço = 0 | instância nova | `({0.0, 10.0}, "PIX", false, 1)` | `retorno=true; ultimoTotal=10.00` | `retorno=true; ultimoTotal=10.00` | ✅ passou | [revisado L223](evidencias/saida_testes_revisado.txt#L223) |
| CR09 | processar | vários itens + VIP | instância nova | `({60.0, 50.5}, "PIX", true, 1)` | `retorno=true; ultimoTotal=99.45` | `retorno=true; ultimoTotal=99.45` | ✅ passou | [revisado L229](evidencias/saida_testes_revisado.txt#L229) |
| CR10 | processar / getMotivoRejeicao | motivo limpo após aprovação | instância que acabou de rejeitar null | `({50.0}, "PIX", false, 1)` | `retorno=true; motivo=null` | `retorno=true; motivo=null` | ✅ passou | [revisado L235](evidencias/saida_testes_revisado.txt#L235) |

### 7.3 Testes que comprovam as correções

| Defeito (achado) | Comprovação no original (falha) | Comprovação no revisado (passa) |
|---|---|---|
| `aprovado` herdado (E17) | CT18, CT20 devolvem `true` | CT18, CT20, CR02 |
| `catch` vazio (E18) | CT29: exceção some, retorno `false` | CT29: `IllegalStateException` propagada |
| Pedido vazio aprovado (E13) | CT10 | CT10 |
| Preço negativo / NaN / infinito (E11, E12) | CT12, CT15, CT16 | CT12, CT15, CT16 |
| Forma desconhecida / minúsculas (E03, E04, E24) | CT04, CT06, CT27, CT28 | CT04, CT06, CT27, CT28 |
| Parcelas e subtotal inválidos (E06, E07) | CT08, CT09 | CT08, CT09, CR03, CR05, CR07 |
| `double` para dinheiro (E09) | CT22 (`90.009`), CT26 (`0.30000000000000004`) | CT22 (`90.01`), CT26 (`0.30`) |
| NPE sem mensagem (E05) | CT07 (`NullPointerException`) | CT07 (`IllegalArgumentException` com mensagem) |

---

## 8. Correções implementadas e comparação antes/depois

A cópia intacta continua em `original/`. A versão corrigida está em [`revisado/ProcessadorPedidos.java`](revisado/ProcessadorPedidos.java) e [`revisado/FormaPagamento.java`](revisado/FormaPagamento.java), com Javadoc e comentários explicando cada decisão.

### Principais alterações e justificativas

1. **Sem `catch` vazio (E18, crítica).** O `try/catch` foi removido. As entradas inválidas agora são **validadas antes** do cálculo, e qualquer exceção inesperada (defeito de programação) se propaga em vez de sumir.
2. **Estado reiniciado a cada chamada (E17, crítica).** `aprovado = false` e `motivoRejeicao = null` no início de `processar`. Um pedido inválido nunca devolve a aprovação de um pedido anterior.
3. **Validação explícita com motivo (E04–E07, E10–E13).** Pedido nulo ou vazio, preço negativo, NaN ou infinito, forma desconhecida e parcelas fora da faixa são **rejeitados**: `processar` devolve `false` e `getMotivoRejeicao()` informa o motivo. `calcularAcrescimo`, que é uma API de cálculo, lança `IllegalArgumentException` com mensagem clara.
4. **Enum `FormaPagamento` (E03, E04, E24).** É uma lista fechada de valores aceitos. O texto recebido é normalizado (`trim` + maiúsculas), então `"credito"` paga 8% como deve. No `switch`, o `default` lança `IllegalStateException`: se alguém criar uma forma nova sem regra, o código falha alto em vez de cobrar zero.
5. **`BigDecimal` com arredondamento para centavos, HALF_UP (E09).** `BigDecimal.valueOf(double)` evita levar o erro binário (`0.1` vira `"0.1"`).
6. **Constantes nomeadas e Javadoc (E01, E02).** `TAXA_CREDITO_A_VISTA`, `TAXA_CREDITO_PARCELADO`, `LIMITE_DESCONTO_VIP`, `FATOR_DESCONTO_VIP`, `MAX_PARCELAS_CREDITO`.
7. **Condição morta removida (E16).** O `if (total >= 0)` foi substituído pela validação real feita antes do cálculo.
8. **Responsabilidades separadas (E20).** `validarPedido`, `validarParcelas` (regra única, usada pelos dois métodos) e `somarItens`. A assinatura de `processar` foi mantida para não quebrar chamadores.
9. **Semântica do estado documentada (E19).** `getUltimoTotal()` = total do último pedido **aprovado**; foram criados `isAprovado()` e `getMotivoRejeicao()`.
10. **`synchronized` nos métodos públicos (E21)**, porque a classe guarda estado e pode ser compartilhada.
11. **Regras de negócio preservadas:** taxas, limite VIP `> 100` (estritamente maior) e ordem desconto → acréscimo (E14, E15). Os testes de borda CT21, CT22 e CT24 fixam essas regras.

### Comparação

| Critério | Original | Revisado |
|---|---|---|
| **Segurança** | Taxa do crédito contornável com `"credito"` ou valor inexistente; nenhuma rejeição registrada | Lista fechada (enum) + rejeição explícita com motivo |
| **Confiabilidade** | Aprova pedido vazio, negativo ou infinito; aprovação herdada entre chamadas; erro de `double` | Rejeita entradas inválidas; estado reiniciado; `BigDecimal` com centavos |
| **Tratamento de erros** | `catch (RuntimeException)` vazio engole NPE e defeitos | Validação prévia; `IllegalArgumentException` com mensagem; exceções inesperadas propagadas |
| **Legibilidade** | Sem documentação; números mágicos; método com 5 responsabilidades | Javadoc; constantes; métodos auxiliares com nome claro |
| **Testabilidade** | Ramo da L37 inalcançável (cobertura máx. de arestas 94,7%) | Sem ramos mortos; 39/39 casos passam |
| **Resultado da bateria** | 14/30 passaram | 39/39 passaram |

### Mudança de complexidade ciclomática

Valores medidos pelo lizard ([`evidencias/complexidade_lizard.txt`](evidencias/complexidade_lizard.txt)) e conferidos pela contagem de decisões:

| Método | Original — grafo (seção 5) | Original — lizard | Revisado — lizard | Decisões no revisado |
|---|---|---|---|---|
| `calcularAcrescimo` | 4 | 4 | **8** | `pagamento == null`, `subtotal == null`, ou `signum < 0`, `erroParcelas != null`, `switch` (PIX, CREDITO, default = 2), ternário `parcelas > 1` |
| `processar` | 8 | 7 | **4** | `erro != null`, `vip`, `&& subtotal > limite` |
| `validarPedido` (novo) | — | — | 8 | nulo/vazio, laço, NaN/infinito/negativo, forma ausente |
| `validarParcelas` (novo) | — | — | 6 | regras PIX e CREDITO |
| `somarItens` (novo) | — | — | 2 | laço |
| `FormaPagamento.deCodigo` (novo) | — | — | 5 | nulo/vazio, laço, igualdade |

V(G) **não diminuiu no total**, e isso é esperado: cada decisão nova corresponde a uma **validação que faltava** no legado. O que mudou foi a distribuição. `processar` caiu de 8 para 4, perdeu o ramo morto e o `catch` genérico, e a lógica de validação foi para métodos pequenos, com uma responsabilidade cada e testáveis separadamente. `calcularAcrescimo` subiu de 4 para 8 porque agora valida os argumentos, já que é público e pode ser chamado direto. Como o próprio enunciado prevê, é possível melhorar o código sem reduzir V(G).

---

## 9. Limitações

- **Testes sem JUnit.** O ambiente onde a atividade foi preparada e executada não tinha acesso ao Maven Central, então os testes usam um mini-framework próprio (`testes/comum/Verificador.java`, só JDK), permitido pelo enunciado como "programa de testes repetível". Cada `v.caso(...)` corresponde a um `@Test` e pode ser migrado para JUnit 5 sem mudar a lógica.
- **Premissas de negócio na versão revisada**, a confirmar com o "cliente":
  - máximo de 12 parcelas no crédito;
  - PIX só com 1 parcela;
  - normalização de maiúsculas/espaços no código de pagamento;
  - pedido vazio rejeitado;
  - item com preço 0 aceito.

  Foram mantidas inalteradas as regras explícitas do original: taxas, limite VIP `> 100` e ordem desconto → acréscimo.
- **Concorrência:** os métodos foram tornados `synchronized`, mas não há teste de estresse multithread automatizado (ver estratégia na seção 6).
- **Exceções modeladas:** só os NPEs que podem realmente ocorrer (e1, e2). Outras `RuntimeException`s só aparecem via *stub* (CT29). `Error`s não são capturados pelo `catch` original.
- **Pacote padrão:** a versão revisada continua sem `package` para poder ser comparada lado a lado com o original e compilada pelo mesmo script (achado E23, não alterado).
- **API alterada:** `calcularAcrescimo` agora recebe `FormaPagamento`/`BigDecimal` e `getUltimoTotal()` devolve `BigDecimal`. Chamadores do legado precisariam de ajuste. A assinatura de `processar` foi preservada.

---

## 10. Conclusão e referências

### Conclusão

A análise de caixa branca mostrou que, apesar de pequeno (V(G) = 4 e 8), o `ProcessadorPedidos` legado tem **dois defeitos críticos que se combinam**. O `catch` vazio esconde exceções e o atributo `aprovado` nunca é reiniciado, então, depois do primeiro pedido aprovado, entradas nulas passam a ser **aprovadas**. Os testes CT18, CT20 e CT29 demonstram isso. A modelação do grafo revelou ainda um **caminho inviável** (CB6): a condição `total >= 0` é sempre verdadeira, o que impede 100% de cobertura de arestas sem *test double* e mostra que a única "validação" do método não valida nada. A bateria derivada dos caminhos básicos, junto com casos de borda e entradas inválidas, expôs 16 falhas no original. A versão revisada passou em todos os 39 casos, com validação explícita, `BigDecimal`, enum de formas de pagamento, estado reiniciado e nenhuma captura vazia. A complexidade total aumentou, mas foi redistribuída em métodos coesos, e a de `processar` caiu de 8 para 4.

### Referências

- McCABE, T. J. *A Complexity Measure*. IEEE Transactions on Software Engineering, SE-2, n. 4, p. 308–320, 1976.
- PRESSMAN, R. S.; MAXIM, B. R. *Engenharia de Software: uma abordagem profissional*. 9. ed. Porto Alegre: AMGH, 2021. Cap. "Teste de caixa-branca" (teste de caminho básico, grafos de fluxo, condições compostas).
- MYERS, G. J.; SANDLER, C.; BADGETT, T. *The Art of Software Testing*. 3. ed. Wiley, 2011.
- ORACLE. *Java SE Documentation*: `java.math.BigDecimal`, `java.math.RoundingMode`.
- OWASP. *Business Logic Vulnerability* / *Input Validation Cheat Sheet*.
- LIZARD: analisador de complexidade ciclomática — https://github.com/terryyin/lizard
- GRAPHVIZ (DOT): geração dos diagramas — https://graphviz.org
