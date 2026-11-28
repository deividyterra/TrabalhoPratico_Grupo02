# World of Zuul – Caçador de Tesouro
## Documento de Modelagem e Plano de Implementação

Este documento reúne as decisões de projeto, as classes que serão criadas e modificadas (tanto no **World of Zuul** quanto na **GUI**) e a forma como as duas partes serão integradas em um único jogo que roda apenas pela interface gráfica.

**Restrições do enunciado que valem para todo o código**

- Uso de composição/agregação, herança e polimorfismo (variáveis e métodos polimórficos).
- Tratamento de exceção, Javadoc em todas as classes e métodos, e código legível e comentado.
- Gabarito do jogo em arquivo texto, e definição de ambientes e mapa lida de outro arquivo texto.
- **Sem inferência de tipo (`var`) e sem expressões lambda.**
- Entrega: apenas arquivos `.java` e o diagrama UML em PDF, na pasta `TrabalhoPratico_GrupoX`.

---

## 1. Decisões de Projeto

As decisões abaixo foram tomadas durante a fase de modelagem. Cada uma traz o que foi decidido, como funciona e o motivo.

### 1.1 Comandos e leitura da entrada

**D1. A chave mestra é usada de forma explícita, com a sintaxe `usar chave <destino>`**

- *O que é*: o jogador só gasta a chave quando digita, por exemplo, `usar chave corredor`. Ela nunca é usada automaticamente.
- *Como funciona*: o comando `ir <destino>` continua sendo a tentativa normal (consome uma tentativa, e a porta pode estar emperrada). Já `usar chave <destino>` abre a porta independentemente do estado, diminui 1 na durabilidade da chave e **não** consome tentativa.
- *Por quê*: é a forma mais simples de respeitar a regra do enunciado ("a única situação que não altera o número de tentativas é o uso da chave"), sem precisar guardar estado entre comandos (como um "modo chave armada").

**D2. O destino é o resto da linha digitada**

- *O que é*: a segunda "palavra" do comando passa a ser todo o texto depois da palavra de comando. Assim, `ir sala de jantar` tem como destino `sala de jantar`.
- *Como funciona*: o `Analisador` separa a primeira palavra e guarda o restante (sem espaços nas pontas) como argumento do `Comando`. No comando `usar chave sala de jantar`, o argumento é `chave sala de jantar`, e quem separa a palavra `chave` do destino é o `Jogo`.
- *Por quê*: os ambientes têm nomes com várias palavras ("Sala de TV", "Área de Serviço"), e o `Analisador` original só lê duas palavras.

**D3. O comando `explodir` não recebe argumento**

- *O que é*: `explodir` usa a única carga explosiva no ambiente em que o jogador está.
- *Como funciona*: se o ambiente atual tem o tesouro, o jogador vence. Caso contrário, perde. Se o jogador digitar algum argumento junto, o jogo responde com uma pergunta ("Explodir o quê?"), como já ocorre em `sair`.
- *Por quê*: o ambiente alvo é sempre o atual, então um argumento seria redundante.

**D4. A entrada vem da GUI: o `Analisador` recebe a linha digitada**

- *O que é*: o `Analisador` deixa de ler do terminal (`Scanner(System.in)`) e passa a receber a linha de texto já digitada.
- *Como funciona*: o campo de texto da GUI captura o Enter e entrega a linha ao jogo. O fluxo `Analisador` → `Comando` → `Jogo` continua o mesmo, e a `String` devolvida é exibida na GUI.
- *Por quê*: no jogo final não existe terminal, e manter o `Analisador` preserva a separação de responsabilidades do projeto original.

### 1.2 Estrutura do domínio

**D5. `Porta` é uma classe que liga dois ambientes, e cada `Ambiente` guarda um mapa nome → `Porta`**

- *O que é*: as saídas deixam de ser quatro atributos (norte, sul, leste, oeste) e passam a ser um mapa cuja chave é o nome do ambiente vizinho e cujo valor é a `Porta`.
- *Como funciona*: uma mesma `Porta` é registrada nos dois ambientes que ela liga. Ela guarda o estado (funcionando ou emperrada) e sabe abrir normalmente ou com a chave.
- *Por quê*: o mapa da casa e a GUI final identificam as saídas por nome ("Saídas: Sala de Jantar"), e a porta tem estado próprio, o que justifica uma classe.

