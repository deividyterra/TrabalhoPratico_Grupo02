/**
 * Esta classe eh parte da aplicacao "World of Zuul".
 * "World of Zuul" eh um jogo de aventura muito simples, baseado em texto.
 *
 * Essa classe guarda uma lista de todas as palavras de comando conhecidas do
 * jogo e eh usada para validar os comandos digitados pelo usuario.
 *
 * @author  Michael Kölling and David J. Barnes (traduzido por Julio Cesar Alves)
 * @version 2011.07.31 (2016.02.01)
 */
public class PalavrasComando
{
    // um vetor constante que guarda todas as palavras de comandos validas
    private static final String[] comandosValidos = {
        "ir", "usar", "explodir", "sair", "ajuda"
    };

    /**
     * Cria um objeto PalavrasComando.
     */
    public PalavrasComando()
    {
        // Nada a fazer no momento...
    }

    /**
     * Verifica se uma dada String eh uma palavra de comando valida,
     * ignorando diferencas entre maiusculas e minusculas.
     *
     * @param umaString A palavra a ser verificada.
     * @return {@code true} se a string for um comando valido,
     *         {@code false} caso contrario ou se for {@code null}.
     */
    public boolean ehComando(String umaString){
        if(umaString == null) {
            return false;
        }
        umaString = umaString.toLowerCase();
        for(int i = 0; i < comandosValidos.length; i++) {
            if(comandosValidos[i].equals(umaString))
                return true;
        }
        // se chegamos aqui, a string nao foi encontrada nos comandos.
        return false;
    }

    /**
     * Retorna todos os comandos validos disponiveis no jogo, separados por espaco.
     *
     * @return Uma String contendo todos os comandos validos.
     */
    public String getComandosValidos(){
        String comandos = "";
        for(String comando: comandosValidos){
            comandos += comando + " ";
        }

        return comandos;
    }
}