# Caça ao Tesouro na Casa Mal-Assombrada

Jogo de aventura em Java, feito a partir do _World of Zuul_, com interface gráfica
em Swing. Trabalho prático de Práticas de Programação Orientada a Objetos (UFLA).

**Grupo 2:** Eduardo Vilas Boas Rezende, Gabriel Pirassoli, Deividy Terra

---

## 1. Sobre o jogo

Você é um caçador de tesouros dentro de uma casa abandonada. Em algum cômodo
há um tesouro enterrado, e a única forma de pegá-lo é detonar a sua única
carga explosiva exatamente em cima dele.

O problema é que a casa é mal-assombrada: as portas às vezes emperram. Cada
vez que você tenta abrir uma porta, gasta uma tentativa, e o estado de todas
as portas é sorteado de novo. Quando as tentativas acabam, o jogo termina.

Para ajudar, a casa guarda:

- **duas dicas**, que dizem em qual cômodo o tesouro _não_ está;
- **uma chave mestra**, que abre qualquer porta sem gastar tentativa, mas
  quebra depois de algumas vezes (a durabilidade é sorteada).

Você vence se explodir a carga no cômodo certo. Perde se explodir no cômodo
errado ou se ficar sem tentativas. O jogo começa sempre na Sala de TV; o
número de tentativas, a durabilidade da chave e a posição do tesouro, das dicas
e da chave mudam a cada partida.

## 2. Como compilar e executar

Precisa do JDK 8 ou superior. Dentro da pasta `src/`:

```bash
mkdir out
javac -encoding UTF-8 -d out GUI/*.java "World of Zuul"/*.java
cp -r GUI/Imagens out/Imagens
cp mapa.txt out/
cd out
java Programa
```

Dois cuidados:

- o `mapa.txt` precisa estar na pasta de onde o programa é executado;
- as imagens são carregadas como `/Imagens/...`, então a pasta `Imagens` tem
  que estar na raiz do classpath (por isso o `cp -r` acima).

Em IDE (Eclipse, IntelliJ, BlueJ), basta importar a pasta `src/`, marcar
`GUI/Imagens` como recurso e rodar a classe `Programa`.

O `gabarito.txt` é criado sozinho na pasta de execução a cada partida.

## 3. Como jogar

Digite os comandos no campo de texto, na parte de baixo da janela, e aperte Enter.

| Comando                 | O que faz                                                                                                            |
| ----------------------- | -------------------------------------------------------------------------------------------------------------------- |
| `ir <ambiente>`         | Tenta abrir a porta para o ambiente. Gasta 1 tentativa, mesmo que a porta esteja emperrada. Ex.: `ir Sala de Jantar` |
| `usar chave <ambiente>` | Atravessa a porta com a chave mestra. Não gasta tentativa, mas gasta 1 de durabilidade.                              |
| `explodir`              | Detona a carga no ambiente atual e encerra a partida.                                                                |
| `ajuda`                 | Mostra os comandos disponíveis.                                                                                      |
| `sair`                  | Encerra a partida.                                                                                                   |

O nome do ambiente não diferencia maiúsculas de minúsculas nem acentos:
`ir area de servico` funciona.

### A janela

- **Esquerda:** tentativas restantes e durabilidade da chave.
- **Centro:** mapa da casa. O caçador anda até o cômodo de destino seguindo o
  caminho calculado pelo algoritmo A\*.
- **Direita:** dicas já encontradas.
- **Embaixo:** histórico de mensagens e campo de comando. Ao fim da partida
  aparece o botão **Reiniciar**.

Dicas e chave só aparecem na primeira vez que o caçador entra no cômodo onde
elas estão.

## 4. Arquivos de texto

### `mapa.txt`

Descreve a casa. Um único arquivo serve às duas metades do projeto: o `Jogo`
usa os ambientes e as portas, e o `Mapa` da GUI usa as paredes e as letras dos
letreiros. Cada linha é um registro com campos separados por `;`. Linhas em
branco ou começadas por `#` são ignoradas.

| Registro   | Formato             | Significado                                    |
| ---------- | ------------------- | ---------------------------------------------- |
| `AMBIENTE` | `AMBIENTE;nome;x;y` | um cômodo e sua posição no mapa                |
| `PORTA`    | `PORTA;nomeA;nomeB` | porta ligando dois cômodos (nos dois sentidos) |
| `PAREDE`   | `PAREDE;x;y`        | um tijolo de parede                            |
| `LETRA`    | `LETRA;x;y;c`       | uma letra do letreiro                          |

Se uma linha tiver número inválido ou campos faltando, ela é ignorada e fica
registrada como aviso. Se o arquivo não existir, não puder ser lido, não tiver
a "Sala de TV" ou tiver uma porta ligando cômodos que não existem, o programa
mostra uma caixa de erro ao abrir.

### `gabarito.txt`

Gravado no início de cada partida em formato `chave=valor`. Serve para
conferir o resultado dos sorteios:

```
tesouro=Cozinha
tentativas=13
durabilidade=7
localChave=Quarto 1
localDica1=WC 2
dica1NaoEsta=Sala de TV
localDica2=Sala de Jantar
dica2NaoEsta=Cozinha
```

O jogo só escreve esse arquivo; as regras funcionam com os objetos em memória.

## 5. Estrutura do código

O código está em duas pastas, que são compiladas juntas: `World of Zuul/` (regras)
e `GUI/` (janela e mapa).

