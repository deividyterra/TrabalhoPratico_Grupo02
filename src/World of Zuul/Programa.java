import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Classe principal responsável por inicializar a aplicação, carregar o arquivo
 * de mapa e abrir a janela gráfica do jogo.
 */
public class Programa {

    /**
     * Ponto de entrada do programa. Carrega os dados do arquivo {@code mapa.txt},
     * exibe uma mensagem de erro caso a carga falhe e inicia a {@link JanelaJogo}
     * na thread de despacho de eventos do Swing.
     *
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        final LeitorMapa leitorMapa = new LeitorMapa();
        leitorMapa.carregar("mapa.txt");
        if (!leitorMapa.isCarregado()) {
            JOptionPane.showMessageDialog(null, leitorMapa.getMensagemErro(), "Erro ao carregar mapa", JOptionPane.ERROR_MESSAGE);
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new JanelaJogo(leitorMapa);
            }
        });
    }

}