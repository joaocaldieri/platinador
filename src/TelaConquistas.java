import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URI;
import java.util.ArrayList;

// tela das conquistas de um jogo, abre dentro da mesma janela
public class TelaConquistas extends JPanel {
    private Janela janela;
    private ArrayList<Jogo> jogos;
    private Jogo jogo;

    private DefaultTableModel tabelaModel;
    private JTable tabela;
    private JLabel nomeLabel;
    private JLabel progressoLabel;
    private JProgressBar progressoBarra;
    private JTextField tituloTextField;
    private JTextField descricaoTextField;

    public TelaConquistas(Janela janela, ArrayList<Jogo> jogos) {
        this.janela = janela;
        this.jogos = jogos;

        JButton voltarButton = new JButton("← Voltar");
        voltarButton.addActionListener(e -> janela.mostrarJogos());
        nomeLabel = Tema.titulo("");

        JPanel tituloPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        tituloPanel.add(voltarButton);
        tituloPanel.add(nomeLabel);

        JButton guiaButton = new JButton("Abrir guia");
        guiaButton.addActionListener(e -> abrirGuia());
        JPanel cabecalhoPanel = new JPanel(new BorderLayout());
        cabecalhoPanel.add(tituloPanel, BorderLayout.WEST);
        cabecalhoPanel.add(guiaButton, BorderLayout.EAST);

        progressoLabel = Tema.textoFraco("");
        progressoBarra = new JProgressBar(0, 100);
        progressoBarra.setPreferredSize(new Dimension(0, 10));

        JPanel topoPanel = new JPanel(new BorderLayout(0, 8));
        topoPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));
        topoPanel.add(cabecalhoPanel, BorderLayout.NORTH);
        topoPanel.add(progressoLabel, BorderLayout.CENTER);
        topoPanel.add(progressoBarra, BorderLayout.SOUTH);

        // a coluna Feita e a unica que da pra clicar
        tabelaModel = new DefaultTableModel(new String[]{"Feita", "Conquista", "O que fazer"}, 0) {
            public Class<?> getColumnClass(int coluna) {
                return coluna == 0 ? Boolean.class : String.class;
            }

            public boolean isCellEditable(int linha, int coluna) {
                return coluna == 0;
            }
        };
        tabela = new JTable(tabelaModel);
        tabela.setRowHeight(32);
        Tema.cabecalhoEsquerda(tabela);
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(500);
        tabelaModel.addTableModelListener(e -> {
            // so salva quando a pessoa clica na caixinha, nao quando a tabela e montada
            if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 0) {
                marcar(e.getFirstRow());
            }
        });

        tituloTextField = new JTextField(14);
        descricaoTextField = new JTextField(30);
        Tema.dica(tituloTextField, "Nova conquista");
        Tema.dica(descricaoTextField, "O que precisa fazer");
        JButton adicionarButton = new JButton("Adicionar");
        JButton apagarButton = new JButton("Apagar");
        adicionarButton.addActionListener(e -> adicionar());
        apagarButton.addActionListener(e -> apagar());

        JPanel novaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        novaPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));
        novaPanel.add(tituloTextField);
        novaPanel.add(descricaoTextField);
        novaPanel.add(adicionarButton);
        novaPanel.add(apagarButton);

        setLayout(new BorderLayout());
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 16, 0, 16), scroll.getBorder()));

        add(topoPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(novaPanel, BorderLayout.SOUTH);
    }

    public void abrir(Jogo jogo) {
        this.jogo = jogo;
        nomeLabel.setText(jogo.getNome());
        tituloTextField.setText("");
        descricaoTextField.setText("");
        atualizarTabela();
    }

    private void atualizarTabela() {
        tabelaModel.setRowCount(0);
        for (Conquista c : jogo.getConquistas()) {
            tabelaModel.addRow(new Object[]{jogo.isZerado() || c.isFeita(), c.getTitulo(), c.getDescricao()});
        }
        atualizarProgresso();
    }

    private void atualizarProgresso() {
        progressoLabel.setText(jogo.conquistasFeitas() + " de " + jogo.getConquistas().size() + " conquistas (" + jogo.porcentagem() + "%)");
        progressoBarra.setValue(jogo.porcentagem());
        if (jogo.isPlatinado()) {
            progressoLabel.setText(progressoLabel.getText() + "   Platinado!");
        }
    }

    private void marcar(int linha) {
        if (linha < 0 || linha >= jogo.getConquistas().size()) return;

        boolean feita = (Boolean) tabelaModel.getValueAt(linha, 0);
        jogo.getConquistas().get(linha).setFeita(feita);
        salvar();
    }

    private void adicionar() {
        if (tituloTextField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Digite o nome da conquista");
            return;
        }
        jogo.getConquistas().add(new Conquista(tituloTextField.getText().trim(), descricaoTextField.getText().trim(), false));
        tituloTextField.setText("");
        descricaoTextField.setText("");
        salvar();
        atualizarTabela();
    }

    private void apagar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma conquista");
            return;
        }
        jogo.getConquistas().remove(linha);
        salvar();
        atualizarTabela();
    }

    // abre o guia no navegador: da conquista selecionada, ou do jogo inteiro se nenhuma estiver selecionada
    private void abrirGuia() {
        if (jogo.getIdSteam() == 0) {
            JOptionPane.showMessageDialog(this, "Esse jogo não veio da Steam, então não tem guia.");
            return;
        }

        String link = "https://steamachievementguide.app/pt-br/game/" + jogo.getIdSteam();
        int linha = tabela.getSelectedRow();
        if (linha != -1 && !jogo.getConquistas().get(linha).getCodigo().isEmpty()) {
            link += "/achievement/" + jogo.getConquistas().get(linha).getCodigo();
        }

        try {
            Desktop.getDesktop().browse(new URI(link));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não consegui abrir o navegador.");
        }
    }

    private void salvar() {
        Arquivo.salvar(jogos);
        atualizarProgresso();
    }
}
