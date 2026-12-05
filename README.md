# Guardiões da Relíquia

Trabalho final de Programação Orientada a Objetos (FURB). É um jogo de aventura tática por turnos, de um jogador contra o computador, feito em Java Swing.

**Dupla:** Ícaro Abreu Johann e Pedro Bernardes

## Sumário

- [O jogo](#o-jogo)
- [Regras e fórmulas](#regras-e-fórmulas)
- [Controles da interface](#controles-da-interface)
- [Arquivos do jogo](#arquivos-do-jogo)
- [Decisões de modelagem](#decisões-de-modelagem)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Como executar, testar e gerar](#como-executar-testar-e-gerar)
- [Documentação](#documentação)

## O jogo

O jogador informa o nome, escolhe uma classe de guardião e precisa vencer três encontros seguidos para recuperar a relíquia. A partida termina em **vitória** ao derrotar o inimigo do terceiro encontro ou em **derrota** quando a vida do guardião chega a zero. No fim, o jogo mostra o resultado, a quantidade de turnos e a pontuação, e registra a partida no ranking.

## Regras e fórmulas

### Classes do jogador

| Classe | Vida | Ataque | Defesa | Recurso | Habilidade |
|---|---|---|---|---|---|
| Guerreiro | 110 | 12 | 5 | Energia 30 (custo 10) | **Golpe Poderoso:** 2 × ataque, menos a defesa do alvo |
| Arqueiro | 100 | 15 | 3 | Flechas 6 (custo 2) | **Tiro Certeiro:** 1,5 × ataque, ignora a defesa do alvo |
| Mago | 90 | 8 | 2 | Mana 45 (custo 15) | **Bola de Fogo:** 35 de dano fixo, ignora a defesa do alvo |

O recurso volta ao máximo no início de cada encontro. A habilidade é recusada quando o recurso não cobre o custo.

### Inimigos (dificuldade crescente)

| Encontro | Inimigo | Vida | Ataque | Defesa | Comportamento |
|---|---|---|---|---|---|
| 1 | Goblin | 40 | 8 | 1 | Sempre ataca normalmente |
| 2 | Orc | 75 | 15 | 4 | A cada 3 turnos usa o **Golpe Forte**: 1,5 × ataque, menos a defesa do alvo |
| 3 | Feiticeiro (chefe) | 110 | 18 | 3 | Uma única vez, quando a vida fica abaixo de 40%, usa o turno para se curar em 20 |

### Rodada de combate

Cada rodada tem uma ação do jogador e, se o inimigo continuar vivo, a ação automática do inimigo. Uma ação inválida é recusada com uma mensagem, não altera nada e não consome o turno.

| Ação | Efeito |
|---|---|
| Atacar | Golpe comum contra o inimigo |
| Defender | O próximo dano recebido cai pela metade; a defesa expira ao receber esse dano |
| Habilidade | Usa a habilidade da classe e gasta recurso |
| Poção | Recupera até 40 de vida e gasta uma poção (recusada sem poção ou com a vida cheia) |

### Cálculo de dano

```
golpe comum:            dano = ataque do atacante − defesa do alvo
habilidade que ignora:  dano = valor da habilidade (sem descontar a defesa)
se o alvo defendeu:     dano = dano / 2   (divisão inteira; a defesa expira)
dano final:             no mínimo 1 e no máximo a vida atual do alvo
```

O atributo **defesa** é uma armadura fixa, descontada de todo golpe comum. A ação **Defender** é outra coisa: uma escolha feita no turno. Habilidades que "ignoram defesa" ignoram só o atributo; a ação Defender continua valendo.

A vida fica sempre entre 0 e o máximo, a cura nunca passa do máximo, e um personagem derrotado não pode agir.

### Entre os encontros

- O jogador começa com **2 poções**, e o inventário continua entre os encontros.
- Vencer os encontros 1 e 2 dá **uma poção extra**.
- A vida **não** é recuperada sozinha entre os encontros. O jogador pode:
  - **usar poção**: recupera até 40 de vida, sem custo de pontos;
  - **descansar**: recupera toda a vida, mas tira 50 pontos da pontuação final;
  - **avançar** para o próximo encontro.

### Pontuação

```
pontos = 100 × encontros vencidos
se vitória: pontos += 200 + vida restante + max(0, 100 − turnos)
pontos −= 50 × descansos
pontuação final = max(0, pontos)
```

Vida restante e rapidez só contam na vitória; senão, morrer cedo daria mais pontos. A pontuação nunca fica negativa.

### Ranking

O ranking guarda nome, classe, pontuação, resultado, turnos e data. A ordem é por **pontuação decrescente**. No **empate**, fica na frente quem venceu em **menos turnos**.

## Controles da interface

**Tela inicial**

| Botão | O que faz |
|---|---|
| Cartões das classes | Clique para escolher Guerreiro, Arqueiro ou Mago |
| Novo Jogo | Começa uma partida com o nome digitado e a classe escolhida |
| Carregar | Continua a partida salva; só fica habilitado quando existe um salvamento na pasta de dados |
| Ranking | Abre a tabela do ranking |
| Pasta de dados | Escolhe a pasta onde ficam o salvamento e o ranking |

**Tela de combate**

| Momento | Botões |
|---|---|
| Em combate | **Atacar**, **Defender**, **habilidade** (o botão mostra o nome da habilidade da classe) e **Poção** |
| Entre encontros | **Usar poção**, **Descansar** e **Próximo encontro** |
| Fim da partida | Painel com o resultado, os turnos e a pontuação, e o botão para voltar ao menu |
| Sempre, na barra de cima | **Salvar** e **Menu** (durante a partida, o Menu pede confirmação, porque o que não foi salvo se perde) |

A tela mostra o nome e a classe do jogador, a vida e o recurso, o inimigo e a vida dele, o encontro e o turno, as poções e o histórico das ações.

Os botões são habilitados conforme o estado: a habilidade fica desabilitada sem recurso, a poção e o descanso ficam desabilitados com a vida cheia ou sem poção, e o Salvar fica desabilitado depois do fim da partida. Toda ação recusada pelo domínio aparece numa mensagem.

O jogo avança só pelos eventos dos botões, sem threads, temporizadores ou laços de espera.

## Arquivos do jogo

### Pasta de dados

A pasta padrão é `GuardioesDaReliquia` dentro da pasta do usuário (por exemplo, `C:\Users\<usuário>\GuardioesDaReliquia`). Ela pode ser trocada pelo botão **Pasta de dados** na tela inicial. Os caminhos são montados com `Path.resolve`, então pastas com espaços e acentos funcionam normalmente.

| Arquivo | Conteúdo |
|---|---|
| `partida.sav` | Partida em andamento |
| `ranking.txt` | Ranking de todas as partidas encerradas |

Os dois são texto em UTF-8, e a primeira linha identifica o tipo e a **versão** do formato.

### Salvamento (`partida.sav`)

```
GUARDIOES-PARTIDA;1
nome=Ícaro
classe=MAGO
vida=72
defendendo=false
recurso=30
pocoes=3
encontro=2
turnoEncontro=4
turnoTotal=9
descansos=0
entreEncontros=false
inimigo=ORC
vidaInimigo=41
estadoEspecialInimigo=4
```

Cada linha é um campo `chave=valor`. O `estadoEspecialInimigo` guarda o que cada inimigo precisa para continuar igual: no Orc, quantos turnos ele já agiu (para o Golpe Forte sair no turno certo); no Feiticeiro, se ele já se curou (0 ou 1); no Goblin, sempre 0.

O salvamento guarda tudo o que é preciso para continuar no mesmo ponto, inclusive o recurso atual (carregar não devolve recurso cheio). O salvamento só é possível entre rodadas completas. Quando a partida termina, ele é apagado, para não ser possível carregar e refazer o final.

### Ranking (`ranking.txt`)

```
GUARDIOES-RANKING;1
Ícaro;MAGO;638;VITORIA;34;2026-12-05T14:30:12
```

Cada linha é `nome;classe;pontuação;resultado;turnos;data`. Por isso o nome do jogador não pode ter `;`.

### Robustez

- **Arquivo inexistente:** o carregamento avisa que não há partida salva; o ranking começa vazio.
- **Formato inválido:** cabeçalho ou versão diferente, linha fora do formato e campo faltando ou repetido são recusados com uma mensagem que diz o problema.
- **Dados inconsistentes:** são recusados valores fora dos limites, um inimigo que não é o do encontro, poções a mais do que é possível ganhar e um inimigo vivo entre os encontros.
- **Partida atual preservada:** o carregamento monta uma partida nova do zero e só troca a atual se tudo der certo. Um arquivo ruim nunca altera a partida em uso.
- **Falha de gravação:** o arquivo é gravado primeiro em `partida.sav.tmp` (ou `ranking.txt.tmp`) e só depois substitui o arquivo final. Se a gravação falhar no meio, o salvamento anterior continua intacto.
- **Erros de arquivo:** viram `PersistenciaException`, que a interface mostra ao usuário sem fechar o jogo.

Há um salvamento de exemplo em [`exemplos/partida.sav`](exemplos/partida.sav). Para usá-lo, escolha a pasta `exemplos` pelo botão **Pasta de dados** e clique em **Carregar**.

## Decisões de modelagem

- **Herança e abstração.** `Personagem` é a classe abstrata com o que é comum a todos: vida, ataque, defesa e as regras de dano e cura. `Guardiao` e `Inimigo` também são abstratas e acrescentam o que é próprio de cada lado. As classes concretas (`Guerreiro`, `Arqueiro`, `Mago`, `Goblin`, `Orc`, `Feiticeiro`) só definem os atributos e o comportamento específico.
- **Polimorfismo.** `Guardiao.usarHabilidade` faz as validações e chama `aplicarHabilidade`, que cada classe sobrescreve. `Inimigo.agir` chama `executarAcao`, que cada inimigo sobrescreve. A `Partida` só conhece os tipos abstratos e nunca pergunta qual é a classe concreta.
- **Composição.** A `Partida` é composta pelo jogador, pelo inimigo atual e pelo `Inventario`. O `Ranking` é composto pelos `RegistroRanking`.
- **Fábrica.** A `FabricaPersonagens` cria os personagens a partir do tipo e define qual inimigo aparece em cada encontro, para o resto do programa não depender das classes concretas.
- **Exceções.** `AcaoInvalidaException` (não verificada) representa uma ação proibida pelas regras. `PersistenciaException` (verificada) representa falhas de arquivo, e o compilador obriga a interface a tratá-las. `IllegalArgumentException` é usada para dados inválidos em construtores e na restauração de um salvamento. Toda operação valida antes de alterar o estado.
- **Separação em camadas.** O `dominio` não conhece o Swing nem os arquivos, e por isso pode ser testado sozinho. A `ui` só chama métodos do domínio e redesenha a tela. A `persistencia` converte os objetos do domínio para texto e de volta.

O diagrama completo está em [`docs/diagrama-classes.mmd`](docs/diagrama-classes.mmd) ([imagem](docs/diagrama-classes.png)).

## Estrutura do projeto

```
src/main/java
├── Main.java                 ponto de entrada (abre a JanelaPrincipal)
├── dominio                   regras do jogo, sem dependência da interface
│   ├── personagem            Personagem, FabricaPersonagens
│   │   ├── guardiao          Guardiao, Guerreiro, Arqueiro, Mago, TipoGuardiao
│   │   └── inimigo           Inimigo, Goblin, Orc, Feiticeiro, TipoInimigo
│   ├── partida               Partida, CalculadoraPontuacao, TipoAcao, ResultadoPartida
│   ├── item                  Inventario
│   └── ranking               Ranking, RegistroRanking
├── persistencia              ConfiguracaoDados, RepositorioPartida, RepositorioRanking, ArquivoTexto
└── ui                        telas e componentes Swing
src/main/resources            sprites, cenários e fontes (vão dentro do .jar)
src/test/java                 testes JUnit 5
docs                          enunciado, diagrama de classes, Javadoc e to-do
exemplos                      salvamento de exemplo
```

## Como executar, testar e gerar

**Requisitos:** JDK 27 e Maven. O IntelliJ já traz os dois: os comandos `mvn` abaixo também podem ser rodados pela aba **Maven → Lifecycle**.

**Executar o jogo:**
```bash
java -jar GuardioesDaReliquia.jar
```
No IntelliJ, basta executar a `Main`.

**Rodar os testes:**
```bash
mvn test
```
Os testes não abrem a interface, e os testes de arquivo usam diretórios temporários, então não mexem nos dados reais do jogo.

**Gerar o `.jar` de novo:**
```bash
mvn package
```
O arquivo é gerado em `target/GuardioesDaReliquia.jar`, com a classe principal configurada no `pom.xml`.

**Gerar o Javadoc de novo:** no IntelliJ, use *Tools → Generate JavaDoc*, com escopo no projeto inteiro e saída em `docs/javadoc`. Pelo terminal:
```bash
javadoc -d docs/javadoc -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -sourcepath src/main/java -subpackages dominio:persistencia:ui
```
O ponto de entrada da documentação é `docs/javadoc/index.html`.

## Documentação

- [Enunciado do trabalho](docs/enunciado-trabalho.md)
- [Diagrama de classes](docs/diagrama-classes.mmd) ([imagem](docs/diagrama-classes.png))
- Javadoc: abra `docs/javadoc/index.html` no navegador
- [To-do](docs/to-do.md)
