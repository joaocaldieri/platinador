import javax.swing.*;

public class Principal {
    public static void main(String[] args) {
        Tema.aplicar();
        SwingUtilities.invokeLater(() -> {
            Janela janela = new Janela();
            janela.setVisible(true);
        });
    }
}
