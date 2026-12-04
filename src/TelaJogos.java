import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;

// tela da lista de jogos
public class TelaJogos extends JPanel {
    private Janela janela;
    private ArrayList<Jogo> jogos;

    private JTextField nomeTextField;
    private JPopupMenu sugestoes = new JPopupMenu();
    private Timer espera;
    private Jogo escolhido; // jogo que a pessoa clicou na lista de sugestoes
    private boolean escolhendo;
    private DefaultTableModel tabelaModel;
    private JTable tabela;
    private JLabel jogosLabel;
    private JLabel platinadosLabel;
    private JLabel conquistasLabel;

    public TelaJogos(Janela janela, ArrayList<Jogo> jogos) {
        this.janela = janela;
        this.jogos = jogos;

        nomeTextField = new JTextField(24);
        Tema.dica(nomeTextField, "Pesquisar jogo na Steam");
        JButton adicionarButton = new JButton("Adicionar jogo");
        adicionarButton.addActionListener(e -> adicionar());

        // espera a pessoa parar de digitar um pouco antes de pesquisar, pra nao chamar a Steam a cada letra
        espera = new Timer(400, e -> buscarSugestoes());
        espera.setRepeats(false);
        sugestoes.setFocusable(false);
        nomeTextField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { digitou(); }
            public void removeUpdate(DocumentEvent e) { digitou(); }
            public void changedUpdate(DocumentEvent e) { }
        });

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        formPanel.add(nomeTextField);
        formPanel.add(adicionarButton);

        jogosLabel = new JLabel();
        platinadosLabel = new JLabel();
        conquistasLabel = new JLabel();
        JPanel resumoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        resumoPanel.add(jogosLabel);
        resumoPanel.add(Box.createHorizontalStrut(32));
        resumoPanel.add(platinadosLabel);
        resumoPanel.add(Box.createHorizontalStrut(32));
        resumoPanel.add(conquistasLabel);

        JPanel topoPanel = new JPanel(new BorderLayout(0, 14));
        topoPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 10, 16));
        topoPanel.add(resumoPanel, BorderLayout.NORTH);
        topoPanel.add(formPanel, BorderLayout.SOUTH);

        // a coluna Zerado e uma caixinha que da pra clicar
        tabelaModel = new DefaultTableModel(new String[]{"Jogo", "Zerado", "Conquistas", "%"}, 0) {
            public Class<?> getColumnClass(int coluna) {
                return coluna == 1 ? Boolean.class : String.class;
            }

            public boolean isCellEditable(int linha, int coluna) {
                return coluna == 1;
            }
        };
        tabelaModel.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 1) {
                jogos.get(e.getFirstRow()).setZerado((Boolean) tabelaModel.getValueAt(e.getFirstRow(), 1));
                Arquivo.salvar(jogos);
                // atualiza as conquistas e a % da linha depois que o clique terminar
                SwingUtilities.invokeLater(this::atualizarTabela);
            }
        });
        tabela = new JTable(tabelaModel);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(36);
        Tema.cabecalhoEsquerda(tabela);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(250);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(220);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(70);
        tabela.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                // dois cliques no jogo abre as conquistas
                if (e.getClickCount() == 2 && tabela.getSelectedRow() != -1) {
                    abrirConquistas();
                }
            }
        });

        JButton apagarButton = new JButton("Apagar");
        apagarButton.addActionListener(e -> apagar());

        JPanel botoesPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoesPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 16, 16));
        botoesPanel.add(apagarButton);

        setLayout(new BorderLayout());
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 16, 0, 16), scroll.getBorder()));

        add(topoPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(botoesPanel, BorderLayout.SOUTH);

        atualizarTabela();
    }

    public void atualizarTabela() {
        tabelaModel.setRowCount(0);
        for (Jogo jogo : jogos) {
            String conquistas = jogo.conquistasFeitas() + " de " + jogo.getConquistas().size();
            if (jogo.isPlatinado()) {
                conquistas += "  Platinado!";
            }
            tabelaModel.addRow(new Object[]{jogo.getNome(), jogo.isZerado(), conquistas, jogo.porcentagem() + "%"});
        }
        atualizarResumo();
    }

    private void atualizarResumo() {
        int platinados = 0;
        int conquistas = 0;
        int feitas = 0;
        for (Jogo jogo : jogos) {
            if (jogo.isPlatinado()) platinados++;
            conquistas += jogo.getConquistas().size();
            feitas += jogo.conquistasFeitas();
        }
        jogosLabel.setText("Jogos: " + jogos.size());
        platinadosLabel.setText("Platinados: " + platinados);
        conquistasLabel.setText("Conquistas: " + feitas + " de " + conquistas);
    }

    private Jogo jogoSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um jogo na tabela");
            return null;
        }
        return jogos.get(linha);
    }

    private void digitou() {
        if (escolhendo) return;
        escolhido = null;
        espera.restart();
    }

    private void buscarSugestoes() {
        String texto = nomeTextField.getText().trim();
        if (texto.length() < 2) {
            sugestoes.setVisible(false);
            return;
        }

        // busca em segundo plano pra tela nao travar enquanto a Steam responde
        new SwingWorker<ArrayList<Jogo>, Void>() {
            protected ArrayList<Jogo> doInBackground() throws Exception {
                return Steam.buscarJogos(texto);
            }

            protected void done() {
                try {
                    mostrarSugestoes(texto, get());
                } catch (Exception e) {
                    sugestoes.setVisible(false);
                }
            }
        }.execute();
    }

    private void mostrarSugestoes(String texto, ArrayList<Jogo> resultados) {
        // os jogos que comecam com o que foi digitado vem primeiro
        resultados.sort(Comparator.comparing((Jogo j) -> !j.getNome().toLowerCase().startsWith(texto.toLowerCase())));

        sugestoes.setVisible(false);
        sugestoes.removeAll();
        for (Jogo jogo : resultados) {
            JMenuItem item = new JMenuItem(jogo.getNome());
            item.addActionListener(e -> escolher(jogo));
            sugestoes.add(item);
        }
        if (!resultados.isEmpty()) {
            sugestoes.show(nomeTextField, 0, nomeTextField.getHeight());
        }
    }

    private void escolher(Jogo jogo) {
        escolhendo = true;
        nomeTextField.setText(jogo.getNome());
        escolhendo = false;
        escolhido = jogo;
    }

    private void limparCampos() {
        escolhendo = true;
        nomeTextField.setText("");
        escolhendo = false;
        escolhido = null;
        tabela.clearSelection();
    }

    private boolean camposValidos() {
        if (nomeTextField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Preencha o nome do jogo");
            return false;
        }
        return true;
    }

    private void adicionar() {
        if (!camposValidos()) return;

        Jogo jogo = new Jogo(nomeTextField.getText().trim(), false);
        puxarDaSteam(jogo);
        jogos.add(jogo);
        Arquivo.salvar(jogos);
        atualizarTabela();
        limparCampos();
    }

    // usa o jogo escolhido nas sugestoes; se a pessoa nao escolheu, pergunta qual e
    private void puxarDaSteam(Jogo jogo) {
        try {
            Jogo achado = escolhido;
            if (achado == null) {
                ArrayList<Jogo> resultados = Steam.buscarJogos(jogo.getNome());
                if (resultados.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Não achei esse jogo na Steam. Ele vai entrar sem conquistas.");
                    return;
                }

                // Cancelar = adicionar sem conquistas
                achado = (Jogo) JOptionPane.showInputDialog(this, "Qual desses é o seu jogo?", "Buscar na Steam",
                        JOptionPane.QUESTION_MESSAGE, null, resultados.toArray(), resultados.get(0));
                if (achado == null) return;
            }

            jogo.setNome(achado.getNome());
            jogo.setIdSteam(achado.getIdSteam());
            jogo.getConquistas().addAll(Steam.buscarConquistas(achado.getIdSteam()));
            if (jogo.getConquistas().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Esse jogo não tem conquistas na Steam.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não deu pra falar com a Steam (sem internet?). O jogo vai entrar sem conquistas.");
        }
    }

    private void apagar() {
        Jogo jogo = jogoSelecionado();
        if (jogo == null) return;

        int resposta = JOptionPane.showConfirmDialog(this, "Apagar " + jogo.getNome() + "?", "Apagar", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            jogos.remove(jogo);
            Arquivo.apagarConquistas(jogo);
            Arquivo.salvar(jogos);
            atualizarTabela();
            limparCampos();
        }
    }

    private void abrirConquistas() {
        janela.mostrarConquistas(jogos.get(tabela.getSelectedRow()));
    }
}
