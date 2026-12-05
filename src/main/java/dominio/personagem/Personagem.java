package dominio.personagem;

import dominio.AcaoInvalidaException;

/**
 * Base de todos os personagens do jogo, tanto os guardiões quanto os inimigos.
 * <p>
 * Guarda os atributos comuns (nome, vida, ataque e defesa) e concentra as regras de dano e cura,
 * para que todas as subclasses sigam a mesma conta:</p>
 * <ul>
 *   <li>golpe comum: {@code dano = ataque do atacante - defesa do alvo};</li>
 *   <li>se o alvo estiver defendendo, o dano cai pela metade e a defesa ativa expira;</li>
 *   <li>todo golpe causa no mínimo 1 de dano;</li>
 *   <li>a vida fica sempre entre 0 e a vida máxima.</li>
 * </ul>
 */
public abstract class Personagem {
    private final String nome;
    private final int vidaMaxima;
    private int vida;
    private final int ataque;
    private final int defesa;
    private boolean defendendo;

    /**
     * Cria um personagem com a vida cheia e sem defesa ativa.
     *
     * @param nome nome exibido do personagem; não pode ser nulo nem vazio
     * @param vidaMaxima vida inicial e máxima
     * @param ataque valor de ataque usado no golpe comum
     * @param defesa armadura fixa descontada de todo golpe comum recebido
     * @throws IllegalArgumentException se o nome for nulo ou vazio
     */
    protected Personagem(String nome, int vidaMaxima, int ataque, int defesa) {
        this.nome = validarNome(nome);
        this.vidaMaxima = vidaMaxima;
        this.vida = vidaMaxima;
        this.ataque = ataque;
        this.defesa = defesa;
        this.defendendo = false;
    }

    /**
     * Ataca o alvo com um golpe comum, usando o valor de ataque deste personagem.
     *
     * @param alvo personagem que recebe o golpe
     * @return dano que o alvo realmente perdeu
     * @throws dominio.AcaoInvalidaException se este personagem já foi derrotado
     */
    public int atacar(Personagem alvo) {
        exigirVivo();
        return alvo.receberDano(ataque);
    }

    /**
     * Ativa a defesa: o próximo dano recebido cai pela metade.
     * A defesa expira assim que esse dano é recebido.
     *
     * @throws dominio.AcaoInvalidaException se este personagem já foi derrotado
     */
    public void defender() {
        exigirVivo();
        defendendo = true;
    }

    /**
     * Recebe um golpe comum, descontando o atributo de defesa antes de aplicar o dano.
     *
     * @param dano dano bruto do golpe, antes da defesa
     * @return dano realmente perdido, já com defesa, defesa ativa e limites aplicados
     */
    public int receberDano(int dano) {
        return receberDanoDireto(dano - defesa); //reutiliza função do dano direto, apenas desconta o atributo de defesa
    }


    /**
     * Recebe um dano que ignora o atributo de defesa, usado pelas habilidades que atravessam armadura.
     * A ação Defender continua valendo: se estiver ativa, o dano cai pela metade e ela expira.
     * O dano final é no mínimo 1 e nunca passa da vida atual.
     *
     * @param dano dano a aplicar, sem desconto de defesa
     * @return dano realmente perdido
     */
    public int receberDanoDireto(int dano) {
        int danoFinal = dano;
        if (defendendo) {
            danoFinal = danoFinal / 2;
            defendendo = false;
        }
        danoFinal = Math.max(1, danoFinal);
        danoFinal = Math.min(danoFinal, vida);

        vida -= danoFinal;
        return danoFinal;
    }

    /**
     * Recupera vida sem ultrapassar a vida máxima.
     *
     * @param quantidade quanto curar; não pode ser negativa
     * @return quanto foi curado de fato, que pode ser menos que o pedido perto da vida máxima
     * @throws IllegalArgumentException se a quantidade for negativa
     * @throws dominio.AcaoInvalidaException se este personagem já foi derrotado
     */
    public int curar(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade de cura inválida: " + quantidade);
        }
        exigirVivo();
        int curado = Math.min(quantidade, vidaMaxima - vida);
        vida += curado;
        return curado;
    }

    /**
     * Restaura a vida e a defesa ativa a partir de um jogo salvo.
     *
     * @param vida vida salva, entre 0 e a vida máxima
     * @param defendendo se a defesa estava ativa no momento do salvamento
     * @throws IllegalArgumentException se a vida estiver fora dos limites
     */
    public void restaurarEstado(int vida, boolean defendendo) { // usado só ao carregar um jogo salvo
        if (vida < 0 || vida > vidaMaxima)
            throw new IllegalArgumentException("Vida inválida para " + nome + ": " + vida);

        this.vida = vida;
        this.defendendo = defendendo;
    }

    /**
     * Informa se o personagem ainda pode agir.
     *
     * @return {@code true} se a vida for maior que zero
     */
    public boolean estaVivo() {
        return vida > 0;
    }

    /**
     * Garante que um personagem derrotado não age. As ações chamam este método antes de mudar qualquer estado.
     *
     * @throws dominio.AcaoInvalidaException se o personagem já foi derrotado
     */
    protected void exigirVivo() {
        if (!estaVivo()) {
            throw new AcaoInvalidaException(nome + " foi derrotado e não pode agir.");
        }
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do personagem não pode ser vazio.");
        }
        return nome;
    }

    /**
     * @return nome do personagem
     */
    public String getNome() {
        return nome;
    }

    /**
     * @return vida máxima do personagem
     */
    public int getVidaMaxima() {
        return vidaMaxima;
    }

    /**
     * @return vida atual, entre 0 e a vida máxima
     */
    public int getVida() {
        return vida;
    }

    /**
     * @return valor de ataque do golpe comum
     */
    public int getAtaque() {
        return ataque;
    }

    /**
     * @return atributo de defesa, descontado de todo golpe comum
     */
    public int getDefesa() {
        return defesa;
    }

    /**
     * @return {@code true} se a ação Defender está ativa para o próximo dano
     */
    public boolean isDefendendo() {
        return defendendo;
    }
}