**D6. `Item` é uma classe abstrata, com as subclasses `Tesouro`, `Dica` e `ChaveMestra`**

- *O que é*: os três tipos de item compartilham uma base e têm comportamentos próprios.
- *Como funciona*: `Item` declara um método abstrato executado quando o jogador descobre o item. Cada subclasse o implementa de um jeito: a `Dica` registra o texto, a `ChaveMestra` entrega a chave ao caçador e o `Tesouro` não faz nada ao entrar, pois está enterrado.
- *Por quê*: atende aos requisitos de herança e polimorfismo de forma natural, e evita `if` por tipo no `Jogo`.

**D7. O `Ambiente` guarda um único `Item` (ou `null`), e o tesouro é um atributo separado**

- *O que é*: cada ambiente tem no máximo uma dica ou a chave mestra. O tesouro é guardado em outro atributo, do tipo `Tesouro`.
- *Como funciona*: o tesouro "enterrado" pode estar no mesmo ambiente de uma dica ou da chave, mas dica e chave nunca dividem o mesmo ambiente. Ao explodir, o jogo só verifica se o ambiente atual tem um tesouro.
- *Por quê*: o tesouro não é "descoberto" ao entrar, e sim recuperado com a explosão. Separá-lo evita misturar duas regras diferentes no mesmo atributo.

**D8. O `Ambiente` guarda um `boolean visitado`**

- *O que é*: a dica ou a chave só são exibidas na **primeira** entrada.
- *Como funciona*: ao entrar, se `visitado` for falso e houver item, o item é descoberto e o ambiente é marcado como visitado. Nas visitas seguintes nada é exibido.
- *Por quê*: é o controle mais simples e fica junto do dado que ele protege.

**D9. O `Cacador` guarda só a chave mestra e a carga explosiva; tentativas e dicas ficam no `Jogo`**

- *O que é*: o caçador representa o que o personagem carrega. O estado global da partida fica com o `Jogo`.
- *Como funciona*: o `Jogo` guarda o número de tentativas restantes e a lista de dicas encontradas, e consulta o `Cacador` para saber se há chave utilizável ou carga.
- *Por quê*: mantém o `Cacador` pequeno e coeso, e deixa as regras de duração do jogo em um só lugar.

**D10. Cada `Porta` sorteia o próprio estado, e o `Jogo` manda todas sortearem**

- *O que é*: a lógica do sorteio mora na `Porta`.
- *Como funciona*: o `Jogo` mantém a lista de todas as portas. No início da partida e após cada tentativa de abrir porta, ele percorre a lista e pede a cada uma que sorteie seu estado.
- *Por quê*: cada objeto cuida do próprio estado (encapsulamento), e o `Jogo` só orquestra.

**D11. As duas dicas podem apontar para o mesmo ambiente X**

- *O que é*: ao sortear o X de cada dica, só se exige que X **não** seja o ambiente do tesouro.
- *Por quê*: o enunciado só impõe que o tesouro não esteja em X, sem exigir X diferentes.

### 1.3 Sorteio, arquivos e exceções

**D12. O `Jogo` sorteia tudo no construtor e a classe `Gabarito` apenas grava**

- *O que é*: o `Jogo` sorteia o número de tentativas (10 a 30), a durabilidade da chave (1 a 10), o ambiente do tesouro, os ambientes da chave e das dicas e o X de cada dica.
- *Como funciona*: depois do sorteio, o `Jogo` entrega os valores ao `Gabarito`, que os grava no arquivo.
- *Por quê*: os valores sorteados alimentam diretamente os objetos do jogo, então não faz sentido sortear em outro lugar.

**D13. O gabarito usa linhas `chave=valor` e só é gravado, nunca relido**

