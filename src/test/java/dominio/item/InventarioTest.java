package dominio.item;

import dominio.personagem.guardiao.Guerreiro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventarioTest {

    @Test
    @DisplayName("extra (limite) poção perto da vida máxima cura só até o limite")
    void pocaoNaoPassaDaVidaMaxima() {
        Guerreiro guerreiro = new Guerreiro("Ana");
        guerreiro.restaurarEstado(100, false);
        Inventario inventario = new Inventario();

        int curado = inventario.usarPocao(guerreiro);

        assertEquals(10, curado); // a poção cura 40, mas só faltavam 10
        assertEquals(110, guerreiro.getVida());
        assertEquals(1, inventario.getPocoes());
    }
}
