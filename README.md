# Platinador

Programa em Java para acompanhar as conquistas dos meus jogos. Quando faço todas, o jogo fica platinado.

## O que faz

- Pesquisa o jogo na Steam enquanto você digita e já traz todas as conquistas (em português quando o jogo tem tradução)
- Marcar "Zerado" conta o jogo como 100%; desmarcando, volta para as conquistas que eu tinha feito
- Apaga jogos
- Mostra as conquistas de cada jogo (dois cliques no jogo)
- Botão "Abrir guia": abre no navegador o guia da conquista selecionada no [Steam Achievement Guide](https://steamachievementguide.app)
- Marca as conquistas feitas e mostra quantas faltam
- Salva tudo em arquivos de texto na pasta `dados`

Já vem com GTA V, Terraria e Subnautica de exemplo.

## Como a busca funciona

A classe `Steam.java` usa duas páginas públicas da Steam, sem conta nem chave:

1. a busca da loja, que devolve o nome e o número (id) de cada jogo;
2. a página de conquistas do jogo, de onde tiro o nome, a descrição e o código de cada conquista.

O código da conquista é o que monta o link do guia. Precisa de internet só na hora de adicionar o jogo; depois tudo fica salvo no computador.

## Como rodar

Precisa do JDK 21. O visual usa o [FlatLaf](https://www.formdev.com/flatlaf/), que já está na pasta `lib`.

```
javac -encoding UTF-8 -cp lib/flatlaf-3.8.jar -d bin src/*.java
java -cp "bin;lib/flatlaf-3.8.jar" Principal
```

## Arquivos

- `Principal.java`: abre o programa
- `Janela.java`: a janela, troca entre as duas telas
- `TelaJogos.java`: lista de jogos
- `TelaConquistas.java`: conquistas de um jogo
- `Jogo.java` e `Conquista.java`: os dados
- `Arquivo.java`: salva e carrega os arquivos
- `Steam.java`: busca jogos e conquistas na Steam
- `Tema.java`: visual

## Falta fazer

- [ ] mostrar só as conquistas que faltam
