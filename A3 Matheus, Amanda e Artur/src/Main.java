public class Main {

	public static void main(String[] args) {

		int duracao = 30;
		int quantum = 4;

		ProcessGenerator gerador = new ProcessGenerator(
			duracao,
			2, 8,        // execução mínima e máxima
			1, 3,        // prioridade mínima e máxima
			"heavy",  // light, moderate, heavy ou burst
			7           // seed
		);

		new Simulador(gerador, duracao, quantum).executar();
	}
}
