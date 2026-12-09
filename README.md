# Platinador

Programa em Java para acompanhar as conquistas dos meus jogos da Steam. Quando faço todas as conquistas de um jogo, ele fica **platinado** (100%).

Você pesquisa o jogo pelo nome, o programa traz a lista de conquistas da Steam e você vai marcando as que já fez. Ele mostra quantas faltam e a porcentagem de cada jogo.

## Por que esse projeto existe

Quando eu tento platinar um jogo, acabo usando várias coisas ao mesmo tempo: a Steam para ver as conquistas, um site de guia para saber como fazer cada uma e a cabeça para lembrar o que já fiz. O Platinador junta tudo isso num lugar só:

- a lista dos meus jogos, com a porcentagem de cada um e quais já platinei
- as conquistas de cada jogo, puxadas direto da Steam, para marcar as que fiz
- o guia de cada conquista a um clique
- o jogo marcado como "Zerado", separado das conquistas

Também foi um jeito de praticar Java com um projeto meu: classes e objetos, telas com Swing, leitura e escrita de arquivos e busca de dados na internet.

## Tecnologias

- **Java 21**
- **Swing**, a biblioteca de telas do próprio Java, com o visual escuro do [FlatLaf](https://www.formdev.com/flatlaf/)
- **Páginas públicas da Steam** para buscar jogos e conquistas (não precisa de conta nem de chave)
- **Arquivos de texto** para salvar tudo (sem banco de dados)

## O que faz

- Pesquisa o jogo na Steam enquanto você digita e já traz todas as conquistas (em português quando o jogo tem tradução)
- Marca as conquistas feitas e mostra quantas faltam
- Marcar "Zerado" conta o jogo como 100%; desmarcando, volta para as conquistas que eu tinha feito
- Botão "Abrir guia": abre no navegador o guia da conquista selecionada no [Steam Achievement Guide](https://steamachievementguide.app)
- Também dá para adicionar ou apagar conquistas na mão
- Apaga jogos
- Salva tudo na pasta `dados`

Já vem com GTA V, Terraria e Subnautica de exemplo.

## Estrutura

```
platinador/
├── src/                  código
├── dados/
│   ├── jogos.txt         lista de jogos
│   └── conquistas/       um arquivo por jogo
├── lib/
│   └── flatlaf-3.8.jar   visual escuro
└── icone.png             ícone da janela
```

Arquivos em `src`:

- `Principal.java`: abre o programa
- `Janela.java`: a janela; troca entre as duas telas e tem o botão Voltar
- `TelaJogos.java`: lista de jogos, busca e botões de adicionar e apagar
- `TelaConquistas.java`: conquistas de um jogo, onde você marca as feitas
- `Jogo.java` e `Conquista.java`: guardam os dados e calculam a porcentagem
- `Arquivo.java`: salva e carrega os arquivos de texto
- `Steam.java`: busca jogos e conquistas na Steam
- `Tema.java`: cores e fontes

## Como funciona

### Busca na Steam

A classe `Steam.java` usa duas páginas públicas:

1. **A busca da loja**, que devolve o nome e o número (id) de cada jogo. É ela que mostra as opções enquanto você digita.
2. **A página de conquistas do jogo**, de onde o programa tira o nome, a descrição e o código de cada conquista.

O código da conquista é usado para montar o link do guia. Só precisa de internet na hora de adicionar o jogo; depois tudo fica salvo no computador.

### Como os dados são salvos

Tudo fica em arquivos de texto, uma linha por item e as informações separadas por `;`.

`dados/jogos.txt` guarda nome, se está zerado e o id da Steam:

```
Subnautica;false;264710
```

`dados/conquistas/subnautica.txt` guarda título, descrição, se foi feita e o código:

```
Molhando Os Pés;Mergulhe pela primeira vez;false;DiveForTheVeryFirstTime
```

Quando o programa abre, ele lê esses arquivos. A cada mudança, salva de novo.

### Zerado e porcentagem

A porcentagem é `conquistas feitas × 100 ÷ total de conquistas`. Quando o jogo está marcado como "Zerado", ele conta como 100%, mas as marcações de cada conquista continuam guardadas. Por isso, ao desmarcar, volta ao que estava antes.

## Como rodar

Precisa do JDK 21. O FlatLaf já está na pasta `lib`.

```
javac -encoding UTF-8 -cp lib/flatlaf-3.8.jar -d bin src/*.java
java -cp "bin;lib/flatlaf-3.8.jar" Principal
```

O primeiro comando compila o código para a pasta `bin`; o segundo abre o programa. No Linux e no Mac, troque o `;` por `:` no segundo comando.

## Como usar

1. Na tela de jogos, digite o nome do jogo, escolha na lista que aparece e clique em "Adicionar jogo".
2. Dê dois cliques no jogo para ver as conquistas.
3. Marque as que já fez. A contagem e a porcentagem atualizam na hora; com todas feitas, aparece "Platinado!".
4. Se travar em alguma, selecione e clique em "Abrir guia".
5. Use "Voltar" para voltar à lista de jogos. No topo dela aparece o total de jogos, de platinados e de conquistas feitas.

## Falta fazer

- [ ] mostrar só as conquistas que faltam