- *O que é*: um arquivo texto com linhas como `tesouro=Cozinha`, `tentativas=13` e `durabilidade=7`.
- *Como funciona*: o arquivo serve como registro do sorteio da partida. As regras do jogo usam os objetos em memória.
- *Por quê*: atende ao requisito do enunciado (gabarito em arquivo texto) sem criar uma segunda fonte de verdade que pudesse ficar fora de sincronia.

**D14. Uma classe para cada arquivo: `Gabarito` e `LeitorMapa`**

- *Por quê*: separa as responsabilidades (um arquivo, uma classe) e tira a manipulação de arquivos do `Jogo` e do `Mapa`.

**D15. O arquivo de mapa/ambientes é único, com uma linha por registro e campos separados por `;`**

- *O que é*: as linhas começam com o tipo do registro: `AMBIENTE`, `PORTA`, `PAREDE` ou `LETRA`.
- *Como funciona*: o mesmo arquivo alimenta o `Jogo` (ambientes e portas) e o `Mapa` da GUI (paredes e letreiros), como exige o enunciado.
- *Por quê*: um arquivo só evita inconsistência entre o desenho do mapa e os ambientes do jogo.

**D16. Tratamento de exceção: `IOException` e `NumberFormatException`, tratadas nos leitores**

- *O que é*: os leitores capturam essas exceções em vez de repassá-las.
- *Como funciona*: arquivo inexistente ou ilegível (`IOException`) é uma falha fatal, e um número inválido em uma linha (`NumberFormatException`) faz a linha ser ignorada, com aviso registrado.
- *Por quê*: concentra o tratamento onde o erro acontece e cumpre o requisito de exceções.

### 1.4 Comunicação entre `Jogo` e GUI

**D17. Os métodos do `Jogo` retornam `String`, e a GUI as exibe**

- *O que é*: o `Jogo` não imprime nada com `System.out`.
- *Como funciona*: o texto da resposta de cada comando volta como `String`. O estado numérico (tentativas, durabilidade, dicas, fim de jogo) é lido pela GUI por getters.
- *Por quê*: separa a lógica da apresentação, e o `Jogo` não precisa conhecer Swing.

**D18. O layout tem painéis separados (Info, Mapa, Dicas e Console), cada um como classe própria**

- *Por quê*: reproduz a Figura 2 do enunciado, e cada painel fica com uma única responsabilidade.

**D19. A animação do jogador usa `javax.swing.Timer`, um passo por tick**

- *O que é*: o jogador anda pelo caminho do A* um passo a cada disparo do `Timer`.
- *Por quê*: o `Thread.sleep` do código base travaria a tela dentro de uma GUI. O `Timer` roda na thread de eventos do Swing e mantém a janela responsiva.
- *Observação*: como não pode haver lambda, o ouvinte do `Timer` será uma classe interna (ou uma classe que implementa `ActionListener`).

**D20. No fim do jogo, a GUI mostra uma mensagem final e um botão para reiniciar**

- *Como funciona*: ao terminar (vitória, derrota ou `sair`), o campo de entrada é desabilitado, a mensagem final é exibida e o botão "Reiniciar" aparece. Ao clicar, um novo `Jogo` é criado, com novo sorteio e novo gabarito, e a GUI volta ao estado inicial.

### 1.5 Classes de GUI e herança

**D21. `Parede`, `Letra` e `Jogador` continuam classes independentes**

- *O que é*: não será criada uma superclasse comum para os elementos desenhados.
- *Consequência*: o desenho em `JanelaSimulacao`/`PainelMapa` continua tendo um bloco para cada tipo de elemento, e essa parte deve ficar bem comentada.

**D22. `Cacador` herda de `Jogador` (GUI)**

- *O que é*: o `Cacador` é um `Jogador` que, além de posição e imagem, leva a chave e a carga explosiva.
- *Como funciona*: o `Mapa` e o painel do mapa continuam tratando o personagem como `Jogador` (variável polimórfica), enquanto o `Jogo` usa os métodos específicos do `Cacador`.
- *Por quê*: junta os dois lados do projeto e satisfaz o requisito de herança.

### 1.6 Organização geral

