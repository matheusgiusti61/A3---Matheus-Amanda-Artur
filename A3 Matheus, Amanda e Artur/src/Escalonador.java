import java.util.ArrayList;

/*
 * ESTRATÉGIA DE ESCALONAMENTO DA EQUIPE
 *
 * 1) Critério de seleção: vence quem tem a menor prioridade efetiva
 *    (1 = mais importante). A prioridade efetiva é a prioridade original
 *    menos 1 nível a cada INTERVALO_ENVELHECIMENTO ticks esperando na fila
 *    de prontos ("envelhecimento"). Isso evita que processos de prioridade
 *    baixa fiquem esperando para sempre.
 * 2) Desempate 1: menor tempo restante (termina rápido e libera vaga).
 * 3) Desempate 2: quem chegou primeiro.
 * 4) Quantum de 4: quando acaba, o processo volta para a fila e o
 *    escalonador escolhe de novo entre todos os prontos.
 */
public class Escalonador {

	// Mude aqui para testar outros valores
	public static final int INTERVALO_ENVELHECIMENTO = 10;

	public Process escolherProximo(FilaProcessos fila) {

		if (fila.FilaVazia()) {
			return null;
		}

		// Tira todos da fila para comparar
		ArrayList<Process> lista = new ArrayList<>();
		while (!fila.FilaVazia()) {
			lista.add(fila.removerProcess());
		}

		// Procura o melhor
		Process melhor = lista.get(0);
		for (Process p : lista) {
			if (passaNaFrente(p, melhor)) {
				melhor = p;
			}
		}

		// Devolve os outros para a fila, na mesma ordem
		for (Process p : lista) {
			if (p != melhor) {
				fila.addProcesso(p);
			}
		}

		return melhor;
	}

	public void devolverNaoFinalizado(Process processo, FilaProcessos fila) {
		if (processo != null && !processo.finalProcesso()) {
			fila.addProcesso(processo);
		}
	}

	// true se o processo "a" deve ser escolhido antes do "b"
	private boolean passaNaFrente(Process a, Process b) {

		int prioA = a.prioridadeEfetiva(INTERVALO_ENVELHECIMENTO);
		int prioB = b.prioridadeEfetiva(INTERVALO_ENVELHECIMENTO);

		if (prioA != prioB) {
			return prioA < prioB;
		}

		if (a.getTempoRestante() != b.getTempoRestante()) {
			return a.getTempoRestante() < b.getTempoRestante();
		}

		return a.getTempoChegada() < b.getTempoChegada();
	}
}
