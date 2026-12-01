import java.util.ArrayList;

public class Simulador {

	// Configuração
	private int duracao;          // até quando o gerador cria processos
	private int quantum;          // 4, regra do professor
	private int limiteAdmitidos;  // máximo de processos dentro do sistema
	private boolean mostrarTela;  // true = mostra o estado a cada tick
	private ProcessGenerator gerador;

	// Filas e CPUs
	private FilaProcessos filaAdmissao = new FilaProcessos();  // fila externa
	private FilaProcessos filaProntos = new FilaProcessos();   // fila interna
	private Escalonador escalonador = new Escalonador();
	private CPU[] cpus = { new CPU(1), new CPU(2) };
	private ArrayList<Process> finalizados = new ArrayList<>();

	// Indicadores
	private int gerados = 0;
	private int admitidos = 0;
	private int aguardandoNoFimDaGeracao = 0; // fila de admissão quando o gerador parou
	private int maiorFilaAdmissao = 0;
	private int tempoTotal = 0;

	public Simulador(ProcessGenerator gerador, int duracao, int quantum,
			int limiteAdmitidos, boolean mostrarTela) {
		this.gerador = gerador;
		this.duracao = duracao;
		this.quantum = quantum;
		this.limiteAdmitidos = limiteAdmitidos;
		this.mostrarTela = mostrarTela;
	}

	public void executar() {
		int t = 0;

		while (true) {

			// 1) Chegadas: tudo que o gerador criou vai para a fila de admissão
			for (ProcessGenerator.Process g : gerador.generateAt(t)) {
				filaAdmissao.addProcesso(Process.doGerador(g));
				gerados++;
			}

			// 2) Admissão: entra na fila de prontos enquanto houver vaga
			//    (ordem de chegada, quem chegou primeiro entra primeiro)
			while (!filaAdmissao.FilaVazia() && processosNoSistema() < limiteAdmitidos) {
				filaProntos.addProcesso(filaAdmissao.removerProcess());
				admitidos++;
			}

			// 3) Cada CPU livre pega o melhor processo da fila de prontos
			for (CPU cpu : cpus) {
				if (cpu.livre() && !filaProntos.FilaVazia()) {
					Process p = escalonador.escolherProximo(filaProntos);
					if (p.getTempoInicio() == -1) {
						p.setTempoInicio(t);
					}
					p.zerarTempoNaFila();
					cpu.alocar(p);
				}
			}

			if (filaAdmissao.tamanho() > maiorFilaAdmissao) {
				maiorFilaAdmissao = filaAdmissao.tamanho();
			}

			// 4) Mostra a tela e anota a linha do tempo
			if (mostrarTela) {
				mostrarEstado(t);
			}
			for (CPU cpu : cpus) {
				cpu.registrarTick();
			}

			// 5) Quem está na fila de prontos espera mais 1 tick
			filaProntos.aumentarEspera();

			// 6) Cada CPU executa 1 tick e verifica se terminou ou se o quantum acabou
			for (CPU cpu : cpus) {
				if (cpu.livre()) {
					continue;
				}

				cpu.executarTick();
				Process p = cpu.getAtual();

				if (p.finalProcesso()) {
					p.setTempoFim(t + 1);
					finalizados.add(p);
					cpu.liberar();
					if (mostrarTela) {
						System.out.println("   >> CPU" + cpu.getId() + " finalizou P" + p.getId());
					}
				} else if (cpu.quantumEsgotado(quantum)) {
					cpu.liberar();
					escalonador.devolverNaoFinalizado(p, filaProntos);
					if (mostrarTela) {
						System.out.println("   >> Quantum esgotado: P" + p.getId()
							+ " voltou para a fila de prontos");
					}
				}
			}

			t++;

			// Guarda quantos estavam esperando admissão quando o gerador parou
			if (t == duracao) {
				aguardandoNoFimDaGeracao = filaAdmissao.tamanho();
			}

			// Fim: gerador acabou, filas vazias e CPUs livres
			if (t >= duracao && filaAdmissao.FilaVazia() && filaProntos.FilaVazia()
					&& cpus[0].livre() && cpus[1].livre()) {
				break;
			}
		}

		tempoTotal = t;
	}

	// Processos dentro do sistema = fila de prontos + os que estão nas CPUs
	private int processosNoSistema() {
		int total = filaProntos.tamanho();
		for (CPU cpu : cpus) {
			if (!cpu.livre()) {
				total++;
			}
		}
		return total;
	}

