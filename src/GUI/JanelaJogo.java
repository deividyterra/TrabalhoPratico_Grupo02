import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JFrame;

public class JanelaJogo extends JFrame {

    private LeitorMapa leitorMapa;
    private Mapa mapa;
    private Jogo jogo;
    private PainelInfo painelInfo;
    private PainelMapa painelMapa;
    private PainelDicas painelDicas;
    private PainelConsole painelConsole;
    private javax.swing.Timer timer;

    public JanelaJogo(LeitorMapa leitorMapa) {

        super("World of Zuul");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        this.leitorMapa = leitorMapa;
        mapa = new Mapa(leitorMapa);
        painelInfo = new PainelInfo();
        painelMapa = new PainelMapa(mapa);
        painelDicas = new PainelDicas();
        painelConsole = new PainelConsole();

        add(painelInfo, BorderLayout.WEST);
        add(painelMapa, BorderLayout.CENTER);
        add(painelDicas, BorderLayout.EAST);
        add(painelConsole, BorderLayout.SOUTH);

        painelConsole.adicionarListenerEntrada(new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                processarEntrada();
            }
        });

        painelConsole.adicionarListenerReiniciar(new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                iniciarNovaPartida();
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        this.iniciarNovaPartida();

        painelMapa.atualizarMapa();
    }
    
    private void iniciarNovaPartida(){

        if (timer != null && timer.isRunning()) { timer.stop(); }
        jogo = new Jogo(leitorMapa);
        mapa = new Mapa(leitorMapa);

        mapa.adicionarItem(jogo.getCacador());
        painelMapa.setMapa(mapa);

        painelConsole.limparHistorico();
        painelConsole.registrarMensagem(jogo.obterBoasVindas());
        painelConsole.setEntradaHabilitada(true);
        painelConsole.setBotaoReiniciarVisivel(false);

        painelInfo.atualizar(jogo.getTentativasRestantes(), jogo.getDurabilidadeChave());

        painelDicas.atualizar(jogo.getDicasEncontradas());
    }

    private void processarEntrada() {
        String linha =painelConsole.lerELimparEntrada();
        if (linha == null || linha.trim().isEmpty()) {
            return;
        }

        String resposta = jogo.processarComando(linha);
        painelConsole.registrarMensagem("> " + linha);
        painelConsole.registrarMensagem(resposta);

        painelInfo.atualizar(jogo.getTentativasRestantes(), jogo.getDurabilidadeChave());
        painelDicas.atualizar(jogo.getDicasEncontradas());

        Cacador cacador = jogo.getCacador();
        Posicao origem = cacador.getPosicaoOrigem();
        Posicao destino = cacador.getPosicaoDestino();

        if(destino != null && !destino.equals(origem)){
            List<Posicao> caminho = mapa.encontrarCaminho(origem, destino);

            if(caminho != null && !caminho.isEmpty()) {
                painelConsole.setEntradaHabilitada(false);
                timer = new javax.swing.Timer(100, new ActionListener() {
                    private int index = 0;

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        if (index < caminho.size()) {
                            Posicao posicaoAtual = caminho.get(index);
                            mapa.removerItem(cacador);
                            cacador.executarAcao(posicaoAtual);
                            mapa.adicionarItem(cacador);
                            painelMapa.atualizarMapa();
                            index++;
                        } else {
                            timer.stop();
                            if(jogo.isTerminado())
                                painelConsole.setBotaoReiniciarVisivel(true);
                            else
                                painelConsole.setEntradaHabilitada(true);
                        }
                    }
                });
                timer.start();
            }
        }
        if(jogo.isTerminado()){
            painelConsole.setEntradaHabilitada(false);
            painelConsole.setBotaoReiniciarVisivel(true);
        }
    }
}
