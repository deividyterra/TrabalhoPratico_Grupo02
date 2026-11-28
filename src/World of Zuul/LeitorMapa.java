import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe LeitorMapa - le o arquivo de texto que define o mapa e os ambientes.
 *
 * Esta classe eh parte da aplicacao "World of Zuul".
 *
 * Um unico arquivo alimenta as duas partes do jogo: o Jogo (ambientes e
 * portas) e o Mapa da GUI (paredes e letreiros). Cada linha do arquivo
 * descreve um registro, com campos separados por ponto e virgula:
 *
 * AMBIENTE;nome;x;y     - um ambiente e o ponto de referencia dele no mapa
 * PORTA;nomeA;nomeB     - uma porta ligando dois ambientes (vale nos dois sentidos)
 * PAREDE;x;y            - um tijolo da parede
 * LETRA;x;y;caractere   - uma letra do letreiro
 *
 * Linhas em branco e linhas iniciadas por # sao ignoradas.
 *
 * Tratamento de erros: IOException (arquivo ausente ou ilegivel) torna a
 * carga invalida. NumberFormatException (numero invalido em uma linha) faz
 * apenas a linha ser ignorada, com um aviso registrado.
 */
public class LeitorMapa
{
    /** Nome do ambiente onde o cacador comeca o jogo. */
    public static final String AMBIENTE_INICIAL = "Sala de TV";

    private static final String SEPARADOR = ";";

    private Map<String, Posicao> ambientes;
    private List<String[]> portas;
    private List<Posicao> paredes;
    private List<Letra> letras;
    private List<String> avisos;
    private String mensagemErro;
    private boolean carregado;

    /**
     * Cria um leitor sem nenhum dado carregado.
     */
    public LeitorMapa()
    {
        ambientes = new LinkedHashMap<String, Posicao>();
        portas = new ArrayList<String[]>();
        paredes = new ArrayList<Posicao>();
        letras = new ArrayList<Letra>();
        avisos = new ArrayList<String>();
        mensagemErro = null;
        carregado = false;
    }

