
public class Process {

	private int id;
	private int tempoChegada;
	private int tempoExecucao;
	private int tempoRestante;
	private int prioridade;

	private int tempoInicio = -1;   // -1 = ainda não começou
	private int tempoFim = -1;      // -1 = ainda não terminou

	// Quantos ticks o processo está parado na fila de prontos
	// desde a última vez que pegou a CPU (usado no "envelhecimento")
	private int tempoNaFila = 0;

	public Process(int id, int tempoChegada, int tempoExecucao, int prioridade) {
		this.id = id;
		this.tempoChegada = tempoChegada;
		this.tempoExecucao = tempoExecucao;
		this.tempoRestante = tempoExecucao;
		this.prioridade = prioridade;
	}

	// Converte o processo criado pelo gerador do professor (id "P12")
	// para o Process do projeto (id 12)
	public static Process doGerador(ProcessGenerator.Process g) {
		int id = Integer.parseInt(g.id.replaceAll("\\D", ""));
		return new Process(id, g.arrivalTime, g.executionTime, g.priority);
	}

	public void diminuirTempo(int tempo) {
		tempoRestante -= tempo;
		// Evita tempo restante negativo
		if (tempoRestante < 0) {
			tempoRestante = 0;
		}
	}

	public boolean finalProcesso() {
		return tempoRestante <= 0;
	}

	// Prioridade usada pelo escalonador.
	// A cada "intervalo" ticks esperando na fila, a prioridade melhora 1 nível
	// (número menor = mais importante). Assim ninguém fica esperando para sempre.
	public int prioridadeEfetiva(int intervalo) {
		return prioridade - (tempoNaFila / intervalo);
	}

	public void esperarUmTick() {
		tempoNaFila++;
	}

	public void zerarTempoNaFila() {
		tempoNaFila = 0;
	}

	// Texto curto para mostrar na tela: P12(5) = processo 12, faltam 5
	public String resumo() {
		return "P" + id + "(" + tempoRestante + ")";
	}

	public int getId() { return id; }
	public int getTempoChegada() { return tempoChegada; }
	public int getTempoExecucao() { return tempoExecucao; }
	public int getTempoRestante() { return tempoRestante; }
	public int getPrioridade() { return prioridade; }

	public int getTempoInicio() { return tempoInicio; }
	public void setTempoInicio(int t) { tempoInicio = t; }
	public int getTempoFim() { return tempoFim; }
	public void setTempoFim(int t) { tempoFim = t; }
}
