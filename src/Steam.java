import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// busca jogos e conquistas na Steam (paginas publicas, nao precisa de conta nem chave)
public class Steam {
    private static final HttpClient cliente = HttpClient.newHttpClient();

    // procura o jogo pelo nome na loja da Steam
    public static ArrayList<Jogo> buscarJogos(String nome) throws Exception {
        String url = "https://store.steampowered.com/api/storesearch/?l=brazilian&cc=BR&term="
                + URLEncoder.encode(nome, StandardCharsets.UTF_8);
        String resposta = baixar(url);

        // cada resultado vem assim: "name":"Hollow Knight","id":367520
        ArrayList<Jogo> resultados = new ArrayList<>();
        Matcher m = Pattern.compile("\"name\":\"(.*?)\",\"id\":(\\d+)").matcher(resposta);
        while (m.find()) {
            Jogo jogo = new Jogo(m.group(1), false);
            jogo.setIdSteam(Integer.parseInt(m.group(2)));
            resultados.add(jogo);
        }
        return resultados;
    }

    // pega a lista de conquistas do jogo, em portugues quando o jogo tem traducao
    public static ArrayList<Conquista> buscarConquistas(int idSteam) throws Exception {
        String pagina = baixar("https://steamcommunity.com/achievements/" + idSteam + "?l=brazilian");

        // na pagina os dados vem com as aspas escapadas: \"api_name\":\"FK_DEFEAT\",\"name\":\"Falsidade\",...
        ArrayList<Conquista> conquistas = new ArrayList<>();
        Matcher m = Pattern.compile(
                "\\\\\"api_name\\\\\":\\\\\"(.*?)\\\\\",\\\\\"name\\\\\":\\\\\"(.*?)\\\\\",\\\\\"description\\\\\":\\\\\"(.*?)\\\\\",")
                .matcher(pagina);
        while (m.find()) {
            Conquista c = new Conquista(m.group(2), m.group(3), false);
            c.setCodigo(m.group(1));
            conquistas.add(c);
        }
        return conquistas;
    }

    private static String baixar(String url) throws Exception {
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(url)).build();
        return cliente.send(pedido, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).body();
    }
}
