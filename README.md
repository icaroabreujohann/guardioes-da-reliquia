# Guardiões da Relíquia

Trabalho final de Programação Orientada a Objetos (FURB). É um jogo de aventura tática por turnos, de um jogador contra o computador, feito em Java Swing.

**Dupla:** Ícaro Abreu Johann e Pedro Bernardes

## O jogo

O jogador informa o nome, escolhe uma classe de guardião e precisa vencer três encontros seguidos para recuperar a relíquia. A partida termina em **vitória** ao derrotar o terceiro inimigo ou em **derrota** quando a vida do guardião chega a zero.

### Classes do jogador

| Classe | Vida | Ataque | Defesa | Recurso | Habilidade |
|---|---|---|---|---|---|
| Guerreiro | 110 | 12 | 5 | Energia 30 (custo 10) | **Golpe Poderoso:** 2 × ataque, menos a defesa do alvo |
| Arqueiro | 100 | 15 | 3 | Flechas 6 (custo 2) | **Tiro Certeiro:** 1,5 × ataque, ignora a defesa do alvo |
| Mago | 90 | 8 | 2 | Mana 45 (custo 15) | **Bola de Fogo:** 35 de dano fixo, ignora a defesa do alvo |

### Inimigos

| Encontro | Inimigo | Vida | Ataque | Defesa | Comportamento |
|---|---|---|---|---|---|
| 1 | Goblin | 40 | 8 | 1 | Ataca normalmente |
| 2 | Orc | 75 | 15 | 4 | Usa um golpe forte a cada 3 turnos |
| 3 | Feiticeiro (chefe) | 110 | 18 | 3 | Se cura em 20 uma única vez quando fica abaixo de 40% da vida |

### Ações no turno

- **Atacar:** dano igual ao ataque, menos a defesa do alvo.
- **Defender:** o próximo dano recebido cai pela metade.
- **Habilidade:** usa a habilidade especial da classe, gastando recurso.
- **Poção:** recupera 40 de vida.

O atributo **defesa** é uma armadura fixa, descontada de todo golpe comum. A ação **Defender** é diferente: é uma escolha feita no turno. Habilidades que "ignoram defesa" ignoram só o atributo; a ação Defender continua valendo.

### Entre os encontros

- O jogador começa com **2 poções**, e o inventário continua entre os encontros.
- Vencer os encontros 1 e 2 dá **uma poção extra**.
- Entre os encontros dá para usar uma poção ou **descansar**, o que recupera toda a vida mas custa pontos.

### Pontuação

```
pontos = 100 × encontros vencidos
se vitória: + 200 + vida restante + max(0, 100 − turnos)
pontos = pontos − 50 × descansos
pontuação final = max(0, pontos)
```

Vida restante e rapidez só contam na vitória, para que morrer cedo não renda mais pontos. A pontuação nunca fica negativa.

## Funcionalidades

- Tela inicial com **Novo Jogo**, **Carregar** e **Ranking**
- Combate por turnos com sprites em pixel art e cenários por encontro
- **Salvar e carregar** a partida em arquivo de texto (o botão Carregar só fica ativo quando existe um salvamento)
- **Ranking** com nome, classe, pontuação, resultado, turnos e data
- Testes automatizados com JUnit 5

## Estrutura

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
├── persistencia              arquivos de salvamento e de ranking
└── ui                        telas e componentes Swing
src/main/resources            sprites, cenários e fontes
src/test/java                 testes JUnit
docs                          enunciado, diagrama de classes, Javadoc e to-do
```

O pacote `dominio` não conhece a interface nem os arquivos. A `ui` usa o domínio, e a `persistencia` salva e restaura objetos do domínio.

## Como executar

Requisitos: **JDK 27** e **Maven** (ou o IntelliJ, que já traz o Maven).

```bash
# rodar os testes
mvn test

# gerar o JAR executável
mvn package

# executar
java -jar target/GuardioesDaReliquia.jar
```

No IntelliJ, basta abrir a pasta do projeto e executar a `Main`.

Os arquivos de salvamento e de ranking ficam em uma pasta `GuardioesDaReliquia` dentro da pasta do usuário (por exemplo, `C:\Users\<usuário>\GuardioesDaReliquia`).

## Documentação

- [Enunciado do trabalho](docs/enunciado-trabalho.md)
- [Diagrama de classes](docs/diagrama-classes.mermaid) ([PNG](docs/diagrama-classes.png) · [SVG](docs/diagrama-classes.svg))
- Javadoc: abra `docs/javadoc/index.html` no navegador
- [To-do](docs/to-do.md)
