import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

// a janela so troca entre a tela de jogos e a tela de conquistas
public class Janela extends JFrame {
    private CardLayout telas = new CardLayout();
    private JPanel conteudo = new JPanel(telas);
    private TelaJogos telaJogos;
    private TelaConquistas telaConquistas;

    public Janela() {
        ArrayList<Jogo> jogos = Arquivo.carregar();

        setTitle("Platinador");
        setIconImage(new ImageIcon("icone.png").getImage());
        setSize(950, 600);
        setMinimumSize(new Dimension(780, 440));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        telaJogos = new TelaJogos(this, jogos);
        telaConquistas = new TelaConquistas(this, jogos);

        conteudo.add(telaJogos, "jogos");
        conteudo.add(telaConquistas, "conquistas");
        add(conteudo);
    }

    public void mostrarConquistas(Jogo jogo) {
        telaConquistas.abrir(jogo);
        telas.show(conteudo, "conquistas");
    }

    public void mostrarJogos() {
        telaJogos.atualizarTabela();
        telas.show(conteudo, "jogos");
    }
}
