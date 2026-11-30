import java.util.List;

/**
 * Representa o cenário da simulação e armazena jogadores, paredes e letras
 * em matrizes separadas.
 *
 * @author David J. Barnes and Michael Kolling and Luiz Merschmann
 */
public class Mapa {
    /** Matriz que registra a posição dos jogadores no mapa. */
    private Jogador[][] jogador;
    /** Matriz que registra as paredes que bloqueiam a passagem. */
    private Parede[][] parede;
    /** Matriz que registra as letras que identificam os ambientes. */
    private Letra[][] letreiro;
    /** Quantidade de posições na horizontal do mapa. */
    private int largura;
    /** Quantidade de posições na vertical do mapa. */
    private int altura;

    /** Largura utilizada quando o mapa é criado sem dimensões informadas. */
    private static final int LARGURA_PADRAO = 20;
    /** Altura utilizada quando o mapa é criado sem dimensões informadas. */
    private static final int ALTURA_PADRAO = 17;

    /**
     * Cria um mapa vazio com as dimensões informadas para alocar os itens da simulação.
     *
     * @param largura largura da área de simulação
     * @param altura  altura da área de simulação
     */
    public Mapa(int largura, int altura) {
        this.largura = largura;
        this.altura = altura;
        jogador = new Jogador[largura][altura];
        parede = new Parede[largura][altura];
        letreiro = new Letra[largura][altura];
    }

    /**
     * Cria um mapa com as dimensões padrão e carrega as paredes e o letreiro
     * a partir dos dados fornecidos pelo leitor de mapa.
     *
     * @param leitorMapa leitor já carregado contendo as posições das paredes e letras
     */
    public Mapa(LeitorMapa leitorMapa) {
        this(LARGURA_PADRAO, ALTURA_PADRAO);
        iniciarParede(leitorMapa);
        iniciarLetreiro(leitorMapa);
    }

    /**
     * Preenche a matriz de paredes com as posições válidas obtidas do leitor de mapa.
     *
     * @param leitorMapa leitor contendo a lista de posições das paredes
     */
    private void iniciarParede(LeitorMapa leitorMapa) {
        for (Posicao posicao : leitorMapa.getParedes()) {
            if (estaDentro(posicao.getX(), posicao.getY())) {
                parede[posicao.getX()][posicao.getY()] = new Parede(posicao);
            }
        }
    }

    /**
     * Preenche a matriz de letreiro com as letras em posições válidas obtidas do leitor de mapa.
     *
     * @param leitorMapa leitor contendo a lista de letras do cenário
     */
    private void iniciarLetreiro(LeitorMapa leitorMapa) {
        for (Letra letra : leitorMapa.getLetras()) {
            if (estaDentro(letra.getPosicaoOrigem().getX(), letra.getPosicaoOrigem().getY())) {
                letreiro[letra.getPosicaoOrigem().getX()][letra.getPosicaoOrigem().getY()] = letra;
            }
        }
    }

    /**
     * Registra o jogador na matriz correspondente à sua posição atual.
     *
     * @param j jogador que será adicionado ao mapa
     */
    public void adicionarItem(Jogador j) {
        jogador[j.getPosicaoOrigem().getX()][j.getPosicaoOrigem().getY()] = j;
    }

    /**
     * Remove o jogador da posição que ele ocupa atualmente na matriz.
     *
     * @param j jogador que será removido do mapa
     */
    public void removerItem(Jogador j) {
        jogador[j.getPosicaoOrigem().getX()][j.getPosicaoOrigem().getY()] = null;
    }

    /**
     * Atualiza o registro do jogador no mapa, removendo sua posição anterior
     * e adicionando-o novamente na posição atual.
     *
     * @param j jogador cuja posição será atualizada
     */
    public void atualizarMapa(Jogador j) {
        removerItem(j);
        adicionarItem(j);
    }

    /**
     * Retorna o jogador registrado em uma coordenada.
     *
     * @param x coordenada horizontal
     * @param y coordenada vertical
     * @return jogador na posição indicada ou {@code null} se não houver jogador
     */
    public Jogador getJogador(int x, int y) {
        return jogador[x][y];
    }

    /**
     * Retorna a parede registrada em uma coordenada.
     *
     * @param x coordenada horizontal
     * @param y coordenada vertical
     * @return parede na posição indicada ou {@code null} se não houver parede
     */
    public Parede getParede(int x, int y) {
        return parede[x][y];
    }

    /**
     * Retorna a letra registrada em uma coordenada.
     *
     * @param x coordenada horizontal
     * @param y coordenada vertical
     * @return letra na posição indicada ou {@code null} se não houver letra
     */
    public Letra getLetra(int x, int y) {
        return letreiro[x][y];
    }

    /**
     * Retorna a largura do mapa.
     *
     * @return número de posições na horizontal
     */
    public int getLargura() {
        return largura;
    }

    /**
     * Retorna a altura do mapa.
     *
     * @return número de posições na vertical
     */
    public int getAltura() {
        return altura;
    }

    /**
     * Verifica se uma coordenada está dentro do mapa e não contém uma parede.
     *
     * @param x coordenada horizontal a verificar
     * @param y coordenada vertical a verificar
     * @return {@code true} se for possível passar pela posição; caso contrário,
     *         {@code false}
     */
    public boolean podePassar(int x, int y) {
        return estaDentro(x, y) && !temParede(x, y);
    }

    /**
     * Verifica se existe uma parede na coordenada informada.
     * Este método pressupõe que a coordenada já foi validada.
     *
     * @param x coordenada horizontal
     * @param y coordenada vertical
     * @return {@code true} se houver uma parede na posição
     */
    private boolean temParede(int x, int y) {
        return parede[x][y] != null;
    }

    /**
     * Verifica se uma coordenada pertence aos limites do mapa.
     *
     * @param x coordenada horizontal
     * @param y coordenada vertical
     * @return {@code true} se a coordenada estiver dentro do mapa
     */
    public boolean estaDentro(int x, int y) {
        return x >= 0 && x < largura
            && y >= 0 && y < altura;
    }

    /**
     * Solicita ao algoritmo A* um caminho entre duas posições do mapa.
     *
     * @param origem  posição inicial do caminho
     * @param destino posição final desejada
     * @return lista de posições que formam o caminho, ou uma lista vazia caso
     *         não seja encontrado um caminho
     */
    public List<Posicao> encontrarCaminho(
            Posicao origem,
            Posicao destino) {

        HeuristicaAEstrela heuristica =
            new HeuristicaAEstrela(this);

        return heuristica.encontrarCaminho(
            origem,
            destino
        );
    }
}