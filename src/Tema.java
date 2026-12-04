import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import java.awt.*;

// visual do programa fica todo aqui
public class Tema {
    private static final Color TEXTO_FRACO = new Color(150, 156, 168);

    public static void aplicar() {
        FlatDarkLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("TableHeader.height", 32);
    }

    public static JLabel titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return label;
    }

    public static JLabel textoFraco(String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(TEXTO_FRACO);
        return label;
    }

    public static void dica(JTextField campo, String texto) {
        campo.putClientProperty("JTextField.placeholderText", texto);
    }

    // deixa o titulo das colunas alinhado a esquerda, igual o texto
    public static void cabecalhoEsquerda(JTable tabela) {
        javax.swing.table.TableCellRenderer padrao = tabela.getTableHeader().getDefaultRenderer();
        tabela.getTableHeader().setDefaultRenderer((t, valor, selecionado, foco, linha, coluna) -> {
            Component c = padrao.getTableCellRendererComponent(t, valor, selecionado, foco, linha, coluna);
            if (c instanceof JLabel label) {
                label.setHorizontalAlignment(SwingConstants.LEFT);
            }
            return c;
        });
    }
}
