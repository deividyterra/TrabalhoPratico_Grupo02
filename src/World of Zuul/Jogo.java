import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Essa eh a classe principal da aplicacao "World of Zuul".
 * "World of Zuul" eh um jogo de aventura simples, baseado em texto.
 *
 * Esta classe cria e inicializa o mapa, os ambientes, as portas, o cacador,
 * os sorteios iniciais e o gabarito. Tambem avalia e executa os comandos
 * digitados pelo jogador, servindo de ponte com a interface grafica (GUI).
 *
 * @author  Michael Kölling and David J. Barnes (traduzido por Julio Cesar Alves)
 * @version 2011.07.31 (2016.02.01)
 */
public class Jogo {
    private Analisador analisador;
    private Ambiente ambienteAtual;
    private Cacador cacador;
    private List<Porta> portas;
    private List<String> dicasEncontradas;
    private int tentativasRestantes;
    private Random sorteador;
    private boolean terminado;
    private boolean venceu;

    /**
     * Cria o jogo e inicializa seu mapa interno, portas, cacador,
     * sorteios iniciais (tentativas, durabilidade da chave, tesouro e dicas)
     * e o arquivo de gabarito.
     *
     * @param leitorMapa Leitor ja carregado contendo os ambientes e portas do mapa.
     */
    public Jogo(LeitorMapa leitorMapa) {
        this.analisador = new Analisador();
        this.portas = new ArrayList<Porta>();
        this.dicasEncontradas = new ArrayList<String>();
        this.sorteador = new Random();
        this.terminado = false;
        this.venceu = false;

        // 1. Criar ambientes em um mapa temporario
        Map<String, Ambiente> mapaAmbientes = new LinkedHashMap<String, Ambiente>();
        for (Map.Entry<String, Posicao> entrada : leitorMapa.getAmbientes().entrySet()) {
            String nome = entrada.getKey();
            Posicao posicao = entrada.getValue();
            Ambiente ambiente = new Ambiente(nome, "em " + nome, posicao);
            mapaAmbientes.put(nome, ambiente);
        }

        // Criar portas, registrar nos dois ambientes ligados e adicionar a lista
        for (String[] ligacao : leitorMapa.getPortas()) {
            Ambiente ambA = mapaAmbientes.get(ligacao[0]);
            Ambiente ambB = mapaAmbientes.get(ligacao[1]);

            if (ambA != null && ambB != null) {
                Porta porta = new Porta(ambA, ambB);
                ambA.adicionarSaida(ambB.getNome(), porta);
                ambB.adicionarSaida(ambA.getNome(), porta);
                portas.add(porta);
            }
        }

        // 2. Definir inicio
        this.ambienteAtual = mapaAmbientes.get(LeitorMapa.AMBIENTE_INICIAL);
        this.cacador = new Cacador(ambienteAtual.getPosicao());

        // 3. Realizar os sorteios iniciais
        this.tentativasRestantes = 10 + sorteador.nextInt(21); // 10 a 30 (inclusive)

        int durabilidade = ChaveMestra.DURABILIDADE_MINIMA
                + sorteador.nextInt(ChaveMestra.DURABILIDADE_MAXIMA - ChaveMestra.DURABILIDADE_MINIMA + 1);

        List<Ambiente> listaAmbientes = new ArrayList<Ambiente>(mapaAmbientes.values());

        // Sorteia o ambiente do Tesouro
        Ambiente ambienteTesouro = listaAmbientes.get(sorteador.nextInt(listaAmbientes.size()));
        ambienteTesouro.setTesouro(new Tesouro());

        // Sorteia 3 ambientes distintos entre si para Chave Mestra e duas Dicas
        Collections.shuffle(listaAmbientes, sorteador);
        Ambiente localChave = listaAmbientes.get(0);
        Ambiente localDica1 = listaAmbientes.get(1);
        Ambiente localDica2 = listaAmbientes.get(2);

        localChave.setItem(new ChaveMestra(durabilidade));

        // Lista de ambientes diferentes do tesouro para sortear o alvo X de cada dica
        List<Ambiente> ambientesSemTesouro = new ArrayList<Ambiente>();
        for (Ambiente amb : listaAmbientes) {
            if (!amb.getNome().equals(ambienteTesouro.getNome())) {
                ambientesSemTesouro.add(amb);
            }
        }

        Collections.shuffle(ambientesSemTesouro, sorteador);
        Ambiente dica1NaoEsta = ambientesSemTesouro.get(0);
        Ambiente dica2NaoEsta = ambientesSemTesouro.get(1);

        localDica1.setItem(new Dica(dica1NaoEsta.getNome()));
        localDica2.setItem(new Dica(dica2NaoEsta.getNome()));

        // 4. Gravar o gabarito
        Gabarito gabarito = new Gabarito();
        gabarito.definir("tesouro", ambienteTesouro.getNome());
        gabarito.definir("tentativas", tentativasRestantes);
        gabarito.definir("durabilidade", durabilidade);
        gabarito.definir("localChave", localChave.getNome());
        gabarito.definir("localDica1", localDica1.getNome());
        gabarito.definir("dica1NaoEsta", dica1NaoEsta.getNome());
        gabarito.definir("localDica2", localDica2.getNome());
        gabarito.definir("dica2NaoEsta", dica2NaoEsta.getNome());
        gabarito.gravar();
    }

