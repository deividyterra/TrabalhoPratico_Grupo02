/**
 * Esta classe eh parte da aplicacao "World of Zuul".
 * "World of Zuul" eh um jogo de aventura muito simples, baseado em texto.
 *
 * Esse analisador recebe a entrada do usuario em formato de texto e tenta
 * interpreta-la como um comando "Adventure". A cada chamada, ele analisa a
 * linha informada, separando a primeira palavra (comando) de um possivel
 * argumento, e retorna o resultado como um objeto da classe Comando.
 *
 * O analisador possui um conjunto de palavras de comando conhecidas. Ele compara
 * a primeira palavra da entrada com os comandos conhecidos e, caso nao seja um
 * comando valido, retorna um objeto Comando marcado como desconhecido (palavra
 * de comando null).
 *
 * @author  Michael Kölling and David J. Barnes (traduzido por Julio Cesar Alves)
 * @version 2011.07.31 (2016.02.01)
 */
public class Analisador 
{
    private PalavrasComando palavrasDeComando;  // guarda todas as palavras de comando validas

    /**
     * Cria um analisador para interpretar os comandos digitados pelo usuario.
     */
    public Analisador() 
    {
        palavrasDeComando = new PalavrasComando();
    }

    /**
     * Interpreta uma linha de texto digitada pelo usuario e a converte em um
     * objeto Comando. A primeira palavra eh tratada como o comando (em letras
     * minusculas) e o restante da linha, se houver, como argumento.
     *
     * @param linha A linha de texto digitada pelo usuario.
     * @return Um objeto Comando contendo a palavra de comando (ou null caso
     *         seja desconhecida ou a linha esteja vazia) e o argumento, se existir.
     */
    public Comando pegarComando(String linha){
        String palavra1 = null;
        String argumento = null;

        // Se a linha estiver vazia, retorna um comando desconhecido
        if(linha == null) {
            return new Comando(null, null);
        } else if(linha.trim().isEmpty()) {
            return new Comando(null, null);
        }

        linha = linha.trim();  // remove espaços em branco no início e no fim

        // Tenta encontrar ate duas palavras na linha
        String[] palavras = linha.split("\\s+", 2);
        palavra1 = palavras[0];
        if (palavras.length > 1) {
            argumento = palavras[1];
        }

        palavra1 = palavra1.toLowerCase();  // converte a primeira palavra para minusculo

        // Agora verifica se esta palavra eh conhecida. Se for, cria um comando
        // com ela. Se nao, cria um comando "null" (para comando desconhecido)
        if(palavrasDeComando.ehComando(palavra1)) {
            return new Comando(palavra1, argumento);
        }
        else {
            return new Comando(null, argumento); 
        }
    }

    /**
     * Retorna uma representacao em texto de todos os comandos validos disponiveis
     * em PalavrasComando, atuando como intermediario para reduzir o acoplamento
     * entre Jogo e PalavrasComando.
     *
     * @return String contendo os comandos validos do jogo.
     */
    public String getComandosValidos(){
        return palavrasDeComando.getComandosValidos();
    }
}