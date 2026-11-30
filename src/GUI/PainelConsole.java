import java.awt.BorderLayout;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Painel de console responsável por exibir o histórico de mensagens do jogo,
 * receber os comandos digitados pelo jogador e disponibilizar o botão de reinício.
 */
public class PainelConsole extends JPanel {
    /** Área de texto não editável que exibe o histórico de mensagens. */
    private JTextArea areaTexto;
    /** Campo de texto onde o jogador digita os comandos. */
    private JTextField campoEntrada;
    /** Botão exibido ao fim da partida para iniciar um novo jogo. */
    private JButton botaoReiniciar;

    /**
     * Cria o painel de console com área de histórico não editável,
     * campo de entrada de comandos e botão de reiniciar inicialmente oculto.
     */
    public PainelConsole() {
        setLayout(new BorderLayout());

        areaTexto = new JTextArea(6, 40);
        areaTexto.setEditable(false);
        areaTexto.setLineWrap(true);
        areaTexto.setWrapStyleWord(true);

        campoEntrada = new JTextField();

        botaoReiniciar = new JButton("Reiniciar");
        botaoReiniciar.setVisible(false);

        JPanel painelInferior = new JPanel(new BorderLayout(5, 0));
        painelInferior.add(campoEntrada, BorderLayout.CENTER);
        painelInferior.add(botaoReiniciar, BorderLayout.EAST);

        JScrollPane rolagem = new JScrollPane(areaTexto);
        add(rolagem, BorderLayout.CENTER);
        add(painelInferior, BorderLayout.SOUTH);
    }

    /**
     * Acrescenta uma mensagem ao histórico e rola automaticamente até o final.
     *
     * @param mensagem texto a ser exibido no console
     */
    public void registrarMensagem(String mensagem) {
        areaTexto.append(mensagem + "\n");
        areaTexto.setCaretPosition(areaTexto.getDocument().getLength());
    }

    /**
     * Limpa todo o histórico de mensagens exibido no console.
     */
    public void limparHistorico() {
        areaTexto.setText("");
    }

    /**
     * Lê o texto digitado no campo de entrada e o limpa em seguida.
     *
     * @return texto que estava digitado no campo de entrada
     */
    public String lerELimparEntrada() {
        String texto = campoEntrada.getText();
        campoEntrada.setText("");
        return texto;
    }

    /**
     * Habilita ou desabilita a digitação no campo de entrada de comandos.
     * Quando habilitado, solicita o foco para o campo de texto.
     *
     * @param habilitado {@code true} para permitir digitação, {@code false} para travar
     */
    public void setEntradaHabilitada(boolean habilitado) {
        campoEntrada.setEnabled(habilitado);
        if (habilitado) {
            campoEntrada.requestFocusInWindow();
        }
    }

    /**
     * Mostra ou oculta o botão de reiniciar partida, revalidando e redesenhando o painel.
     *
     * @param visivel {@code true} para exibir o botão, {@code false} para ocultar
     */
    public void setBotaoReiniciarVisivel(boolean visivel) {
        botaoReiniciar.setVisible(visivel);
        revalidate();
        repaint();
    }

    /**
     * Registra o ouvinte acionado quando o jogador pressiona Enter no campo de entrada.
     *
     * @param listener {@link ActionListener} que tratará o envio do comando
     */
    public void adicionarListenerEntrada(ActionListener listener) {
        campoEntrada.addActionListener(listener);
    }

    /**
     * Registra o ouvinte acionado quando o jogador clica no botão "Reiniciar".
     *
     * @param listener {@link ActionListener} que tratará o reinício da partida
     */
    public void adicionarListenerReiniciar(ActionListener listener) {
        botaoReiniciar.addActionListener(listener);
    }
}