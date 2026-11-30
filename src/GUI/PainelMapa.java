import javax.swing.JPanel;
import java.awt.*;

/**
 * Painel responsável por renderizar a grade e os elementos do mapa
 * (jogador, paredes e letras) utilizando uma imagem intermediária.
 */
public class PainelMapa extends JPanel {

    /** Fator mínimo usado para definir o tamanho visual das células. */
    private final int VIEW_SCALING_FACTOR = 20;
    /** Dimensões do mapa em número de células. */
    private int larguraMapa, alturaMapa;
    /** Tamanho, em pixels, de cada célula nos eixos horizontal e vertical. */
    private int xScale, yScale;
    /** Último tamanho do painel usado para preparar a imagem do mapa. */
    private Dimension tamanho;
    /** Contexto gráfico usado para desenhar na imagem intermediária. */
    private Graphics g;
    /** Imagem intermediária que contém a grade e os elementos desenhados. */
    private Image imagemMapa;
    /** Referência ao mapa lógico cujos elementos são desenhados no painel. */
    private Mapa mapa;

    /**
     * Cria o painel associado ao mapa informado e configura suas dimensões lógicas.
     *
     * @param mapa mapa que será exibido no painel
     */
    public PainelMapa(Mapa mapa) {
        this.mapa = mapa;
        larguraMapa = mapa.getLargura();
        alturaMapa = mapa.getAltura();
        setBackground(Color.white);
        tamanho = new Dimension(0, 0);
    }

    /**
     * Calcula o tamanho preferencial do painel com base nas dimensões
     * do mapa e no fator de escala.
     *
     * @return tamanho preferencial do painel em pixels
     */
    public Dimension getPreferredSize() {
        return new Dimension(
                larguraMapa * VIEW_SCALING_FACTOR,
                alturaMapa * VIEW_SCALING_FACTOR);
    }

    /**
     * Prepara a imagem intermediária, limpa o desenho anterior e desenha
     * a grade que representa as células do mapa.
     *
     * @return {@code true} se a imagem intermediária foi preparada com sucesso;
     *         {@code false} caso o painel ainda não possua dimensões válidas ou
     *         não seja possível criar a imagem
     */
    public boolean preparePaint() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return false;
        }
        if (!tamanho.equals(getSize())) {
            tamanho = getSize();
            imagemMapa = createImage(
                    tamanho.width,
                    tamanho.height);
            if (imagemMapa == null)
                return false;
            g = imagemMapa.getGraphics();

            xScale = tamanho.width / larguraMapa;
            if (xScale < 1) {
                xScale = VIEW_SCALING_FACTOR;
            }

            yScale = tamanho.height / alturaMapa;
            if (yScale < 1) {
                yScale = VIEW_SCALING_FACTOR;
            }
        }

        g.setColor(Color.white);
        g.fillRect(0, 0, tamanho.width, tamanho.height);
        g.setColor(Color.gray);

        for (int i = 0, x = 0; x < tamanho.width; i++, x = i * xScale) {
            g.drawLine(x, 0, x, tamanho.height - 1);
        }

        for (int i = 0, y = 0; y < tamanho.height; i++, y = i * yScale) {
            g.drawLine(0, y, tamanho.width - 1, y);
        }
        return true;
    }

    /**
     * Desenha uma imagem na célula correspondente às coordenadas informadas.
     *
     * @param x     coordenada horizontal da célula
     * @param y     coordenada vertical da célula
     * @param image imagem que será desenhada
     */
    public void desenharImagem(int x, int y, Image image) {
        g.drawImage(
                image,
                x * xScale + 1,
                y * yScale + 1,
                xScale - 1,
                yScale - 1,
                this);
    }

    /**
     * Desenha a imagem intermediária na superfície do painel.
     *
     * @param g contexto gráfico fornecido pelo Swing para a pintura
     */
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (imagemMapa != null) {
            g.drawImage(imagemMapa, 0, 0, null);
        }
    }

    /**
     * Atualiza o desenho do painel de acordo com os elementos registrados
     * atualmente no mapa.
     */
    public void atualizarMapa() {
        if (!preparePaint())
            return;
        if (imagemMapa == null) {
            return;
        }
        for (int i = 0; i < mapa.getLargura(); i++) {
            for (int j = 0; j < mapa.getAltura(); j++) {
                if (mapa.getJogador(i, j) != null) {
                    Jogador jogador = mapa.getJogador(i, j);
                    Posicao localizacao = jogador.getPosicaoOrigem();
                    desenharImagem(
                            localizacao.getX(),
                            localizacao.getY(),
                            jogador.getImagem());
                } else if (mapa.getParede(i, j) != null) {
                    Parede parede = mapa.getParede(i, j);
                    Posicao localizacao = parede.getPosicaoOrigem();
                    desenharImagem(
                            localizacao.getX(),
                            localizacao.getY(),
                            parede.getImagem());
                } else if (mapa.getLetra(i, j) != null) {
                    Letra letra = mapa.getLetra(i, j);
                    Posicao localizacao = letra.getPosicaoOrigem();
                    desenharImagem(
                            localizacao.getX(),
                            localizacao.getY(),
                            letra.getImagem());
                }
            }
        }

        repaint();
    }

    /**
     * Substitui o mapa exibido pelo painel, recalcula as dimensões preferenciais
     * e atualiza a renderização.
     *
     * @param mapa novo mapa a ser exibido
     */
    public void setMapa(Mapa mapa) {
        this.mapa = mapa;
        larguraMapa = mapa.getLargura();
        alturaMapa = mapa.getAltura();
        setPreferredSize(new Dimension(
                larguraMapa * VIEW_SCALING_FACTOR,
                alturaMapa * VIEW_SCALING_FACTOR));
        revalidate();
        atualizarMapa();
    }
}