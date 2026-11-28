/**
 * Classe Tesouro - o tesouro enterrado em um dos ambientes da casa.
 *
 * Esta classe eh parte da aplicacao "World of Zuul".
 *
 * O tesouro nao eh descoberto ao entrar no ambiente: ele esta enterrado e
 * so eh recuperado quando o jogador usa a carga explosiva no ambiente onde
 * ele se encontra. Por isso, ao ser "descoberto" nada acontece, e o Ambiente
 * o guarda em um atributo proprio, separado do Item comum.
 */
public class Tesouro extends Item
{
    /**
     * Cria o tesouro.
     */
    public Tesouro()
    {
        super("Tesouro");
    }

    /**
     * O tesouro esta enterrado, entao entrar no ambiente nao o revela.
     * @param jogo O jogo em andamento (nao utilizado).
     * @return Uma String vazia, pois nao ha nada a exibir.
     */
    @Override
    public String aoDescobrir(Jogo jogo)
    {
        return "";
    }

    /**
     * @return A mensagem exibida quando o jogador recupera o tesouro
     *         usando a carga explosiva no ambiente correto.
     */
    public String getMensagemRecuperacao()
    {
        return "A explosao abriu um buraco no chao e voce recuperou o tesouro!";
    }
}
