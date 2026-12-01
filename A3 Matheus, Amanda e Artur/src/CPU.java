import java.util.ArrayList;

public class CPU {

	private int id;
	private Process atual;
	private int quantumUsado;
	private int tempoOcupado;   // total de ticks ocupada

	// Linha do tempo: o que a CPU fez em cada tick ("P5" ou "--" se ficou parada)
	private ArrayList<String> linhaDoTempo = new ArrayList<>();

	public CPU(int id) {
		this.id = id;
	}

	public boolean livre() {
		return atual == null;
	}

	public void alocar(Process p) {
		atual = p;
		quantumUsado = 0;
	}

	// Anota na linha do tempo o que está acontecendo neste tick
	public void registrarTick() {
		if (atual == null) {
			linhaDoTempo.add("--");
		} else {
			linhaDoTempo.add("P" + atual.getId());
		}
	}

	// Roda 1 unidade de tempo
	public void executarTick() {
		atual.diminuirTempo(1);
		quantumUsado++;
		tempoOcupado++;
	}

	// true quando o processo já usou o quantum inteiro
	public boolean quantumEsgotado(int quantum) {
		return quantumUsado >= quantum;
	}

	// Tira o processo da CPU e devolve ele
	public Process liberar() {
		Process p = atual;
		atual = null;
		quantumUsado = 0;
		return p;
	}

	// Texto para a tela, ex.: "P5(3)" ou "livre"
	public String mostrar(int quantum) {
		if (atual == null) {
			return "livre";
		}
		return atual.resumo() + " quantum " + quantumUsado + "/" + quantum;
	}

	public Process getAtual() { return atual; }
	public int getId() { return id; }
	public int getTempoOcupado() { return tempoOcupado; }
	public ArrayList<String> getLinhaDoTempo() { return linhaDoTempo; }
}