### `World of Zuul/`

| Classe                                     | Papel                                                                                      |
| ------------------------------------------ | ------------------------------------------------------------------------------------------ |
| `Programa`                                 | Ponto de entrada. Lê o mapa e abre a janela.                                               |
| `Jogo`                                     | Cria ambientes e portas, faz os sorteios, executa os comandos e decide vitória ou derrota. |
| `Ambiente`                                 | Um cômodo: nome, posição, saídas, item e tesouro. Lembra se já foi visitado.               |
| `Porta`                                    | Liga dois ambientes e guarda se está emperrada.                                            |
| `Item`                                     | Classe abstrata de tudo que pode ser achado num cômodo.                                    |
| `Dica`, `ChaveMestra`, `Tesouro`           | Tipos de item.                                                                             |
| `Cacador`                                  | O personagem. Carrega a chave (se achou) e a carga explosiva.                              |
| `Analisador`, `Comando`, `PalavrasComando` | Transformam o texto digitado em um comando.                                                |
| `LeitorMapa`                               | Lê o `mapa.txt`.                                                                           |
| `Gabarito`                                 | Grava o `gabarito.txt`.                                                                    |

### `GUI/`

| Classe                                                     | Papel                                                            |
| ---------------------------------------------------------- | ---------------------------------------------------------------- |
| `JanelaJogo`                                               | Janela principal. Liga o `Jogo` aos painéis e anima o movimento. |
| `PainelMapa`, `PainelInfo`, `PainelDicas`, `PainelConsole` | Os quatro painéis da janela.                                     |
| `Mapa`                                                     | Guarda onde estão paredes, letras e o jogador.                   |
| `ElementoMapa`                                             | Classe abstrata de qualquer coisa desenhada no mapa.             |
| `Jogador`, `Parede`, `Letra`                               | Elementos do mapa.                                               |
| `Posicao`                                                  | Coordenada (x, y).                                               |
| `HeuristicaAEstrela`, `No`                                 | Busca de caminho com A\* e distância de Manhattan.               |

### O que acontece quando o jogador digita um comando

1. A `JanelaJogo` entrega o texto ao `Jogo`.
2. O `Jogo` usa o `Analisador` para obter um `Comando` e executa a regra correspondente.
3. Se o caçador mudou de cômodo, o `Mapa` calcula o caminho com A\* e a janela anima o deslocamento.
4. As mensagens, as tentativas, a durabilidade e as dicas na tela são atualizadas.

## 6. Decisões de design

**Itens polimórficos.** O `Ambiente` guarda uma referência do tipo `Item` e, ao
ser visitado pela primeira vez, chama `aoDescobrir(jogo)`. Cada subclasse faz
algo diferente: `Dica` registra o texto no jogo, `ChaveMestra` entrega a chave
ao caçador e `Tesouro` não faz nada, porque está enterrado. Assim, o `Ambiente`
não precisa saber qual item tem.

**O tesouro fica separado dos itens.** Como ele só aparece com a explosão e não
na visita ao cômodo, o `Ambiente` o guarda num atributo próprio.

**Uma porta, dois ambientes.** A mesma instância de `Porta` é registrada nos
dois cômodos que ela liga, e `getOutroLado` diz para onde ela leva. O `Jogo`
mantém a lista de todas as portas para re-sortear o estado delas de uma vez.

**`Cacador` herda de `Jogador`.** O `Jogador` da GUI já tem posição, imagem e
destino. O `Cacador` só acrescenta o que é regra do jogo (chave e carga).

**Regras de comando em métodos privados do `Jogo`.** A GUI só chama
`processarComando`, `obterBoasVindas` e alguns getters, sem conhecer os detalhes
de cada comando.

**`Analisador` como intermediário.** O `Jogo` não conversa com `PalavrasComando`
diretamente, o que diminui o acoplamento.

**Dados fora do código.** Ambientes, portas, paredes e letreiros ficam no
`mapa.txt`. Mudar a casa não exige recompilar.

**Erros de arquivo tratados onde acontecem.** `LeitorMapa` e `Gabarito`
capturam `IOException` e guardam uma mensagem de erro que a interface pode
mostrar. No `LeitorMapa`, um número inválido (`NumberFormatException`) só
descarta a linha problemática.

## 7. Orientação a objetos no projeto

- **Herança:** `Item` → `Dica`, `ChaveMestra`, `Tesouro`; `ElementoMapa` →
  `Jogador`, `Parede`, `Letra`; `Jogador` → `Cacador`; `JFrame` e `JPanel` nas
  classes da janela.
- **Polimorfismo:** `Item.aoDescobrir(...)` (descrito acima) e `No`, que
  implementa `Comparable<No>` para ser ordenado pela fila de prioridade do A\*.
- **Composição e agregação:** `Jogo` é composto por `Analisador`, `Cacador` e
  pelas `Porta`s; `Ambiente` agrega portas e item; `JanelaJogo` é composta
  pelos painéis; `Mapa` é composto pelas matrizes de elementos.

## 8. Documentação

O código usa comentários Javadoc. Para gerar a documentação em HTML, dentro de `src/`:

```bash
javadoc -encoding UTF-8 -charset UTF-8 -d doc GUI/*.java "World of Zuul"/*.java
```

O diagrama de classes está em `diagrama_classes.pdf`.
