# 🍻 Rateio da Conta

> **Brindou junto? Divide justo.**

Aplicativo Android nativo para dividir a conta de uma refeição em grupo — no bar, na pizzaria ou naquele churrasco de fim de ano. As despesas comuns (jantar, rodada de chope, petiscos) são rateadas entre todos, e as despesas individuais (aquela caipirinha que só um pediu) ficam apenas com quem consumiu.

Projeto desenvolvido por **Miller César de Oliveira** para a avaliação de **Android Aplicado — Ciclo de Vida, SQLite e Listas**.

<p align="center">
  <img src="docs/telas/menu.png" width="200" alt="Menu principal" />
  <img src="docs/telas/cadastro.png" width="200" alt="Cadastro de pessoas" />
  <img src="docs/telas/despesas.png" width="200" alt="Lançamento de despesas" />
  <img src="docs/telas/rateio.png" width="200" alt="Rateio da conta" />
</p>

---

## Sumário

- [Como funciona](#como-funciona)
- [Exemplo prático](#exemplo-prático)
- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Banco de dados](#banco-de-dados)
- [Ciclo de vida](#ciclo-de-vida)
- [Idiomas e moeda](#idiomas-e-moeda)
- [Como executar](#como-executar)
- [Testes](#testes)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Autor](#autor)

---

## Como funciona

O uso segue o caminho natural de uma noite no bar, em três passos a partir do menu principal:

| Passo | Tela | O que fazer |
|:---:|---|---|
| 1️⃣ | **Cadastro de Pessoas** | Informe quem está na mesa. Nomes de noites anteriores aparecem como sugestão enquanto você digita. |
| 2️⃣ | **Lançar Despesas** | Digite o valor e marque **Despesa Compartilhada** se for de todos. Se não for, escolha em **Quem Paga** a pessoa que consumiu. |
| 3️⃣ | **Ratear Conta** | Veja o total da noite e quanto cada um deve pagar. Ao final, toque em **Novo rateio** para começar outra conta. |

### A regra do rateio

```
valor de cada pessoa = (soma das despesas compartilhadas ÷ número de pessoas)
                     + (soma das despesas específicas daquela pessoa)
```

Os valores são guardados em **centavos inteiros**, sem nenhuma conta com números decimais aproximados (`Double`/`Float`), então não há erros de arredondamento. Quando a divisão não é exata, os centavos que sobram são distribuídos um a um entre as primeiras pessoas da lista — assim a soma do que cada um paga é **sempre igual** ao total da conta.

## Exemplo prático

Jantar para três pessoas, com uma bebida compartilhada e uma bebida individual:

| Despesa | Valor | Tipo |
|---|---:|---|
| Jantar | R$ 45,00 | Compartilhada |
| Bebida para a mesa | R$ 15,00 | Compartilhada |
| Bebida do José Pereira | R$ 10,00 | Só de José Pereira |

Resultado:

| Pessoa | Parte compartilhada | Consumo individual | **Total** |
|---|---:|---:|---:|
| Maria da Silva | R$ 20,00 | — | **R$ 20,00** |
| José Pereira | R$ 20,00 | R$ 10,00 | **R$ 30,00** |
| Pedro Lima | R$ 20,00 | — | **R$ 20,00** |
| | | **Total da noite** | **R$ 70,00** |

Esse mesmo cenário é reproduzido de ponta a ponta por um teste automatizado de interface (`fluxoCompleto_exemploDoEnunciado`).

## Funcionalidades

- **Menu principal** com acesso às três etapas.
- **Cadastro de pessoas** com sugestões automáticas (autocompletar) a partir de todas as pessoas já cadastradas, sem diferenciar maiúsculas de minúsculas.
- **Validações amigáveis**: nome vazio, pessoa repetida no rateio, valor zerado ou inválido e despesa individual sem pagante.
- **Lançamento de despesas** com campo de valor na moeda do país (aceita `45`, `45,5` ou `45,50` no Brasil e `45.50` nos EUA), caixa **Despesa Compartilhada** e seletor **Quem Paga** — desabilitado quando a despesa é compartilhada.
- **Lista de despesas** com total acumulado e opção de remover lançamentos.
- **Rateio** em lista, com total da noite e valor de cada pessoa.
- **Novo rateio** com confirmação: limpa as pessoas e despesas da conta atual, mas mantém os nomes como sugestão para as próximas.
- **Dados persistidos** em SQLite: fechar o app não apaga a conta.
- **Visual temático de bar**: tema escuro com degradê roxo, luzes desfocadas ao fundo, destaques em neon (âmbar de chope, rosa e verde-água), avatares com iniciais e ícone próprio.
- **Três idiomas** — português do Brasil, inglês e espanhol — com a moeda e a pontuação do país do aparelho.
- **Layout adaptado a tablets**, com o conteúdo centralizado.

## Tecnologias

| Item | Versão / detalhe |
|---|---|
| Linguagem | Kotlin 2.2 |
| Interface | Jetpack Compose + Material 3 |
| Navegação | Navigation Compose |
| Estado | ViewModel + `StateFlow` + Coroutines |
| Persistência | SQLite nativo (`SQLiteOpenHelper`) |
| Ciclo de vida | Lifecycle 2.10 (`LifecycleEventEffect`, `collectAsStateWithLifecycle`) |
| Build | Gradle 9.6 + Android Gradle Plugin 9.5 (Kotlin DSL e *version catalog*) |
| Android | `minSdk` 26 (Android 8.0) · `targetSdk` 37 |
| Testes | JUnit 4, AndroidX Test e Compose UI Test |

## Arquitetura

O projeto separa responsabilidades em camadas simples, cada uma com um papel claro:

```
┌──────────────────────────────────────────────────────────┐
│ ui        Telas Compose + ViewModels (estado da tela)    │
├──────────────────────────────────────────────────────────┤
│ domain    Regras puras: cálculo do rateio e moeda        │
├──────────────────────────────────────────────────────────┤
│ data      Interface do repositório + implementação SQLite│
├──────────────────────────────────────────────────────────┤
│ model     Classes de dados: Despesa, ValorPorPessoa      │
└──────────────────────────────────────────────────────────┘
```

O projeto segue o padrão **MVVM** (Model–View–ViewModel):

| Camada | Arquivos | Responsabilidade |
|---|---|---|
| **View** | `*Screen.kt` | Telas Compose: só exibem o estado e repassam as ações do usuário. Não acessam o banco nem fazem contas. |
| **ViewModel** | `*ViewModel.kt` | Guardam o estado de cada tela (`*UiState`), validam as entradas e chamam o repositório fora da *thread* principal. Expõem o estado como `StateFlow` somente leitura. |
| **Model** | `data/`, `domain/`, `model/` | Persistência e regras de negócio, sem nenhuma dependência das telas. |

- Os ViewModels dependem da **interface** `RateioRepository`, e não do SQLite. O app usa `RateioRepositorySQLite`; os testes usam uma implementação em memória, o que permite testar os ViewModels sem celular.
- As **regras de negócio** (`CalculadoraRateio`, `Moeda`) não dependem do Android e são testadas com testes unitários comuns.
- O **repositório SQLite** concentra todo o SQL, com consultas parametrizadas.
- Estado puramente visual (menu de sugestões aberto, diálogo de confirmação) fica na própria tela, como recomenda a documentação do Android.

## Banco de dados

Banco `rateio.db`, com três tabelas:

| Tabela | Finalidade | Colunas |
|---|---|---|
| `todasAsPessoas` | Histórico de todos os nomes já cadastrados — alimenta as sugestões. | `_id`, `nome` (único, sem diferenciar maiúsculas) |
| `pessoaParaRatear` | Pessoas que participam do rateio atual. | `_id`, `nome` (único, sem diferenciar maiúsculas) |
| `despesas` | Despesas lançadas na conta atual. | `_id`, `valor_centavos` (> 0), `compartilhada`, `pessoa` |

A tabela `despesas` tem uma restrição que garante que toda despesa individual tenha um pagante: `compartilhada = 1 OR pessoa IS NOT NULL`.

## Ciclo de vida

- A `MainActivity` registra cada etapa do ciclo de vida (`onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onRestart`, `onDestroy`) no Logcat, com a tag **`CicloDeVida`**:

  ```bash
  adb logcat -s CicloDeVida
  ```

- Cada tela **recarrega os dados do SQLite ao voltar para o estado `RESUMED`** — por exemplo, ao retornar ao app ou ao navegar de volta para uma tela.
- Os **ViewModels preservam o estado** em mudanças de configuração, como a rotação da tela, sem perder o que estava sendo digitado.
- O estado é coletado com `collectAsStateWithLifecycle`, que pausa a coleta quando o app sai de cena.
- Todo esse comportamento é verificado por `MainActivityCicloDeVidaTest`, que controla a Activity com `ActivityScenario` (criar, recriar, mandar para segundo plano, retomar e destruir).

## Idiomas e moeda

O app acompanha o idioma do celular — ou o idioma escolhido só para ele em **Configurações › Apps › Rateio da Conta › Idioma** (Android 13+).

| Idioma | Nome do app | Moeda e formato |
|---|---|---|
| Português do Brasil (padrão) | Rateio da Conta | R$ 1.234,56 |
| Inglês | Split the Tab | $1,234.56 (EUA) |
| Espanhol | Cuenta Compartida | 1.234,56 € (Espanha) |

- A **moeda segue o país** do aparelho (real no Brasil, dólar nos EUA, euro na Espanha). Quando o idioma não indica o país, o app usa o real.
- O **valor digitado segue a pontuação do país**: `1.234,56` no Brasil e na Espanha, `1,234.56` nos EUA. Como há teclados numéricos com só um dos separadores, `45.50` e `45,50` funcionam em qualquer idioma.
- **Sem arredondamento escondido:** valores com mais de duas casas decimais (ex.: `10,555`) são recusados com aviso, em vez de arredondados. A formatação usa `RoundingMode.UNNECESSARY`, então um centavo nunca é ganho nem perdido ao exibir.
- Todos os textos ficam em `res/values*/strings.xml`, com plurais (`3 pessoas na mesa`, `3 people at the table`) e marcadores de formatação (`%1$s`). Nenhum texto de tela está escrito no código — um teste automatizado garante isso.

## Como executar

### Pré-requisitos

- [Android Studio](https://developer.android.com/studio) atualizado (com JDK 17 ou superior embutido).
- Android SDK com a plataforma **API 37**.
- Um celular Android 8.0+ com **depuração USB** ativada, ou um emulador.

### Pelo Android Studio

1. Clone o repositório:
   ```bash
   git clone <url-do-repositorio>
   ```
2. Abra a pasta `RateioConta` no Android Studio (**File › Open**).
3. Aguarde a sincronização do Gradle.
4. Selecione o dispositivo e clique em **Run ▶**.

### Pela linha de comando

```bash
# Gerar o APK de depuração
./gradlew assembleDebug

# Instalar no dispositivo conectado
./gradlew installDebug
```

O APK gerado fica em `app/build/outputs/apk/debug/app-debug.apk`.

## Testes

O projeto tem **87 testes automatizados**:

| Tipo | Classe | Qtd. | O que verifica |
|---|---|:---:|---|
| Unitário | `CalculadoraRateioTest` | 9 | Divisão igualitária, despesas individuais, sobra de centavos e 1.000 contas aleatórias conferindo que a soma das partes é sempre igual ao total. |
| Unitário | `MoedaTest` | 13 | Moeda e pontuação do Brasil, EUA e Espanha, digitação em cada formato, recusa de mais de duas casas e formatação sem arredondamento. |
| Unitário | `CadastroViewModelTest` | 7 | Cadastro, nome repetido ou vazio, sugestões e mensagens. |
| Unitário | `DespesaViewModelTest` | 11 | Despesa compartilhada e individual, pagante, validações, total, remoção e valor no formato do país. |
| Unitário | `RateioViewModelTest` | 3 | Valores por pessoa, total e novo rateio. |
| Unitário | `TraducoesTest` | 7 | Mesmas chaves, marcadores e plurais nos três idiomas, configuração de idiomas e nenhum texto fixo nas telas. |
| Unitário | `IniciaisTest` | 4 | Iniciais exibidas nos avatares. |
| Instrumentado | `RateioRepositoryTest` | 14 | Gravação e leitura no SQLite: duas tabelas de pessoas, sugestões, despesas, validações e persistência ao reabrir o banco. |
| Instrumentado | `RateioAppTest` | 10 | Fluxos completos de interface, incluindo o exemplo do enunciado, validações, remoção, novo rateio e recarga ao voltar à tela. |
| Instrumentado | `InternacionalizacaoTest` | 3 | Abre o app em português, inglês e espanhol: textos traduzidos, moeda local, valor digitado no formato do país e centavos distribuídos sem perda (333,34 + 333,33 + 333,33). |
| Instrumentado | `MainActivityCicloDeVidaTest` | 6 | Ciclo de vida da `MainActivity` real: sequência de callbacks, recriação (rotação) sem perder o que foi digitado, recarga ao voltar do segundo plano, dados preservados após destruir a Activity e botão voltar. |

```bash
# Testes unitários (não precisam de dispositivo)
./gradlew testDebugUnitTest

# Testes instrumentados (precisam de um celular ou emulador conectado)
./gradlew connectedDebugAndroidTest
```

`RateioRepositoryTest` e `RateioAppTest` usam um banco **em memória**. `MainActivityCicloDeVidaTest` e `InternacionalizacaoTest` abrem o app de verdade, com o banco do próprio aplicativo, e limpa o rateio antes e depois de cada teste. Os relatórios ficam em `app/build/reports/`.

## Estrutura do projeto

```
app/src/
├── main/java/com/miller/rateioconta/
│   ├── MainActivity.kt            # Activity única + registro do ciclo de vida
│   ├── RateioApplication.kt       # Cria o repositório compartilhado
│   ├── data/
│   │   ├── RateioDatabaseHelper.kt  # Criação das tabelas SQLite
│   │   ├── RateioRepository.kt      # Interface usada pelos ViewModels
│   │   └── RateioRepositorySQLite.kt  # Consultas e gravações no SQLite
│   ├── domain/
│   │   ├── CalculadoraRateio.kt     # Regra do rateio
│   │   └── Moeda.kt                 # Moeda e pontuação do país, sem arredondamento
│   ├── model/                       # Despesa, ValorPorPessoa
│   └── ui/
│       ├── RateioApp.kt             # Navegação e barra superior
│       ├── Formatacao.kt            # Valores no idioma e país em uso
│       ├── componentes/Festa.kt     # Componentes visuais do tema
│       ├── theme/Theme.kt           # Cores, tipografia e formas
│       ├── menu/                    # Menu principal
│       ├── cadastro/                # Cadastro de pessoas
│       ├── despesa/                 # Lançamento de despesas
│       └── rateio/                  # Resultado do rateio
├── main/res/values*/              # Textos em português (padrão), inglês e espanhol
├── test/                          # Testes unitários (regras, ViewModels e traduções)
└── androidTest/                   # Testes instrumentados (SQLite, interface e ciclo de vida)
```

## Autor

**Miller César de Oliveira**

Desenvolvido para a disciplina de Android Aplicado (2026).
