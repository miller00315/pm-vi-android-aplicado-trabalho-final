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

Os valores são guardados em **centavos**, evitando erros de arredondamento com números decimais. Quando a divisão não é exata, os centavos que sobram são distribuídos um a um entre as primeiras pessoas da lista — assim a soma do que cada um paga é **sempre igual** ao total da conta.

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
- **Lançamento de despesas** com campo de valor em reais (aceita `45`, `45,5` ou `45,50`), caixa **Despesa Compartilhada** e seletor **Quem Paga** — desabilitado quando a despesa é compartilhada.
- **Lista de despesas** com total acumulado e opção de remover lançamentos.
- **Rateio** em lista, com total da noite e valor de cada pessoa.
- **Novo rateio** com confirmação: limpa as pessoas e despesas da conta atual, mas mantém os nomes como sugestão para as próximas.
- **Dados persistidos** em SQLite: fechar o app não apaga a conta.
- **Visual temático de bar**: tema escuro com degradê roxo, luzes desfocadas ao fundo, destaques em neon (âmbar de chope, rosa e verde-água), avatares com iniciais e ícone próprio.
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
│ domain    Regras puras: cálculo do rateio e moeda (R$)   │
├──────────────────────────────────────────────────────────┤
│ data      Repositório + SQLiteOpenHelper (persistência)  │
├──────────────────────────────────────────────────────────┤
│ model     Classes de dados: Despesa, ValorPorPessoa      │
└──────────────────────────────────────────────────────────┘
```

- **Telas** apenas exibem o estado e repassam as ações do usuário.
- **ViewModels** guardam o estado de cada tela e acessam o banco fora da *thread* principal (`Dispatchers.IO`).
- **Regras de negócio** (`CalculadoraRateio`, `Moeda`) não dependem do Android e são testadas com testes unitários comuns.
- **Repositório** concentra todo o SQL, com consultas parametrizadas.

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

O projeto tem **45 testes automatizados**:

| Tipo | Classe | Qtd. | O que verifica |
|---|---|:---:|---|
| Unitário | `CalculadoraRateioTest` | 7 | Divisão igualitária, despesas individuais, sobra de centavos e casos-limite. |
| Unitário | `MoedaTest` | 4 | Conversão de texto para centavos e formatação em reais. |
| Unitário | `IniciaisTest` | 4 | Iniciais exibidas nos avatares. |
| Instrumentado | `RateioRepositoryTest` | 14 | Gravação e leitura no SQLite: duas tabelas de pessoas, sugestões, despesas, validações e persistência ao reabrir o banco. |
| Instrumentado | `RateioAppTest` | 10 | Fluxos completos de interface, incluindo o exemplo do enunciado, validações, remoção, novo rateio e recarga ao voltar à tela. |
| Instrumentado | `MainActivityCicloDeVidaTest` | 6 | Ciclo de vida da `MainActivity` real: sequência de callbacks, recriação (rotação) sem perder o que foi digitado, recarga ao voltar do segundo plano, dados preservados após destruir a Activity e botão voltar. |

```bash
# Testes unitários (não precisam de dispositivo)
./gradlew testDebugUnitTest

# Testes instrumentados (precisam de um celular ou emulador conectado)
./gradlew connectedDebugAndroidTest
```

`RateioRepositoryTest` e `RateioAppTest` usam um banco **em memória**. `MainActivityCicloDeVidaTest` abre o app de verdade, com o banco do próprio aplicativo, e limpa o rateio antes e depois de cada teste. Os relatórios ficam em `app/build/reports/`.

## Estrutura do projeto

```
app/src/
├── main/java/com/miller/rateioconta/
│   ├── MainActivity.kt            # Activity única + registro do ciclo de vida
│   ├── RateioApplication.kt       # Cria o repositório compartilhado
│   ├── data/
│   │   ├── RateioDatabaseHelper.kt  # Criação das tabelas SQLite
│   │   └── RateioRepository.kt      # Consultas e gravações
│   ├── domain/
│   │   ├── CalculadoraRateio.kt     # Regra do rateio
│   │   └── Moeda.kt                 # Conversão e formatação em R$
│   ├── model/                       # Despesa, ValorPorPessoa
│   └── ui/
│       ├── RateioApp.kt             # Navegação e barra superior
│       ├── componentes/Festa.kt     # Componentes visuais do tema
│       ├── theme/Theme.kt           # Cores, tipografia e formas
│       ├── menu/                    # Menu principal
│       ├── cadastro/                # Cadastro de pessoas
│       ├── despesa/                 # Lançamento de despesas
│       └── rateio/                  # Resultado do rateio
├── test/                          # Testes unitários
└── androidTest/                   # Testes instrumentados (SQLite, interface e ciclo de vida)
```

## Autor

**Miller César de Oliveira**

Desenvolvido para a disciplina de Android Aplicado (2026).
