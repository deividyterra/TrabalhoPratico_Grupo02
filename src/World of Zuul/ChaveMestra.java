/**
 * Classe ChaveMestra - uma chave que abre qualquer porta.
 *
 * Esta classe eh parte da aplicacao "World of Zuul".
 *
 * A chave tem uma durabilidade, que eh o numero de portas que ela ainda
 * pode abrir. Cada uso diminui a durabilidade em uma unidade. Usar a chave
 * nao consome tentativas de abertura de porta do jogador.
 */
public class ChaveMestra extends Item
{
    /** Menor durabilidade que a chave pode receber no sorteio. */
    public static final int DURABILIDADE_MINIMA = 1;

    /** Maior durabilidade que a chave pode receber no sorteio. */
    public static final int DURABILIDADE_MAXIMA = 10;

    private int durabilidade;

    /**
     * Cria uma chave mestra com a durabilidade informada.
     * @param durabilidade O numero de portas que a chave pode abrir.
     */
    public ChaveMestra(int durabilidade)
    {
        super("Chave mestra");
        this.durabilidade = durabilidade;
    }

    /**
     * @return A durabilidade restante da chave.
     */
    public int getDurabilidade()
    {
        return durabilidade;
    }

    /**
     * @return true se a chave ainda pode abrir pelo menos uma porta.
     */
    public boolean estaUtilizavel()
    {
        return durabilidade > 0;
    }

    /**
     * Consome uma unidade de durabilidade, se houver alguma.
     */
    public void usar()
    {
        if(durabilidade > 0) {
            durabilidade--;
        }
    }

    /**
     * Entrega a chave ao cacador quando ela eh encontrada.
     * @param jogo O jogo em andamento.
     * @return A mensagem informando a durabilidade da chave encontrada.
     */
    @Override
    public String aoDescobrir(Jogo jogo)
    {
        jogo.getCacador().receberChave(this);
        return "Voce encontrou a chave mestra! Durabilidade: " + durabilidade;
    }
}
