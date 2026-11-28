import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Classe Gabarito - grava em arquivo texto o resultado do sorteio do jogo.
 *
 * Esta classe eh parte da aplicacao "World of Zuul".
 *
 * O Jogo sorteia tudo no inicio da partida (tentativas, durabilidade da
 * chave, localizacao do tesouro, da chave e das dicas) e registra os
 * valores aqui. O gabarito eh apenas gravado: as regras do jogo usam os
 * objetos em memoria, e o arquivo nunca eh lido de volta.
 *
 * Formato do arquivo: uma linha por registro, no formato chave=valor.
 * Exemplo:
 * tesouro=Cozinha
 * tentativas=13
 * durabilidade=7
 */
public class Gabarito
{
    /** Nome do arquivo usado quando nenhum caminho eh informado. */
    public static final String CAMINHO_PADRAO = "gabarito.txt";

    private String caminho;
    private Map<String, String> registros;
    private String mensagemErro;

    /**
     * Cria um gabarito que sera gravado no caminho padrao.
     */
    public Gabarito()
    {
        this(CAMINHO_PADRAO);
    }

    /**
     * Cria um gabarito que sera gravado no caminho informado.
     * @param caminho O caminho do arquivo onde o gabarito sera gravado.
     */
    public Gabarito(String caminho)
    {
        this.caminho = caminho;
        registros = new LinkedHashMap<String, String>();
        mensagemErro = null;
    }

    /**
     * Define (ou substitui) um registro do gabarito.
     * @param chave O nome do registro (por exemplo, "tesouro").
     * @param valor O valor do registro (por exemplo, "Cozinha").
     */
    public void definir(String chave, String valor)
    {
        registros.put(chave, valor);
    }

    /**
     * Define (ou substitui) um registro numerico do gabarito.
     * @param chave O nome do registro (por exemplo, "tentativas").
     * @param valor O valor numerico do registro.
     */
    public void definir(String chave, int valor)
    {
        registros.put(chave, String.valueOf(valor));
    }

    /**
     * Remove todos os registros, para que um novo sorteio possa ser gravado
     * (usado quando o jogo eh reiniciado).
     */
    public void limpar()
    {
        registros.clear();
        mensagemErro = null;
    }

    /**
     * Grava os registros no arquivo, um por linha, no formato chave=valor.
     * Qualquer IOException eh tratada aqui: nesse caso o metodo retorna
     * false e a causa fica disponivel em getMensagemErro().
     * @return true se o arquivo foi gravado com sucesso, false caso contrario.
     */
    public boolean gravar()
    {
        mensagemErro = null;
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(caminho), StandardCharsets.UTF_8))) {
            for(Map.Entry<String, String> registro : registros.entrySet()) {
                escritor.write(registro.getKey() + "=" + registro.getValue());
                escritor.newLine();
            }
            return true;
        }
        catch(IOException e) {
            mensagemErro = "Nao foi possivel gravar o gabarito em \"" + caminho + "\": " + e.getMessage();
            return false;
        }
    }

    /**
     * @return O caminho do arquivo do gabarito.
     */
    public String getCaminho()
    {
        return caminho;
    }

    /**
     * @return A mensagem do ultimo erro de gravacao, ou null se nao houve erro.
     */
    public String getMensagemErro()
    {
        return mensagemErro;
    }
}
