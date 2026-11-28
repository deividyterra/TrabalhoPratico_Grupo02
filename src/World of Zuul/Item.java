/**
 * Classe Item - base de tudo que pode existir dentro de um ambiente.
 *
 * Esta classe eh parte da aplicacao "World of Zuul".
 * "World of Zuul" eh um jogo de aventura baseado em texto.
 *
 * Um Item eh algo que o jogador pode encontrar ao explorar a casa
 * (tesouro, dica ou chave mestra). Cada tipo de item sabe o que acontece
 * quando ele eh descoberto, o que permite tratar todos de forma
 * polimorfica: o Ambiente guarda uma referencia do tipo Item, e o tipo
 * real so eh conhecido em tempo de execucao.
 *
 * @see Tesouro
 * @see Dica
 * @see ChaveMestra
 */
public abstract class Item
{
    private String nome;

    /**
     * Cria um item com o nome informado.
     * @param nome O nome do item (por exemplo, "Dica" ou "Chave mestra").
     */
    public Item(String nome)
    {
        this.nome = nome;
    }

    /**
     * @return O nome do item.
     */
    public String getNome()
    {
        return nome;
    }

    /**
     * Executa o que deve acontecer quando o jogador descobre este item,
     * ou seja, quando entra pela primeira vez no ambiente que o contem.
     * Cada subclasse define o seu proprio comportamento.
     *
     * @param jogo O jogo em andamento, usado para atualizar o estado
     *             (por exemplo, registrar uma dica ou entregar a chave).
     * @return A mensagem a ser exibida para o jogador. Pode ser uma
     *         String vazia se nao houver nada a exibir.
     */
    public abstract String aoDescobrir(Jogo jogo);
}