    // =========================================================================
    // Metodos publicos (ponte com os Items e com a GUI)
    // =========================================================================

    /**
     * Registra uma nova dica encontrada pelo jogador.
     *
     * @param textoDica O texto da dica descoberta.
     */
    public void adicionarDica(String textoDica) {
        dicasEncontradas.add(textoDica);
    }

    /**
     * Retorna a instancia do cacador controlado pelo jogador.
     *
     * @return A instancia do cacador.
     */
    public Cacador getCacador() {
        return cacador;
    }

    /**
     * Retorna o numero de tentativas restantes para abrir portas.
     *
     * @return Quantidade de tentativas restantes.
     */
    public int getTentativasRestantes() {
        return tentativasRestantes;
    }

    /**
     * Retorna a lista de dicas ja encontradas pelo jogador.
     *
     * @return Lista com os textos das dicas encontradas.
     */
    public List<String> getDicasEncontradas() {
        return dicasEncontradas;
    }

    /**
     * Retorna o ambiente em que o jogador se encontra atualmente.
     *
     * @return O ambiente atual.
     */
    public Ambiente getAmbienteAtual() {
        return ambienteAtual;
    }

    /**
     * Indica se a partida ja foi encerrada.
     *
     * @return {@code true} se a partida terminou, {@code false} caso contrario.
     */
    public boolean isTerminado() {
        return terminado;
    }

    /**
     * Indica se o jogador venceu a partida.
     *
     * @return {@code true} se o jogador venceu, {@code false} caso contrario.
     */
    public boolean isVenceu() {
        return venceu;
    }

    /**
     * Retorna a durabilidade atual da chave mestra do cacador.
     *
     * @return A durabilidade da chave, ou {@code -1} se o cacador ainda nao a encontrou.
     */
    public int getDurabilidadeChave() {
        if (cacador.temChave()) {
            return cacador.getChave().getDurabilidade();
        }
        return -1;
    }

    /**
     * Retorna a mensagem inicial de boas-vindas, a localizacao atual
     * e o resultado da primeira visita ao ambiente inicial.
     *
     * @return Texto de abertura do jogo.
     */
    public String obterBoasVindas() {
        StringBuilder texto = new StringBuilder();
        texto.append("Bem-vindo ao Mundo de Zuul!\n");
        texto.append("Voce eh um cacador de tesouros em uma casa mal-assombrada.\n");
        texto.append("Digite 'ajuda' se voce precisar de ajuda.\n\n");
        texto.append(exibirLocalizacaoAtual());

        String descoberta = ambienteAtual.aoEntrar(this);
        if (descoberta != null && !descoberta.isEmpty()) {
            texto.append("\n").append(descoberta);
        }

        return texto.toString();
    }

    /**
     * Recebe a linha digitada pelo usuario, interpreta o comando e retorna
     * a resposta correspondente. Caso a partida ja tenha terminado, retorna
     * um aviso de encerramento.
     *
     * @param linha Texto digitado pelo jogador.
     * @return Mensagem resultante da execucao do comando.
     */
    public String processarComando(String linha) {
        if (terminado) {
            return "A partida ja acabou. Reinicie o jogo para jogar novamente.";
        }

        Comando comando = analisador.pegarComando(linha);

        if (comando.ehDesconhecido()) {
            return "Eu nao entendi o que voce disse...";
        }

        String palavraDeComando = comando.getPalavraDeComando();
        if (palavraDeComando.equals("ir")) {
            return irParaAmbiente(comando);
        } else if (palavraDeComando.equals("usar")) {
            return usarChave(comando);
        } else if (palavraDeComando.equals("explodir")) {
            return explodir(comando);
        } else if (palavraDeComando.equals("ajuda")) {
            return obterAjuda();
        } else if (palavraDeComando.equals("sair")) {
            return sair(comando);
        }

        return "Eu nao entendi o que voce disse...";
    }

    // =========================================================================
    // Regras dos comandos (metodos privados)
    // =========================================================================

