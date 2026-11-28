import java.util.Random;

/**
 * Classe Porta - a passagem entre dois ambientes da casa.
 *
 * Esta classe eh parte da aplicacao "World of Zuul".
 *
 * Como a casa eh mal assombrada, a porta pode estar "funcionando
 * corretamente" ou "emperrada". Esse estado eh sorteado quando o jogo
 * comeca e novamente apos cada tentativa de abertura de porta. A chave
 * mestra abre a porta independentemente do estado.
 *
 * Uma mesma Porta eh registrada nos dois ambientes que ela liga.
 */
public class Porta
{
    private static Random sorteador = new Random();

    private Ambiente ambienteA;
    private Ambiente ambienteB;
    private boolean emperrada;

    /**
     * Cria uma porta ligando dois ambientes. O estado inicial eh sorteado.
     * @param ambienteA Um dos ambientes ligados pela porta.
     * @param ambienteB O outro ambiente ligado pela porta.
     */
    public Porta(Ambiente ambienteA, Ambiente ambienteB)
    {
        this.ambienteA = ambienteA;
        this.ambienteB = ambienteB;
        sortearEstado();
    }

    /**
     * @return Um dos ambientes ligados pela porta.
     */
    public Ambiente getAmbienteA()
    {
        return ambienteA;
    }

    /**
     * @return O outro ambiente ligado pela porta.
     */
    public Ambiente getAmbienteB()
    {
        return ambienteB;
    }

    /**
     * Informa qual ambiente fica do outro lado da porta.
     * @param origem O ambiente de onde o jogador esta saindo.
     * @return O ambiente do lado oposto, ou null se a origem nao for
     *         um dos ambientes ligados por esta porta.
     */
    public Ambiente getOutroLado(Ambiente origem)
    {
        if(origem == ambienteA) {
            return ambienteB;
        }
        if(origem == ambienteB) {
            return ambienteA;
        }
        return null;
    }

    /**
     * Sorteia novamente o estado da porta (funcionando ou emperrada).
     */
    public void sortearEstado()
    {
        emperrada = sorteador.nextBoolean();
    }

    /**
     * @return true se a porta esta emperrada no momento.
     */
    public boolean estaEmperrada()
    {
        return emperrada;
    }

    /**
     * Tentativa normal de abrir a porta, que depende do estado atual.
     * @return true se a porta abriu, false se estava emperrada.
     */
    public boolean tentarAbrir()
    {
        return !emperrada;
    }

    /**
     * Abre a porta usando a chave mestra, ignorando o estado atual.
     * @return Sempre true, pois a chave abre a porta de qualquer forma.
     */
    public boolean abrirComChave()
    {
        return true;
    }
}