    /**
     * Le o arquivo de mapa e guarda os dados lidos. Qualquer carga anterior
     * eh descartada. Depois da leitura, valida se as portas referenciam
     * ambientes existentes e se o ambiente inicial esta definido.
     *
     * @param caminho O caminho do arquivo de mapa.
     * @return true se o arquivo foi lido e eh valido, false caso contrario
     *         (a causa fica disponivel em getMensagemErro()).
     */
    public boolean carregar(String caminho)
    {
        limpar();
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(caminho), StandardCharsets.UTF_8))) {
            String linha = leitor.readLine();
            int numeroLinha = 1;
            while(linha != null) {
                if(numeroLinha == 1 && linha.startsWith("\uFEFF")) {
                    linha = linha.substring(1); // descarta a marca BOM do arquivo
                }
                processarLinha(linha, numeroLinha);
                linha = leitor.readLine();
                numeroLinha++;
            }
            validar();
        }
        catch(IOException e) {
            mensagemErro = "Nao foi possivel ler o arquivo de mapa \"" + caminho + "\": " + e.getMessage();
        }
        carregado = (mensagemErro == null);
        return carregado;
    }

    /**
     * Descarta os dados de uma carga anterior.
     */
    private void limpar()
    {
        ambientes.clear();
        portas.clear();
        paredes.clear();
        letras.clear();
        avisos.clear();
        mensagemErro = null;
        carregado = false;
    }

    /**
     * Interpreta uma linha do arquivo. Linhas com numero invalido ou com
     * formato incorreto sao ignoradas e geram um aviso.
     * @param linha O texto da linha.
     * @param numeroLinha O numero da linha no arquivo (para os avisos).
     */
    private void processarLinha(String linha, int numeroLinha)
    {
        String texto = linha.trim();
        if(texto.isEmpty() || texto.startsWith("#")) {
            return;
        }

        String[] campos = texto.split(SEPARADOR);
        for(int i = 0; i < campos.length; i++) {
            campos[i] = campos[i].trim();
        }
        String tipo = campos[0].toUpperCase();

        try {
            if(tipo.equals("AMBIENTE")) {
                lerAmbiente(campos, numeroLinha);
            }
            else if(tipo.equals("PORTA")) {
                lerPorta(campos, numeroLinha);
            }
            else if(tipo.equals("PAREDE")) {
                lerParede(campos, numeroLinha);
            }
            else if(tipo.equals("LETRA")) {
                lerLetra(campos, numeroLinha);
            }
            else {
                avisos.add("Linha " + numeroLinha + " ignorada (tipo desconhecido): " + texto);
            }
        }
        catch(NumberFormatException e) {
            avisos.add("Linha " + numeroLinha + " ignorada (numero invalido): " + texto);
        }
    }

    /**
     * Le uma linha AMBIENTE;nome;x;y.
     * @throws NumberFormatException se x ou y nao forem inteiros.
     */
    private void lerAmbiente(String[] campos, int numeroLinha)
    {
        if(campos.length != 4) {
            avisos.add("Linha " + numeroLinha + " ignorada (AMBIENTE precisa de 3 campos).");
            return;
        }
        String nome = campos[1];
        int x = Integer.parseInt(campos[2]);
        int y = Integer.parseInt(campos[3]);
        if(ambientes.containsKey(nome)) {
            avisos.add("Linha " + numeroLinha + " ignorada (ambiente repetido): " + nome);
            return;
        }
        ambientes.put(nome, new Posicao(x, y));
    }

    /**
     * Le uma linha PORTA;nomeA;nomeB.
     */
    private void lerPorta(String[] campos, int numeroLinha)
    {
        if(campos.length != 3) {
            avisos.add("Linha " + numeroLinha + " ignorada (PORTA precisa de 2 campos).");
            return;
        }
        portas.add(new String[] { campos[1], campos[2] });
    }

    /**
     * Le uma linha PAREDE;x;y.
     * @throws NumberFormatException se x ou y nao forem inteiros.
     */
    private void lerParede(String[] campos, int numeroLinha)
    {
        if(campos.length != 3) {
            avisos.add("Linha " + numeroLinha + " ignorada (PAREDE precisa de 2 campos).");
            return;
        }
        int x = Integer.parseInt(campos[1]);
        int y = Integer.parseInt(campos[2]);
        paredes.add(new Posicao(x, y));
    }

    /**
     * Le uma linha LETRA;x;y;caractere.
     * @throws NumberFormatException se x ou y nao forem inteiros.
     */
    private void lerLetra(String[] campos, int numeroLinha)
    {
        if(campos.length != 4 || campos[3].isEmpty()) {
            avisos.add("Linha " + numeroLinha + " ignorada (LETRA precisa de 3 campos).");
            return;
        }
        int x = Integer.parseInt(campos[1]);
        int y = Integer.parseInt(campos[2]);
        letras.add(new Letra(new Posicao(x, y), campos[3].charAt(0)));
    }

    /**
     * Verifica a consistencia dos dados lidos: o ambiente inicial precisa
     * existir e toda porta precisa ligar ambientes definidos no arquivo.
     * Em caso de problema, registra a mensagem de erro.
     */
    private void validar()
    {
        if(!ambientes.containsKey(AMBIENTE_INICIAL)) {
            mensagemErro = "O ambiente inicial \"" + AMBIENTE_INICIAL + "\" nao esta definido no arquivo de mapa.";
            return;
        }
        for(String[] porta : portas) {
            if(!ambientes.containsKey(porta[0]) || !ambientes.containsKey(porta[1])) {
                mensagemErro = "Porta liga ambientes nao definidos: " + porta[0] + " e " + porta[1] + ".";
                return;
            }
        }
    }

    /**
     * @return true se o ultimo arquivo foi lido e validado com sucesso.
     */
    public boolean isCarregado()
    {
        return carregado;
    }

    /**
     * @return A mensagem do erro que invalidou a carga, ou null se nao houve erro.
     */
    public String getMensagemErro()
    {
        return mensagemErro;
    }

    /**
     * @return Os avisos sobre linhas ignoradas durante a leitura.
     */
    public List<String> getAvisos()
    {
        return avisos;
    }

    /**
     * @return Os ambientes lidos: nome do ambiente e posicao de referencia no mapa,
     *         na ordem em que aparecem no arquivo.
     */
    public Map<String, Posicao> getAmbientes()
    {
        return ambientes;
    }

    /**
     * @return As portas lidas. Cada elemento eh um vetor com os nomes
     *         dos dois ambientes ligados pela porta.
     */
    public List<String[]> getPortas()
    {
        return portas;
    }

    /**
     * @return As posicoes das paredes (tijolos) do mapa.
     */
    public List<Posicao> getParedes()
    {
        return paredes;
    }

    /**
     * @return As letras do letreiro do mapa, ja com suas posicoes.
     */
    public List<Letra> getLetras()
    {
        return letras;
    }
}
