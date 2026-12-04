import java.util.ArrayList;

public class Jogo {
    private String nome;
    private boolean zerado;
    private int idSteam; // 0 quando o jogo foi adicionado na mao
    private ArrayList<Conquista> conquistas = new ArrayList<>();

    public Jogo(String nome, boolean zerado) {
        this.nome = nome;
        this.zerado = zerado;
    }

    // jogo zerado conta como 100%, mas as marcacoes de cada conquista continuam guardadas
    public int conquistasFeitas() {
        if (zerado) {
            return conquistas.size();
        }
        int total = 0;
        for (Conquista c : conquistas) {
            if (c.isFeita()) {
                total++;
            }
        }
        return total;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public boolean isZerado() {
        return zerado;
    }

    public void setZerado(boolean zerado) {
        this.zerado = zerado;
    }

    public int porcentagem() {
        if (conquistas.isEmpty()) return 0;
        return conquistasFeitas() * 100 / conquistas.size();
    }

    public boolean isPlatinado() {
        return !conquistas.isEmpty() && conquistasFeitas() == conquistas.size();
    }

    public int getIdSteam() {
        return idSteam;
    }

    public void setIdSteam(int idSteam) {
        this.idSteam = idSteam;
    }

    // e o que aparece na lista de escolha da Steam
    public String toString() {
        return nome;
    }

    public ArrayList<Conquista> getConquistas() {
        return conquistas;
    }
}
