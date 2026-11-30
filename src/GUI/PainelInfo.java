import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Painel lateral responsável por exibir informações de status da partida,
 * incluindo o número de tentativas restantes e a durabilidade da chave mestra.
 */
public class PainelInfo extends JPanel {

    /** Rótulo que exibe a quantidade de tentativas restantes. */
    private JLabel labelTentativas;
    /** Rótulo que exibe a durabilidade atual da chave mestra. */
    private JLabel labelDurabilidade;

    /**
     * Cria o painel de informações com layout vertical e rótulos inicializados
     * com valores padrão.
     */
    public PainelInfo() {

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(180, 400));
        setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel labelTitulo = new JLabel(
            "<html> Nº de Tentativas Restantes:</html>"
        );
        labelTitulo.setFont(new Font("Arial", Font.BOLD, 16));

        labelTentativas = new JLabel("0");
        labelTentativas.setFont(new Font("Arial", Font.PLAIN, 22));

        JLabel labelDurabilidadeTitulo = new JLabel(
            "<html>Durabilidade da Chave Mestra:</html>"
        );
        labelDurabilidadeTitulo.setFont(new Font("Arial", Font.BOLD, 16));

        labelDurabilidade = new JLabel("-");
        labelDurabilidade.setFont(new Font("Arial", Font.PLAIN, 22));

        add(labelTitulo);
        add(labelTentativas);
        add(Box.createVerticalStrut(20));
        add(labelDurabilidadeTitulo);
        add(labelDurabilidade);
    }

    /**
     * Atualiza os valores exibidos de tentativas restantes e durabilidade da chave mestra.
     * Quando a durabilidade informada for negativa, exibe {@code "-"} para indicar
     * que a chave ainda não foi encontrada.
     *
     * @param tentativa    quantidade atual de tentativas restantes
     * @param durabilidade durabilidade atual da chave mestra, ou valor negativo se ausente
     */
    public void atualizar(int tentativa, int durabilidade) {
        labelTentativas.setText(String.valueOf(tentativa));
        if (durabilidade < 0) {
            labelDurabilidade.setText("-");
        } else {
            labelDurabilidade.setText(String.valueOf(durabilidade));
        }
    }
}