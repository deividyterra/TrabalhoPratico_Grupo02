/**
 * Esta classe eh parte da aplicacao "World of Zuul".
 * "World of Zuul" eh um jogo de aventura muito simples, baseado em texto.
 *
 * Essa classe guarda informacoes sobre um comando que foi digitado pelo
 * usuario. Um comando consiste em duas strings: uma palavra de comando e
 * um argumento opcional (por exemplo, em "ir Area de Servico", a palavra
 * de comando eh "ir" e o argumento eh "Area de Servico").
 *
 * Os comandos armazenados ja passam por validacao previa. Se o usuario
 * digitou um comando invalido (uma palavra desconhecida), a palavra de
 * comando sera {@code null}. Se o comando nao possuir argumento, o
 * atributo argumento sera {@code null}.
 *
 * @author  Michael Kölling and David J. Barnes (traduzido por Julio Cesar Alves)
 * @version 2011.07.31 (2016.02.01)
 */
public class Comando {

    private String palavraDeComando;
    private String argumento;

    /**
     * Cria um objeto Comando. A palavra de comando e o argumento devem ser
     * fornecidos, mas qualquer um deles (ou ambos) pode ser {@code null}.
     *
     * @param primeiraPalavra A primeira palavra do comando, ou {@code null} se
     *                        o comando nao foi reconhecido.
     * @param argumento       O argumento do comando, ou {@code null} se nao houver.
     */
    public Comando(String primeiraPalavra, String argumento)
    {
        palavraDeComando = primeiraPalavra;
        this.argumento = argumento;
    }

    /**
     * Retorna a palavra de comando (a primeira palavra) deste comando.
     * Se o comando nao foi entendido, o resultado eh {@code null}.
     *
     * @return A palavra de comando, ou {@code null} se for desconhecido.
     */
    public String getPalavraDeComando()
    {
        return palavraDeComando;
    }

    /**
     * Retorna o argumento associado a este comando.
     *
     * @return O argumento do comando, ou {@code null} se nao existir argumento.
     */
    public String getArgumento()
    {
        return argumento;
    }

    /**
     * Verifica se o comando eh desconhecido (nao foi reconhecido).
     *
     * @return {@code true} se o comando nao foi entendido, {@code false} caso contrario.
     */
    public boolean ehDesconhecido()
    {
        return (palavraDeComando == null);
    }

    /**
     * Verifica se o comando possui um argumento.
     *
     * @return {@code true} se o comando tiver um argumento, {@code false} caso contrario.
     */
    public boolean temArgumento()
    {
        return (argumento != null);
    }
}