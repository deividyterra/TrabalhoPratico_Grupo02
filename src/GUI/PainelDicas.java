import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Painel lateral responsável por exibir as dicas encontradas pelo jogador
 * durante a partida.
 */
public class PainelDicas extends JPanel {

    /** Rótulos utilizados para exibir o texto de cada dica encontrada. */
    private JLabel[] labelDicas;

    /**
     * Cria o painel de dicas com layout vertical, título e dois espaços
     * inicialmente preenchidos com {@code "-"}.
     */
    public PainelDicas() {

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(180, 400));
        setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel labelTitulo = new JLabel(
            "<html> Dicas Encontradas:</html>"
        );
        labelTitulo.setFont(new Font("Arial", Font.BOLD, 16));

        labelDicas = new JLabel[2];
        for (int i = 0; i < labelDicas.length; i++) {
            labelDicas[i] = new JLabel("-");
            labelDicas[i].setFont(new Font("Arial", Font.PLAIN, 16));
        }

        add(labelTitulo);
        add(labelDicas[0]);
        add(labelDicas[1]);
    }

    /**
     * Atualiza os rótulos do painel com as dicas encontradas até o momento.
     * Caso a lista esteja vazia, restaura ambos os rótulos para {@code "-"}.
     *
     * @param dicas lista de textos das dicas encontradas pelo jogador
     */
    public void atualizar(List<String> dicas) {
        for (int i = 0; i < Math.min(dicas.size(), labelDicas.length); i++) {
            labelDicas[i].setText(
                "<html> " + dicas.get(i) + " </html>"
            );
        }
        if (dicas.size() < 1) {
            labelDicas[0].setText("-");
            labelDicas[1].setText("-");
        }
    }
}