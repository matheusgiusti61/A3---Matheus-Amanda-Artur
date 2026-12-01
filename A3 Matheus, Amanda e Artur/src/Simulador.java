import java.util.ArrayList;

	public class Simulador {

		private int duracao;
		private int quantum;
		private ProcessGenerator gerador;
		private FilaProcessos fila = new FilaProcessos();
		private Escalonador escalonador = new Escalonador();
		private CPU[] cpus = { new CPU(1), new CPU(2) };
		private ArrayList<Process> todos = new ArrayList<>();
		private ArrayList<Process> finalizados = new ArrayList<>();

		public Simulador(ProcessGenerator gerador, int duracao, int quantum) {
			this.gerador = gerador;
			this.duracao = duracao;
			this.quantum = quantum;
		}

		public void executar() {
			int t = 0;

			while (true) {

				// 1) Chegadas
				for (ProcessGenerator.Process g : gerador.generateAt(t)) {
					Process p = Process.doGerador(g);
					todos.add(p);
					fila.addProcesso(p);
					System.out.println("[t=" + t + "] Chegou P" + p.getId());
				}

				// 2) CPUs livres pegam o próximo da fila
				for (CPU cpu : cpus) {
					if (cpu.livre() && !fila.FilaVazia()) {
						Process p = escalonador.escolherProximo(fila);
						if (p.getTempoInicio() == -1) {
							p.setTempoInicio(t);
						}
						cpu.alocar(p);
						System.out.println("[t=" + t + "] CPU" + cpu.getId()
							+ " pegou P" + p.getId());
					}
				}

				// 3) e 4) Executar 1 tick e conferir
				for (CPU cpu : cpus) {
					if (cpu.livre()) continue;

					cpu.executarTick();
					Process p = cpu.getAtual();

					if (p.finalProcesso()) {
						p.setTempoFim(t + 1);
						finalizados.add(p);
						cpu.liberar();
						System.out.println("[t=" + (t + 1) + "] CPU" + cpu.getId()
							+ " finalizou P" + p.getId());
					} else if (cpu.quantumEsgotado(quantum)) {
						cpu.liberar();
						escalonador.devolverNaoFinalizado(p, fila);
						System.out.println("[t=" + (t + 1) + "] Quantum esgotado: P"
							+ p.getId() + " voltou (restam " + p.getTempoRestante() + ")");
					}
				}

				t++;

				// Fim: gerador acabou, fila vazia e CPUs livres
				if (t >= duracao && fila.FilaVazia()
						&& cpus[0].livre() && cpus[1].livre()) {
					break;
				}
			}

			mostrarResultados(t);
		
		}
		private void mostrarResultados(int tempoTotal) {
			double somaEspera = 0, somaRetorno = 0, somaResposta = 0;

			System.out.println("\n===== RESULTADOS =====");
			System.out.println("Proc | chegada | exec | início | fim | espera | retorno | prior");

			for (Process p : finalizados) {
				int retorno = p.getTempoFim() - p.getTempoChegada();
				int espera = retorno - p.getTempoExecucao();
				int resposta = p.getTempoInicio() - p.getTempoChegada();

				somaEspera += espera;
				somaRetorno += retorno;
				somaResposta += resposta;

				System.out.println("P" + p.getId() + " | " + p.getTempoChegada()
					+ " | " + p.getTempoExecucao() + " | " + p.getTempoInicio()
					+ " | " + p.getTempoFim() + " | " + espera + " | " + retorno + " | " + p.getPrioridade());;
			}

			int n = finalizados.size();
			System.out.println("\nProcessos gerados: " + todos.size());
			System.out.println("Processos finalizados: " + n);
			System.out.println("Tempo total da simulação: " + tempoTotal);

			if (n > 0) {
				System.out.printf("Espera média: %.2f%n", somaEspera / n);
				System.out.printf("Retorno médio: %.2f%n", somaRetorno / n);
				System.out.printf("Resposta média: %.2f%n", somaResposta / n);
				System.out.printf("Throughput: %.3f processos/unidade%n", (double) n / tempoTotal);
			}

			for (CPU cpu : cpus) {
				System.out.printf("Utilização CPU%d: %.1f%%%n", cpu.getId(),
					100.0 * cpu.getTempoOcupado() / tempoTotal);
			}
		}
	}

