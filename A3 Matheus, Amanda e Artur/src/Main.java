public class Main {

	// Parâmetros definidos pelo professor (repositório java-simulador-processo)
	static final int DURACAO = 1000;
	static final int EXEC_MIN = 2;
	static final int EXEC_MAX = 12;
	static final int PRIO_MIN = 1;
	static final int PRIO_MAX = 5;
	static final long SEMENTE = 20261107;

	// Regras da nossa simulação
	static final int QUANTUM = 4;
	static final int LIMITE_ADMITIDOS = 10;

	public static void main(String[] args) {

		// PARTE 1: demonstração passo a passo (curta, para ver as duas CPUs funcionando)
		System.out.println("################ DEMONSTRAÇÃO (40 ticks, perfil heavy) ################");
		ProcessGenerator geradorDemo = new ProcessGenerator(
			40, EXEC_MIN, EXEC_MAX, PRIO_MIN, PRIO_MAX, "heavy", SEMENTE);
		Simulador demo = new Simulador(geradorDemo, 40, QUANTUM, LIMITE_ADMITIDOS, true);
		demo.executar();
		demo.mostrarLinhaDoTempo();
		demo.mostrarTabelaProcessos();
		demo.mostrarIndicadores();

		// PARTE 2: os 4 cenários com os parâmetros do professor
		String[] perfis = { "light", "moderate", "heavy", "burst" };

		System.out.println("\n################ EXPERIMENTOS (parâmetros do professor) ################");
		System.out.println("duração=" + DURACAO + "  execução=" + EXEC_MIN + "-" + EXEC_MAX
			+ "  prioridade=" + PRIO_MIN + "-" + PRIO_MAX + "  semente=" + SEMENTE
			+ "  quantum=" + QUANTUM + "  limite=" + LIMITE_ADMITIDOS);

		Simulador[] resultados = new Simulador[perfis.length];

		for (int i = 0; i < perfis.length; i++) {
			System.out.println("\n========== Cenário: " + perfis[i] + " ==========");
			ProcessGenerator gerador = new ProcessGenerator(
				DURACAO, EXEC_MIN, EXEC_MAX, PRIO_MIN, PRIO_MAX, perfis[i], SEMENTE);
			resultados[i] = new Simulador(gerador, DURACAO, QUANTUM, LIMITE_ADMITIDOS, false);
			resultados[i].executar();
			resultados[i].mostrarIndicadores();
		}

		// Tabela resumo para comparar os cenários
		System.out.println("\n################ COMPARAÇÃO ################");
		System.out.println("Perfil   | Gerados | Admitidos | Finalizados | Aguardando | Espera   | Conclusão | CPU1    | CPU2    | Após geração");
		for (int i = 0; i < perfis.length; i++) {
			resultados[i].mostrarLinhaComparacao(perfis[i]);
		}
	}
}
