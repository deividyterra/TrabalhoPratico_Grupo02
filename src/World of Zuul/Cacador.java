/**
 * Classe Cacador - o personagem controlado pelo jogador.
 *
 * Esta classe eh parte da aplicacao "World of Zuul".
 *
 * O Cacador eh um Jogador (classe da GUI, que ja possui posicao e imagem)
 * que, alem disso, carrega a chave mestra (quando a encontra) e a unica
 * carga explosiva usada para recuperar o tesouro. O numero de tentativas
 * restantes e as dicas encontradas ficam no Jogo, nao aqui.
 */
public class Cacador extends Jogador
{
    private ChaveMestra chave;
    private boolean cargaExplosiva;

    /**
     * Cria um cacador na posicao informada. Ele comeca sem a chave mestra
     * e com a carga explosiva disponivel.
     * @param posicaoInicial A posicao inicial do cacador no mapa.
     */
    public Cacador(Posicao posicaoInicial)
    {
        super(posicaoInicial);
        chave = null;
        cargaExplosiva = true;
    }

    /**
     * @return true se o cacador ja encontrou a chave mestra.
     */
    public boolean temChave()
    {
        return chave != null;
    }

    /**
     * @return true se o cacador tem a chave e ela ainda pode abrir portas.
     */
    public boolean temChaveUtilizavel()
    {
        return chave != null && chave.estaUtilizavel();
    }

    /**
     * @return A chave mestra do cacador, ou null se ele ainda nao a encontrou.
     */
    public ChaveMestra getChave()
    {
        return chave;
    }

    /**
     * Guarda a chave mestra encontrada pelo cacador.
     * @param chave A chave mestra encontrada.
     */
    public void receberChave(ChaveMestra chave)
    {
        this.chave = chave;
    }

    /**
     * @return true se a carga explosiva ainda nao foi usada.
     */
    public boolean temCarga()
    {
        return cargaExplosiva;
    }

    /**
     * Usa a carga explosiva, que so pode ser usada uma vez.
     * @return true se a carga estava disponivel e foi usada,
     *         false se ja havia sido usada antes.
     */
    public boolean usarCarga()
    {
        if(!cargaExplosiva) {
            return false;
        }
        cargaExplosiva = false;
        return true;
    }
}
