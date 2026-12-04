import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

// salva e carrega tudo em arquivos de texto, um dado em cada coluna separado por ;
public class Arquivo {
    private static final String PASTA = "dados";
    private static final String JOGOS = PASTA + "/jogos.txt";

    public static ArrayList<Jogo> carregar() {
        ArrayList<Jogo> jogos = new ArrayList<>();
        File arquivo = new File(JOGOS);
        if (!arquivo.exists()) {
            return jogos;
        }

        try {
            for (String linha : Files.readAllLines(arquivo.toPath(), StandardCharsets.UTF_8)) {
                String[] partes = linha.split(";");
                Jogo jogo = new Jogo(partes[0], Boolean.parseBoolean(partes[1]));
                jogo.setIdSteam(Integer.parseInt(partes[2]));
                carregarConquistas(jogo);
                jogos.add(jogo);
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler os jogos: " + e.getMessage());
        }
        return jogos;
    }

    private static void carregarConquistas(Jogo jogo) throws IOException {
        File arquivo = new File(arquivoConquistas(jogo));
        if (!arquivo.exists()) return;

        for (String linha : Files.readAllLines(arquivo.toPath(), StandardCharsets.UTF_8)) {
            String[] partes = linha.split(";");
            Conquista c = new Conquista(partes[0], partes[1], Boolean.parseBoolean(partes[2]));
            if (partes.length > 3) {
                c.setCodigo(partes[3]);
            }
            jogo.getConquistas().add(c);
        }
    }

    public static void salvar(ArrayList<Jogo> jogos) {
        List<String> linhas = new ArrayList<>();
        for (Jogo jogo : jogos) {
            linhas.add(jogo.getNome() + ";" + jogo.isZerado() + ";" + jogo.getIdSteam());
        }

        try {
            new File(PASTA + "/conquistas").mkdirs();
            Files.write(new File(JOGOS).toPath(), linhas, StandardCharsets.UTF_8);
            for (Jogo jogo : jogos) {
                salvarConquistas(jogo);
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
    }

    private static void salvarConquistas(Jogo jogo) throws IOException {
        List<String> linhas = new ArrayList<>();
        for (Conquista c : jogo.getConquistas()) {
            linhas.add(c.getTitulo() + ";" + c.getDescricao() + ";" + c.isFeita() + ";" + c.getCodigo());
        }
        Files.write(new File(arquivoConquistas(jogo)).toPath(), linhas, StandardCharsets.UTF_8);
    }

    public static void apagarConquistas(Jogo jogo) {
        new File(arquivoConquistas(jogo)).delete();
    }

    private static String arquivoConquistas(Jogo jogo) {
        String nome = jogo.getNome().toLowerCase().replaceAll("[^a-z0-9]+", "-");
        return PASTA + "/conquistas/" + nome + ".txt";
    }
}