**D23. Pacote único (default), como no código base**.

**D24. O diagrama UML será feito depois, com Mermaid**, a partir do código pronto, e exportado para PDF para a entrega.

**D25. Código base com possível violação de "sem inferência de tipo / sem lambda"**

- Há `new HashMap<>()`, `new PriorityQueue<>(...)` e `Comparator.comparingInt(No::getCustoF)` no código base. O operador diamante `<>` e a referência a método podem ser interpretados como inferência de tipo ou lambda.
- *Ação proposta*: escrever os tipos explicitamente e criar uma classe `Comparator` própria para os nós do A*, ou confirmar com o professor.

### 1.7 Suposições adotadas (a confirmar)

Pontos que o enunciado deixa em aberto e que este documento assume. Todos podem ser ajustados.

1. **Chave e re-sorteio das portas**: o uso da chave **não** re-sorteia o estado das portas, porque o enunciado só pede o re-sorteio "após cada tentativa de abrir uma porta".
2. **Posição dos itens**: a chave e as duas dicas ficam em três ambientes distintos. O tesouro pode estar em qualquer um dos 9 ambientes, inclusive em um que tenha dica ou chave.
3. **Fim por tentativas**: o jogo termina em derrota assim que as tentativas chegam a zero, mesmo que a última tentativa tenha levado a um novo ambiente.
4. **Ambiente inicial**: o início na Sala de TV conta como primeira entrada. Se um item cair nela, ele é exibido já na mensagem de boas-vindas.
5. **Digitação do destino**: a comparação ignora maiúsculas/minúsculas e acentos (por exemplo, `area de servico` encontra "Área de Serviço").
6. **Falha na leitura do mapa**: se o arquivo de mapa não puder ser lido, a GUI mostra uma mensagem de erro e o programa encerra, pois não há jogo sem mapa.

---

## 2. World of Zuul

### Hierarquias de herança do projeto

```
Item (abstrata)                 Jogador (GUI)
├── Tesouro                     └── Cacador
├── Dica
└── ChaveMestra
```

### 2.1 Classes Adicionadas

#### `Item` (classe abstrata)

- **Função**: base comum de tudo que pode existir dentro de um ambiente.
- **Atributos**: `nome` (texto curto do item).
- **Métodos principais**:
  - `getNome()`.
  - método abstrato executado quando o jogador descobre o item (recebe o `Jogo` para poder atualizar o estado e devolve a `String` com a mensagem a exibir).
- **Relações**: é a superclasse de `Tesouro`, `Dica` e `ChaveMestra`. O `Ambiente` guarda uma referência do tipo `Item`, o que cria uma **variável polimórfica**: o tipo real só é conhecido em tempo de execução.

#### `Tesouro` (estende `Item`)

- **Função**: representa o tesouro enterrado.
- **Atributos**: herda `nome` e pode guardar uma mensagem de recuperação.
- **Métodos principais**:
  - implementação do método abstrato de `Item` sem efeito, já que o tesouro não é descoberto ao entrar.
  - método que devolve o texto de vitória, usado quando o jogador explode no ambiente certo.
- **Relações**: é guardado no atributo `tesouro` do `Ambiente` onde está enterrado. O `Jogo` o consulta no comando `explodir`.

#### `Dica` (estende `Item`)

- **Função**: guarda o texto "O tesouro não está no(a) X".
- **Atributos**: `ambienteExcluido` (nome do ambiente X sorteado, nunca o do tesouro).
- **Métodos principais**:
  - `getTexto()`: monta o texto da dica.
  - implementação do método abstrato: adiciona o texto à lista de dicas do `Jogo` e devolve a mensagem exibida no console.
- **Relações**: é guardada em um `Ambiente`. Seu texto aparece no `PainelDicas` por meio do `Jogo`.

#### `ChaveMestra` (estende `Item`)

- **Função**: abre portas sem consumir tentativa, enquanto tiver durabilidade.
- **Atributos**: `durabilidade` (inteiro entre 1 e 10).
- **Métodos principais**:
  - `getDurabilidade()`.
  - `estaUtilizavel()`: informa se ainda há durabilidade.
  - `usar()`: diminui 1 da durabilidade.
  - implementação do método abstrato: entrega a chave ao `Cacador` e informa a durabilidade encontrada.