	// "Tela" da simulação no console
	private void mostrarEstado(int t) {
		System.out.println("------------------------------------------------------------");
		System.out.println("Relógio: t = " + t);
		System.out.println("Fila de admissão (" + filaAdmissao.tamanho() + "): " + filaAdmissao.mostrar(10));
		System.out.println("Fila de prontos  (" + filaProntos.tamanho() + "/" + limiteAdmitidos + "): "
			+ filaProntos.mostrar(10));
		System.out.println("CPU1: " + cpus[0].mostrar(quantum));
		System.out.println("CPU2: " + cpus[1].mostrar(quantum));
		System.out.println("Finalizados (" + finalizados.size() + "): " + listaFinalizados());
	}

	private String listaFinalizados() {
		if (finalizados.isEmpty()) {
			return "(nenhum)";
		}
		String texto = "";
		for (Process p : finalizados) {
			texto += "P" + p.getId() + " ";
		}
		return texto;
	}

	// Linha do tempo das duas CPUs, 20 ticks por linha
	public void mostrarLinhaDoTempo() {
		System.out.println("\n===== LINHA DO TEMPO DAS CPUs =====");
		int porLinha = 20;

		for (int inicio = 0; inicio < tempoTotal; inicio += porLinha) {
			int fim = Math.min(inicio + porLinha, tempoTotal);

			String regua = "t     ";
			for (int i = inicio; i < fim; i++) {
				regua += String.format("%-5d", i);
			}
			System.out.println(regua);

			for (CPU cpu : cpus) {
				String linha = "CPU" + cpu.getId() + "  ";
				for (int i = inicio; i < fim; i++) {
					linha += String.format("%-5s", cpu.getLinhaDoTempo().get(i));
				}
				System.out.println(linha);
			}
			System.out.println();
		}
	}

	// Tabela com cada processo
	public void mostrarTabelaProcessos() {
		System.out.println("\n===== PROCESSOS FINALIZADOS =====");
		System.out.println("Proc | prior | chegada | exec | início | fim | espera | conclusão");
		for (Process p : finalizados) {
			System.out.println("P" + p.getId() + " | " + p.getPrioridade() + " | " + p.getTempoChegada()
				+ " | " + p.getTempoExecucao() + " | " + p.getTempoInicio() + " | " + p.getTempoFim()
				+ " | " + espera(p) + " | " + conclusao(p));
		}
	}

	public void mostrarIndicadores() {
		System.out.println("\n===== INDICADORES =====");
		System.out.println("Processos gerados: " + gerados);
		System.out.println("Processos admitidos: " + admitidos);
		System.out.println("Processos finalizados: " + finalizados.size());
		System.out.println("Aguardando admissão quando a geração acabou: " + aguardandoNoFimDaGeracao);
		System.out.println("Maior tamanho da fila de admissão: " + maiorFilaAdmissao);
		System.out.printf("Tempo médio de espera: %.2f%n", esperaMedia());
		System.out.printf("Tempo médio de conclusão: %.2f%n", conclusaoMedia());
		System.out.printf("Utilização CPU1: %.1f%%%n", utilizacao(cpus[0]));
		System.out.printf("Utilização CPU2: %.1f%%%n", utilizacao(cpus[1]));
		System.out.println("Tempo total da simulação: " + tempoTotal);
		System.out.println("Tempo para terminar depois que a geração acabou: " + tempoAposGeracao());
	}

	// Uma linha da tabela de comparação entre os cenários
	public void mostrarLinhaComparacao(String perfil) {
		System.out.printf("%-9s| %7d | %9d | %11d | %10d | %8.2f | %9.2f | %6.1f%% | %6.1f%% | %10d%n",
			perfil, gerados, admitidos, finalizados.size(), aguardandoNoFimDaGeracao,
			esperaMedia(), conclusaoMedia(), utilizacao(cpus[0]), utilizacao(cpus[1]),
			tempoAposGeracao());
	}

	// ---------- Cálculos ----------

	// Conclusão = do momento que chegou até terminar
	private int conclusao(Process p) {
		return p.getTempoFim() - p.getTempoChegada();
	}

	// Espera = tempo que ficou sem usar CPU (fila de admissão + fila de prontos)
	private int espera(Process p) {
		return conclusao(p) - p.getTempoExecucao();
	}

	private double esperaMedia() {
		if (finalizados.isEmpty()) return 0;
		double soma = 0;
		for (Process p : finalizados) {
			soma += espera(p);
		}
		return soma / finalizados.size();
	}

	private double conclusaoMedia() {
		if (finalizados.isEmpty()) return 0;
		double soma = 0;
		for (Process p : finalizados) {
			soma += conclusao(p);
		}
		return soma / finalizados.size();
	}

	private double utilizacao(CPU cpu) {
		return 100.0 * cpu.getTempoOcupado() / tempoTotal;
	}

	private int tempoAposGeracao() {
		return Math.max(0, tempoTotal - duracao);
	}
}
