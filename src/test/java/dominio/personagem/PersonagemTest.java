package dominio.personagem;

import dominio.personagem.guardiao.Arqueiro;
import dominio.personagem.guardiao.Guardiao;
import dominio.personagem.guardiao.Guerreiro;
import dominio.personagem.guardiao.Mago;
import dominio.personagem.inimigo.Goblin;
import dominio.personagem.inimigo.Inimigo;
import dominio.personagem.inimigo.Orc;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonagemTest {

    @Test
    @DisplayName("2 (positivo) ataque desconta a defesa do alvo e atualiza a vida")
    void ataqueDescontaDefesaEAtualizaVida() {
        Guerreiro guerreiro = new Guerreiro("Ana");
        Goblin goblin = new Goblin();

        int dano = guerreiro.atacar(goblin);

        assertEquals(11, dano); // ataque 12 menos a defesa 1 do Goblin
        assertEquals(29, goblin.getVida());
        assertEquals(110, guerreiro.getVida());
    }

    @Test
    @DisplayName("3 (positivo) defesa reduz pela metade só o próximo dano e depois expira")
    void defesaReduzProximoDanoEExpira() {
        Guerreiro guerreiro = new Guerreiro("Ana");
        Orc orc = new Orc();
        guerreiro.defender();

        int primeiroDano = orc.atacar(guerreiro);
        boolean defendendoDepoisDoGolpe = guerreiro.isDefendendo();
        int segundoDano = orc.atacar(guerreiro);

        assertEquals(5, primeiroDano); // (15 - 5) / 2
        assertFalse(defendendoDepoisDoGolpe);
        assertEquals(10, segundoDano); // sem a defesa o mesmo golpe tira o dobro
        assertEquals(95, guerreiro.getVida());
    }

    @Test
    @DisplayName("4 (positivo) habilidade pela referência Guardiao usa a regra de cada classe e gasta o recurso")
    void habilidadePelaReferenciaAbstrataUsaRegraDaSubclasse() {
        Guardiao[] guardioes = {new Guerreiro("Ana"), new Arqueiro("Bia"), new Mago("Caio")};
        int[] vidaEsperadaDoOrc = {55, 53, 40}; // Golpe Poderoso 24 - 4, Tiro Certeiro 22 e Bola de Fogo 35, os dois últimos ignorando a defesa
        int[] recursoEsperado = {20, 4, 30};

        for (int i = 0; i < guardioes.length; i++) {
            Inimigo orc = new Orc();

            guardioes[i].usarHabilidade(orc); // a mesma chamada, sem saber a classe concreta

            assertEquals(vidaEsperadaDoOrc[i], orc.getVida());
            assertEquals(recursoEsperado[i], guardioes[i].getRecurso());
        }
    }

    @Test
    @DisplayName("6 (negativo) construtor recusa nome vazio ou nulo")
    void construtorRecusaNomeInvalido() {
        String nomeEmBranco = "   ";

        assertThrows(IllegalArgumentException.class, () -> new Guerreiro(nomeEmBranco));
        assertThrows(IllegalArgumentException.class, () -> new Mago(null));
    }
}