- **Relações**: depois de descoberta, passa a ser referenciada pelo `Cacador` (e deixa de existir no `Ambiente` como item a descobrir).

#### `Porta`

- **Função**: representa a passagem entre dois ambientes, com estado próprio.
- **Atributos**: os dois `Ambiente`s ligados e o estado (funcionando ou emperrada).
- **Métodos principais**:
  - `getOutroLado(Ambiente origem)`: devolve o ambiente do lado oposto.
  - `sortearEstado()`: sorteia novamente o estado.
  - `tentarAbrir()`: informa se a porta abre agora, consultando o estado.
  - `abrirComChave()`: abre sempre, ignorando o estado.
- **Relações**: é registrada nos dois ambientes que liga (agregação) e a lista completa é mantida pelo `Jogo`.

#### `Cacador` (estende `Jogador` da GUI)

- **Função**: o personagem do jogo. Além de posição e imagem (herdadas), carrega a chave e a carga explosiva.
- **Atributos**: `chave` (uma `ChaveMestra`, ou `null` se ainda não encontrou) e `cargaExplosiva` (disponível ou já usada).
- **Métodos principais**:
  - `temChave()` e `getChave()`.
  - `receberChave(ChaveMestra)`.
  - `temCarga()` e `usarCarga()`.
- **Relações**: o construtor chama o construtor de `Jogador`, passando a posição inicial (Sala de TV). O `Jogo` guarda o `Cacador` e o `Mapa` o enxerga como `Jogador`.

#### `Gabarito`

- **Função**: gravar em arquivo texto o resultado do sorteio da partida.
- **Métodos principais**: um método de gravação que recebe os valores sorteados e escreve as linhas `chave=valor`.
- **Conteúdo gravado (proposta)**: ambiente do tesouro, número de tentativas, durabilidade da chave, ambiente da chave, ambiente de cada dica e o X de cada dica. Exemplo:

```
tesouro=Cozinha
tentativas=13
durabilidade=7
localChave=Quarto 2
localDica1=Sala de Jantar
dica1NaoEsta=WC 1
localDica2=Corredor
dica2NaoEsta=Cozinha
```

- **Exceção**: trata `IOException` ao gravar. Em caso de falha, avisa sem interromper a partida, já que o jogo não depende da leitura do arquivo.

#### `LeitorMapa`

- **Função**: ler o arquivo de mapa/ambientes e entregar os dados para os dois lados do projeto: `Jogo` (ambientes e portas) e `Mapa` (paredes e letras).
- **Formato do arquivo (uma linha por registro, campos separados por `;`)**:

```
AMBIENTE;Sala de TV;4;14
AMBIENTE;Sala de Jantar;4;10
PORTA;Sala de TV;Sala de Jantar
PAREDE;0;0
LETRA;1;2;Q
```

  - `AMBIENTE`: nome e coordenadas do ponto de referência (centro do cômodo).
  - `PORTA`: os nomes dos dois ambientes ligados (uma linha por porta, vale nos dois sentidos).
  - `PAREDE`: coordenadas de cada tijolo.
  - `LETRA`: coordenadas e caractere de cada letra do letreiro.
- **Conjunto de portas esperado** (inferido das lacunas nas paredes do mapa atual): Corredor liga com Quarto 1, Quarto 2, WC 1, WC 2, Sala de Jantar e Cozinha. Sala de Jantar liga com Sala de TV, e Cozinha liga com Área de Serviço. Total de 9 ambientes e 8 portas.
- **Métodos principais**:
  - `carregar(String caminho)`: lê o arquivo.
  - getters para ambientes (nome → posição), portas (pares de nomes), paredes e letras.
  - indicação de sucesso e mensagem de erro.
- **Exceções**: `IOException` (arquivo ausente/ilegível) é fatal. `NumberFormatException` (número inválido em uma linha) ignora a linha e registra um aviso. Linhas em branco ou iniciadas por `#` são ignoradas.