    /**
     * Executa o comando {@code ir <destino>}. Consome uma tentativa ao tentar
     * abrir uma porta existente, re-sorteia todas as portas do mapa e verifica
     * se as tentativas acabaram.
     *
     * @param comando O comando contendo o nome do ambiente de destino.
     * @return Mensagem com o resultado da movimentacao ou erro.
     */
    private String irParaAmbiente(Comando comando) {
        if (!comando.temArgumento()) {
            return "Ir para onde?";
        }

        String destino = comando.getArgumento();
        Porta porta = ambienteAtual.getPorta(destino);

        if (porta == null) {
            return "Não há passagem!";
        }

        tentativasRestantes--;
        boolean abriu = porta.tentarAbrir();
        reSortearPortas();

        StringBuilder resposta = new StringBuilder();

        if (abriu) {
            ambienteAtual = porta.getOutroLado(ambienteAtual);
            cacador.setPosicaoDestino(ambienteAtual.getPosicao());
            resposta.append(exibirLocalizacaoAtual());

            String descoberta = ambienteAtual.aoEntrar(this);
            if (descoberta != null && !descoberta.isEmpty()) {
                resposta.append("\n").append(descoberta);
            }
        } else {
            resposta.append("A porta para ").append(destino).append(" estava emperrada!");
        }

        if (tentativasRestantes <= 0 && !terminado) {
            terminado = true;
            venceu = false;
            resposta.append("\n\nSuas tentativas acabaram! Voce perdeu o jogo.");
        }

        return resposta.toString();
    }

    /**
     * Executa o comando {@code usar chave <destino>}. Abre a porta indicada
     * usando a chave mestra sem consumir tentativas e sem re-sortear as portas.
     *
     * @param comando O comando contendo o item ("chave") e o destino.
     * @return Mensagem com o resultado do uso da chave ou orientacao de erro.
     */
    private String usarChave(Comando comando) {
        if (!comando.temArgumento()) {
            return "Uso incorreto. Tente: usar chave <destino>";
        }

        String argumento = comando.getArgumento().trim();
        String[] partes = argumento.split("\\s+", 2);

        if (partes.length < 2 || !partes[0].equalsIgnoreCase("chave") || partes[1].trim().isEmpty()) {
            return "Uso incorreto. Tente: usar chave <destino>";
        }

        if (!cacador.temChaveUtilizavel()) {
            return "Voce nao possui uma chave mestra ou ela ja quebrou!";
        }

        String destino = partes[1].trim();
        Porta porta = ambienteAtual.getPorta(destino);

        if (porta == null) {
            return "Não há passagem!";
        }

        porta.abrirComChave();
        cacador.getChave().usar();

        ambienteAtual = porta.getOutroLado(ambienteAtual);
        cacador.setPosicaoDestino(ambienteAtual.getPosicao());

        StringBuilder resposta = new StringBuilder();
        resposta.append("Voce usou a chave mestra para abrir a porta.\n");
        resposta.append(exibirLocalizacaoAtual());

        String descoberta = ambienteAtual.aoEntrar(this);
        if (descoberta != null && !descoberta.isEmpty()) {
            resposta.append("\n").append(descoberta);
        }

        return resposta.toString();
    }

    /**
     * Executa o comando {@code explodir}. Consome a carga explosiva do cacador,
     * encerra a partida e define vitoria ou derrota conforme a presenca do
     * tesouro no ambiente atual.
     *
     * @param comando O comando digitado pelo jogador.
     * @return Mensagem de vitoria, derrota ou erro de uso.
     */
    private String explodir(Comando comando) {
        if (comando.temArgumento()) {
            return "Explodir o quê?";
        }

        if (!cacador.usarCarga()) {
            return "Voce ja usou sua unica carga explosiva!";
        }

        terminado = true;

        if (ambienteAtual.temTesouro()) {
            venceu = true;
            return ambienteAtual.getTesouro().getMensagemRecuperacao()
                    + "\nParabens! Voce encontrou o tesouro e venceu o jogo!";
        } else {
            venceu = false;
            return "BUM! Voce detonou a carga, mas o tesouro nao estava aqui. Voce perdeu o jogo!";
        }
    }

    /**
     * Executa o comando {@code ajuda}, listando os comandos validos do jogo.
     *
     * @return Texto de ajuda com os comandos disponiveis.
     */
    private String obterAjuda() {
        return "Voce esta explorando a casa em busca do tesouro.\n"
                + "Suas palavras de comando sao:\n"
                + analisador.getComandosValidos();
    }

    /**
     * Executa o comando {@code sair}. Encerra a partida caso nao haja argumento.
     *
     * @param comando O comando digitado pelo jogador.
     * @return Mensagem de despedida ou aviso de uso incorreto.
     */
    private String sair(Comando comando) {
        if (comando.temArgumento()) {
            return "Sair o quê?";
        }
        terminado = true;
        venceu = false;
        return "Obrigado por jogar. Ate mais!";
    }

    /**
     * Re-sorteia o estado (funcionando ou emperrada) de todas as portas do mapa.
     */
    private void reSortearPortas() {
        for (Porta porta : portas) {
            porta.sortearEstado();
        }
    }

    /**
     * Monta o texto com a descricao da localizacao atual e suas saidas disponiveis.
     *
     * @return String formatada com o ambiente atual e suas saidas.
     */
    private String exibirLocalizacaoAtual() {
        return "Voce esta " + ambienteAtual.getDescricao() + ".\n"
                + "Saidas: " + ambienteAtual.getSaidas();
    }
}