import java.util.ArrayList;

public class FilaProcessos {

	private ArrayList<Process> processos;

	// Construtor
	public FilaProcessos() {
		processos = new ArrayList<>();
	}

	public void addProcesso(Process processo) {
		processos.add(processo);
	}

	// Remove e retorna o primeiro processo da fila
	public Process removerProcess() {
		if (processos.isEmpty()) {
			return null;
		}
		return processos.remove(0);
	}

	// Consulta quem é o primeiro processo sem retirá-lo
	public Process consultarProcesso() {
		if (processos.isEmpty()) {
			return null;
		}
		return processos.get(0);
	}

	// Verifica se a fila está vazia
	public boolean FilaVazia() {
		return processos.isEmpty();
	}

	// Mostra a quantidade de processos
	public int tamanho() {
		return processos.size();
	}

	// Todos os processos da fila esperam mais 1 tick
	public void aumentarEspera() {
		for (Process processo : processos) {
			processo.esperarUmTick();
		}
	}

	// Texto com os processos da fila, ex.: "P3(4) P7(2) P9(10)"
	// Mostra no máximo "limite" processos para a tela não ficar gigante
	public String mostrar(int limite) {
		if (processos.isEmpty()) {
			return "(vazia)";
		}
		String texto = "";
		for (int i = 0; i < processos.size() && i < limite; i++) {
			texto += processos.get(i).resumo() + " ";
		}
		if (processos.size() > limite) {
			texto += "... +" + (processos.size() - limite);
		}
		return texto;
	}
}