### 2.2 Classes Modificadas

#### `Ambiente`

- **Remover**: os quatro atributos de direção (`saidaNorte`, `saidaSul`, `saidaLeste`, `saidaOeste`), os getters por direção, `ajustarSaidas` e `getSaida(String direcao)` por direção. Isso desfaz parte das correções anteriores, e é esperado: o enunciado identifica as saídas por nome.
- **Adicionar**:
  - `nome` (ex: "Sala de TV"), além da `descricao` que já existe.
  - `posicao`: ponto de referência no mapa (usado pela GUI para animar o movimento).
  - mapa nome do vizinho → `Porta`.
  - `Item` (ou `null`), `Tesouro` (ou `null`) e `visitado`.
- **Novos métodos**: adicionar porta, obter porta pelo nome do destino, obter os nomes das saídas (para "Saídas: ..."), definir e obter item e tesouro, e um método de entrada no ambiente que descobre o item na primeira visita.
- **Mantido**: o conceito de `getDescricao()`.

#### `Jogo`

- **Remover**: o loop `jogar()` com terminal e os `System.out`. Todos os métodos passam a devolver `String`.
- **Adicionar atributos**: tentativas restantes, lista de dicas encontradas, o `Cacador`, a lista de todas as `Porta`s, o `Random`, o indicador de fim de jogo e se foi vitória.
- **Construtor**: recebe os dados do `LeitorMapa`, cria os ambientes e as portas, sorteia tudo (D12), chama o `Gabarito` e posiciona o `Cacador` na Sala de TV.
- **Métodos públicos principais**:
  - mensagem de boas-vindas.
  - `processarComando(String linha)`: recebe a linha, usa o `Analisador` e devolve o texto da resposta.
  - getters: tentativas restantes, durabilidade da chave (ou indicação de que não há chave), dicas encontradas, ambiente atual, se terminou e se venceu, e o `Cacador`.
- **Regras nos comandos**:
  - `ir`: se não há porta para o destino, "Não há passagem!" sem custo. Se há, consome 1 tentativa, usa `tentarAbrir()` e re-sorteia todas as portas. Se a porta abre, o `Cacador` muda de ambiente e o ambiente é "entrado" (D8).
  - `usar chave`: sem chave ou com durabilidade zero, mensagem de erro sem custo. Com chave e porta existente, usa `abrirComChave()`, diminui a durabilidade, não consome tentativa e não re-sorteia as portas.
  - `explodir`: usa a carga. Se o ambiente atual tem o tesouro, vitória. Senão, derrota.
  - `ajuda` e `sair`: devolvem texto e, no `sair`, encerram a partida.
  - Tentativas em zero sem vitória: derrota.
- **Reaproveitado das correções anteriores**: `exibirLocalizacaoAtual` (agora devolve `String`) e `getComandosValidos` via `Analisador`.

#### `Analisador`

- **Remover**: o `Scanner(System.in)` e o prompt `>` impresso no terminal.
- **Modificar**: `pegarComando` passa a receber a linha digitada. A primeira palavra é o comando e todo o restante (sem espaços nas pontas) é o argumento.
- **Mantido**: `getComandosValidos()` como método repassador.

#### `Comando`

- **Modificar**: o atributo e os métodos da "segunda palavra" passam a representar o **argumento** (resto da linha), por exemplo `getArgumento()` e `temArgumento()`, com Javadoc atualizado.
- **Mantido**: `getPalavraDeComando()` e `ehDesconhecido()`.

#### `PalavrasComando`

- **Modificar**: o vetor de comandos válidos passa a conter `ir`, `usar`, `explodir`, `ajuda` e `sair`.

#### `Programa`

- **Modificar**: deixa de chamar `jogo.jogar()`. Passa a ser o ponto de partida do jogo completo: cria o `LeitorMapa`, carrega o arquivo e abre a janela principal (D4, D18). Detalhes na seção 4.

> As classes `Principal` e `Simulacao` do código da GUI deixam de existir nessa forma. Ver seção 3.2.

---