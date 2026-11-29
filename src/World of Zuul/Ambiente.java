import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Classe Ambiente - representa um ambiente em um jogo adventure.
 *
 * Esta classe faz parte da aplicacao "World of Zuul", um jogo de aventura
 * simples baseado em texto.
 *
 * Um "Ambiente" representa uma localizacao no cenario do jogo, contendo nome,
 * descricao, posicao no mapa, possiveis itens ou tesouros e conexoes com
 * ambientes vizinhos atraves de portas.
 *
 * @author Michael Kölling and David J. Barnes (traduzido por Julio Cesar Alves)
 * @version 2011.07.31 (2016.02.01)
 */
public class Ambiente {
    private String nome;
    private String descricao;
    private Posicao posicao;
    private Map<String, Porta> saidas;
    private Item item;
    private Tesouro tesouro;
    private boolean visitado;

    /**
     * Cria um ambiente com o nome, a descricao e a posicao informados.
     * Inicialmente, o ambiente nao possui saidas, item, tesouro e nao foi visitado.
     *
     * @param nome      O nome do ambiente (ex.: "Cozinha").
     * @param descricao A descricao do ambiente (ex.: "uma cozinha ampla").
     * @param posicao   A posicao do ambiente no mapa do jogo.
     */
    public Ambiente(String nome, String descricao, Posicao posicao) {
        this.nome = nome;
        this.descricao = descricao;
        this.posicao = posicao;
        this.saidas = new LinkedHashMap<String, Porta>();
        item = null;
        tesouro = null;
        visitado = false;
    }

    /**
     * Executa as acoes disparadas quando o jogador entra no ambiente.
     * Na primeira visita, marca o ambiente como visitado e, caso haja um item,
     * aciona o comportamento de descoberta do item.
     *
     * @param jogo A instancia atual do jogo.
     * @return Mensagem resultante da descoberta do item, ou uma string vazia
     *         caso o ambiente ja tenha sido visitado ou nao possua item.
     */
    public String aoEntrar(Jogo jogo) {
        if (!visitado) {
            visitado = true;
            if (item != null) {
                return item.aoDescobrir(jogo);
            }
        }
        return "";
    }

    /**
     * Adiciona uma saida ao ambiente, mantendo o nome original do vizinho
     * para exibicao formatada.
     *
     * @param nomeVizinho Nome do ambiente vizinho (ex.: "Área de Serviço").
     * @param porta       A porta que conecta este ambiente ao vizinho.
     */
    public void adicionarSaida(String nomeVizinho, Porta porta) {
        if (nomeVizinho != null && porta != null) {
            saidas.put(nomeVizinho, porta);
        }
    }

    /**
     * Normaliza um texto removendo acentos (diacriticos), convertendo
     * para letras minusculas e removendo espacos extras nas extremidades.
     *
     * @param texto O texto a ser normalizado.
     * @return O texto normalizado, ou uma string vazia caso a entrada seja null.
     */
    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase()
                .trim();
    }

    /**
     * Busca a Porta correspondente ao nome digitado pelo jogador,
     * ignorando maiusculas/minusculas e acentos.
     *
     * @param nomeDigitado Texto informado pelo jogador.
     * @return A Porta correspondente, ou null se nao houver saida com esse nome.
     */
    public Porta getPorta(String nomeDigitado) {
        String buscaNormalizada = normalizar(nomeDigitado);
        for (Map.Entry<String, Porta> entrada : saidas.entrySet()) {
            if (normalizar(entrada.getKey()).equals(buscaNormalizada)) {
                return entrada.getValue();
            }
        }
        return null;
    }

    /**
     * Retorna o nome do ambiente.
     *
     * @return O nome do ambiente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna a descricao do ambiente.
     *
     * @return A descricao do ambiente.
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Retorna os nomes das saidas disponiveis a partir deste ambiente.
     *
     * @return String formatada com os nomes das saidas disponiveis, separados por virgula.
     */
    public String getSaidas() {
        return String.join(", ", saidas.keySet());
    }

    /**
     * Define o item presente neste ambiente.
     *
     * @param item O item a ser colocado no ambiente.
     */
    public void setItem(Item item) {
        this.item = item;
    }

    /**
     * Retorna o item presente neste ambiente.
     *
     * @return O item do ambiente, ou null caso nao haja item.
     */
    public Item getItem() {
        return item;
    }

    /**
     * Define o tesouro presente neste ambiente.
     *
     * @param tesouro O tesouro a ser colocado no ambiente.
     */
    public void setTesouro(Tesouro tesouro) {
        this.tesouro = tesouro;
    }

    /**
     * Retorna o tesouro presente neste ambiente.
     *
     * @return O tesouro do ambiente, ou null caso nao haja tesouro.
     */
    public Tesouro getTesouro() {
        return tesouro;
    }

    /**
     * Verifica se ha um tesouro neste ambiente.
     *
     * @return true se o ambiente contiver um tesouro, false caso contrario.
     */
    public boolean temTesouro() {
        return tesouro != null;
    }

    /**
     * Retorna a posicao do ambiente no mapa.
     *
     * @return A posicao do ambiente.
     */
    public Posicao getPosicao() {
        return posicao;
    }
}