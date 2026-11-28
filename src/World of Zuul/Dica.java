/**
 * Classe Dica - uma dica sobre onde o tesouro NAO esta.
 *
 * Esta classe eh parte da aplicacao "World of Zuul".
 *
 * Cada dica tem o texto "O tesouro nao esta no(a) X", onde X eh um
 * ambiente sorteado entre aqueles que nao contem o tesouro. A dica so eh
 * exibida quando o jogador entra pela primeira vez no ambiente que a guarda.
 */
public class Dica extends Item
{
    private String ambienteExcluido;

    /**
     * Cria uma dica que informa que o tesouro nao esta em um ambiente.
     * @param ambienteExcluido O nome do ambiente X onde o tesouro NAO esta.
     */
    public Dica(String ambienteExcluido)
    {
        super("Dica");
        this.ambienteExcluido = ambienteExcluido;
    }

    /**
     * @return O nome do ambiente onde o tesouro nao esta.
     */
    public String getAmbienteExcluido()
    {
        return ambienteExcluido;
    }

    /**
     * @return O texto completo da dica.
     */
    public String getTexto()
    {
        return "O tesouro não está no(a) " + ambienteExcluido;
    }

    /**
     * Registra o texto da dica no jogo, para que seja exibido na lista de
     * dicas encontradas.
     * @param jogo O jogo em andamento.
     * @return A mensagem informando que uma dica foi encontrada.
     */
    @Override
    public String aoDescobrir(Jogo jogo)
    {
        jogo.adicionarDica(getTexto());
        return "Voce encontrou uma dica: " + getTexto();
    }
}
