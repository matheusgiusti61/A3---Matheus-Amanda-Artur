# A3 – Simulador de Escalonamento Multicore

**Equipe:** Matheus, Amanda e Artur
**Disciplina:** Sistemas Computacionais e Segurança

Simulador em Java de um sistema operacional com **2 núcleos (CPU 1 e CPU 2)** que recebe
processos do gerador do professor ([palma1607/java-simulador-processo](https://github.com/palma1607/java-simulador-processo)),
controla uma fila de admissão com limite e escala os processos com uma estratégia própria.

## Como rodar

No Eclipse: abrir o projeto `A3 Matheus, Amanda e Artur` e executar `Main.java`.

Pelo terminal:

```bash
cd "A3 Matheus, Amanda e Artur"
javac -encoding UTF-8 -d bin src/*.java
java -cp bin Main
```

A saída completa de uma execução está em [`A3 Matheus, Amanda e Artur/resultados/saida.txt`](A3%20Matheus,%20Amanda%20e%20Artur/resultados/saida.txt).

## Organização do código

| Classe | O que faz |
|---|---|
| `ProcessGenerator` | Gerador do professor (sem alterações) |
| `Process` | Um processo: id, chegada, tempo de execução, tempo restante, prioridade |
| `FilaProcessos` | Fila simples (usada para a fila de admissão e a de prontos) |
| `Escalonador` | **Nossa estratégia**: decide qual processo vai para a CPU |
| `CPU` | Um núcleo: executa 1 processo por vez, conta o quantum e guarda a linha do tempo |
| `Simulador` | Relógio da simulação, filas, admissão, tela e indicadores |
| `Main` | Roda a demonstração e os 4 cenários com os parâmetros do professor |

## Como a simulação funciona (a cada tick do relógio)

1. **Chegadas:** os processos criados pelo gerador entram na **fila externa de admissão**.
2. **Admissão:** enquanto houver vaga (no máximo **10 processos** dentro do sistema = fila de prontos + CPUs),
   o primeiro da fila de admissão passa para a **fila de prontos** (ordem de chegada).
3. **Escalonamento:** cada CPU livre pede ao `Escalonador` o melhor processo da fila de prontos.
   Como o processo é **retirado** da fila ao ser escolhido, ele nunca pode estar nas duas CPUs ao mesmo tempo.
4. **Execução:** cada CPU ocupada executa 1 unidade de tempo e diminui o tempo restante do processo.
5. **Verificação:**
   - se o processo terminou → vai para finalizados e a CPU fica livre;
   - se usou o **quantum de 4** → volta para a fila de prontos e o escalonador escolhe de novo.

## Estratégia de escalonamento

Nossa estratégia é uma **prioridade com envelhecimento + menor tempo restante**, com quantum de 4.

**Critério de seleção:** vence o processo com a menor **prioridade efetiva** (1 = mais importante).

```
prioridade efetiva = prioridade original − (ticks esperando na fila de prontos / 10)
```

Ou seja, a cada 10 ticks parado na fila, o processo sobe 1 nível de prioridade.
Quando ele ganha a CPU, esse contador volta a zero.

**Desempate:**
1. menor **tempo restante** (termina rápido e libera vaga para quem está na admissão);
2. quem **chegou primeiro**.

**Distribuição entre os núcleos:** não existe CPU "fixa" para um processo. Sempre que um núcleo fica
livre, ele pega o melhor processo da fila naquele momento. A CPU 1 é verificada primeiro.

**Fim do quantum:** o processo não finalizado volta para a fila de prontos e disputa de novo com todos.
Isso permite que um processo mais importante que chegou depois passe na frente.

**Admissão:** a fila externa é atendida por ordem de chegada (justo e simples). O limite de 10 pode ser
mudado em `Main.LIMITE_ADMITIDOS`.

### Por que o envelhecimento?

Sem ele, em alta demanda sempre existe algum processo de prioridade 1 ou 2 na fila,
e os de prioridade 4 e 5 ficam esperando muito tempo (*starvation*). Testamos as duas versões:

| Cenário | Espera média sem envelhecimento | Espera média com envelhecimento | **Maior espera** sem | **Maior espera** com |
|---|---|---|---|---|
| moderate | 76,14 | 92,37 | 1031 | **208** |
| heavy | 658,88 | 680,04 | 2032 | **1359** |
| burst | 161,78 | 180,18 | 1228 | **383** |

O envelhecimento aumenta um pouco a média, mas **reduz muito o pior caso**: nenhum processo fica esquecido.

## Visualização

A demonstração (parte 1 do `Main`) mostra a cada tick:

```
------------------------------------------------------------
Relógio: t = 4
Fila de admissão (0): (vazia)
Fila de prontos  (2/10): P3(10) P1(2)
CPU1: P4(2) quantum 0/4
CPU2: P2(3) quantum 3/4
Finalizados (0): (nenhum)
   >> Quantum esgotado: P2 voltou para a fila de prontos
```

`P3(10)` = processo 3, faltam 10 unidades de tempo.

No final aparece a **linha do tempo de cada núcleo** (evidência de que os dois rodam juntos):

```
t     0    1    2    3    4    5    6    7    8    9    10   11   12 ...
CPU1  P1   P1   P1   P1   P4   P4   P5   P5   P5   P5   P5   P5   P5 ...
CPU2  --   P2   P2   P2   P2   P2   P2   P6   P6   P6   P6   P6   P9 ...
```

## Experimentos

Parâmetros do professor: duração = 1000, execução = 2 a 12, prioridade = 1 a 5, semente = 20261107.
Nossos: quantum = 4, limite de admitidos = 10.

| Perfil | Gerados | Admitidos | Finalizados | Aguardando admissão* | Espera média | Conclusão média | CPU1 | CPU2 | Tempo após a geração |
|---|---|---|---|---|---|---|---|---|---|
| light | 145 | 145 | 145 | 0 | 0,01 | 7,24 | 74,6% | 30,1% | 1 |
| moderate | 335 | 335 | 335 | 39 | 92,37 | 99,28 | 99,9% | 99,7% | 160 |
| heavy | 670 | 670 | 670 | 373 | 680,04 | 687,03 | 100,0% | 99,9% | 1346 |
| burst | 387 | 387 | 387 | 90 | 180,18 | 187,12 | 100,0% | 99,8% | 344 |

\* quantidade na fila de admissão no instante em que o gerador parou (t = 1000).
Todos os processos admitidos e pendentes são finalizados; "tempo após a geração" é quanto tempo
o sistema levou, depois de t = 1000, para esvaziar tudo.

## Análise dos resultados

- **Baixa demanda (light):** chega em média 1 processo a cada 7 ticks e cada um precisa de ~7 ticks.
  Quase ninguém espera (0,01). A CPU 1 fica com mais trabalho (74,6%) porque é verificada primeiro;
  a CPU 2 só é usada quando a CPU 1 está ocupada.
- **Demanda moderada:** a demanda (~1 processo a cada 3 ticks × 7 ticks ≈ 2,3 de CPU por tick) já passa
  um pouco da capacidade de 2 núcleos. As CPUs ficam ~100% ocupadas e a fila de admissão cresce até 39.
- **Alta demanda (heavy):** a demanda é ~4,7 de CPU por tick, mais que o dobro da capacidade.
  Nenhuma estratégia consegue evitar a fila: o sistema fica saturado, a fila de admissão chega a 373
  e são necessários mais 1346 ticks depois do fim da geração para terminar tudo. O limite de admissão
  protege o sistema: dentro dele nunca há mais de 10 processos disputando as CPUs.
- **Picos (burst):** nos períodos de pico a fila cresce, e nos períodos calmos o sistema recupera.
  O resultado fica entre o moderado e o heavy.
- Em todos os cenários com carga, a utilização dos dois núcleos fica perto de 100%: **nenhum núcleo fica
  parado enquanto há processo esperando.**

### Vantagens

- Processos importantes (prioridade baixa) são atendidos primeiro.
- O desempate por menor tempo restante faz processos curtos terminarem rápido e liberarem vagas.
- O envelhecimento impede que processos de prioridade 5 fiquem esperando para sempre.
- O quantum de 4 com reavaliação evita que um processo longo segure a CPU.
- Os dois núcleos são usados ao máximo.

### Limitações

- A espera média em alta demanda é grande, mas isso vem da falta de capacidade (2 núcleos), não da estratégia.
- O envelhecimento piora um pouco a espera média em troca de um pior caso muito melhor.
- A fila de admissão é por ordem de chegada: um processo de prioridade 1 pode ficar esperando lá fora
  atrás de processos menos importantes.
- Na carga baixa a CPU 1 trabalha mais que a CPU 2 (não afeta o tempo, só a distribuição).

## O que mudar facilmente (para a apresentação)

| Quero mudar... | Onde |
|---|---|
| Limite de processos admitidos | `Main.LIMITE_ADMITIDOS` |
| Quantum | `Main.QUANTUM` |
| Velocidade do envelhecimento | `Escalonador.INTERVALO_ENVELHECIMENTO` |
| Ordem dos critérios (ex.: tempo antes de prioridade) | `Escalonador.passaNaFrente` |
| Perfil / semente / duração | constantes no topo do `Main` |
