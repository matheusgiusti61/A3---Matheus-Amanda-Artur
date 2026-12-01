public class CPU {
private int id;
	private Process atual;
	private int quantumUsado;
	private int tempoOcupado;   // total de ticks ocupada

	public CPU(int id) {
		this.id = id;
	}

	public boolean livre() {
		return atual == null;   // dica: quando atual é null
	}

	public void alocar(Process p) {
		atual = p;
		quantumUsado = 0;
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
	
	public Process getAtual() {
		return atual;
	}

	public int getId() {
		return id;
	}

	public int getTempoOcupado() {
		return tempoOcupado;
	}
}





