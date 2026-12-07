# Relatório Técnico : Projeto de Programação Orientada a Objetos

* **Nome do Projeto:** RachouTT
* **Integrantes:** 
  * Roger Levi Forte de Brito | 601576 | https://github.com/rogerflevi9 
  * Davi Carvalho Lira | 605144 | https://github.com/daviclira8
  * Renan Araujo Gonzalez | 598800 | https://github.com/RenanAraujoGonzalez
* **Linguagem / Versão:** Java 25.0.5
* **Link do Repositório:** https://github.com/daviclira8/RachouTT

---

## 1. Visão Geral e Arquitetura

### 1.1. Objetivo da Aplicação
> *Descreva em um parágrafo qual problema o sistema resolve e quem são seus usuários principais.*
Sistema de gerenciamento de rachas, que pode ser utilizado tanto na organização de campeonatos de futebol, como para um simples racha na casa de um amigo, o nosso sistema classifica os jogadores, divide os times, prepara as fases de grupos e classificatórias, guarda as estatisticas e titulos dos times e dos jogadores. Esse sistema pode ser útil para organização de rachas de amigos, ou até mesmo para um dono de um campo, que queira guardar as estatisticas de cada racha e organiza-los para vender e consequentemente obter um diferencial para o seu campo.

### 1.2. Organização de Pastas e Pacotes
> *Explique como o código foi dividido (ex: modelos/domi­nio, serviços/regras de negócio, exceções, interface com usuário) e qual a responsabilidade de cada camada.*
O código-fonte está organizado em `src/` por pacotes que agrupam a interface, as entidades do domínio e as regras de negócio:

* **`Main.java`** — ponto de entrada. Apresenta as opções de interface gráfica, terminal, reset dos dados ou saída; carrega o estado salvo em `rachoutt.ser`, inicia a interface escolhida e registra o salvamento do estado no encerramento.
* **`GUI/`** — interface gráfica Swing. `MainFrame` monta a janela principal, `Dialogos` centraliza mensagens ao usuário e **`GUI/telas/`** contém os painéis de jogadores, rachas, partidas, fases e rankings.
* **`CLI/`** — interface de terminal. `Menus` organiza a navegação, `Leituras` lê e valida entradas, `PedidosInformacoes` conduz os cadastros e consultas, e `Funcoes` executa ações e apresenta resultados.
* **`jogador/`** — entidades e regras relacionadas a jogadores e times, incluindo `Jogador`, `Time`, `Posicao`, cadastro, escalação e contratos de avaliação e pagamento. **`jogador/estatisticas/`** reúne estatísticas, tipos de ranking e liderança estatística.
* **`racha/`** — representa e gerencia os eventos (`Racha` e `GerenciadorRachas`), controla seus estados e contém exceções próprias do domínio.
* **`fases/`** — regras das fases do torneio, dos grupos, das partidas e do mata-mata.
* **`sorteio/`** — contrato `EstrategiaSorteio` e implementações para sorteio aleatório e equilibrado.
* **`persistencia/`** — `EstadoAplicacao` reúne o estado mantido pela aplicação e `PersistenciaEstado` carrega, salva e reseta esse estado em arquivo.
* **`exceptions/`** — exceções de suporte à interface, como `OpcaoInvalidaException`. As exceções específicas do domínio ficam junto aos pacotes correspondentes.

---

## 2. Aplicações dos Pilares de POO

> **Instruções:** Para cada conceito abaixo, aponte **onde** ele foi aplicado no código (nome da classe/arquivo), **explique a motivação** (por que essa foi a melhor escolha) e inclua um **pequeno trecho de código** ilustrativo.

### 2.1. Abstrações e Principais Classes
* **Principais entidades modeladas:** Jogador: Representar os participantes, armazenando informações pessoais, avaliações, posições e estatísticas.
Time: 	Representar uma equipe, armazenando seus jogadores, respectivas posições e permitindo sugerir uma escalação.
Racha: Representar um evento esportivo, gerenciando suas informações, participantes confirmados, equipes, custos e estados.
Rachas: 	Centralizar o gerenciamento dos rachas cadastrados no sistema. 
* **Justificativa:** Características mais simples, que apenas descrevem uma entidade, foram representadas como atributos. Por exemplo, a data, o local e o custo total são atributos da classe Racha, enquanto Time constitui uma classe independente por possuir seus próprios atributos e comportamentos, como adicionar jogadores, calcular a soma das avaliações e sugerir escalações.

### 2.2. Encapsulamento
* **Onde foi aplicado:** EstatisticaJogador, LiderEstatistica, NotaInvalidaException, TipoEstatistica, CadastroInvalidoException, Escalacao, Jogador, JogadoresCadastrados, JogadorNaoConfirmadoException, Time, GerenciadorRacha, Racha, SorteioAleatorio, SorteioEquilibrado, SorteioInvalidoException.
* **Motivação:** O encapsulamento foi utilizado para proteger os atributos internos dos objetos contra modificações indevidas. Os atributos foram declarados com o modificador de acesso private, permitindo que suas alterações ocorram por meio de métodos específicos que respeitam as regras de negócio do sistema. Na classe Time, por exemplo, a inclusão de um jogador é realizada pelo método adicionarJogador(), que verifica a validade dos parâmetros e impede a duplicação de jogadores na equipe. Além disso, o retorno de cópias não modificáveis das coleções, utilizando métodos como List.copyOf() e Set.copyOf(), impede que outras classes alterem diretamente as estruturas internas do objeto.

Exemplo de código: 
```java
public void adicionarJogador(Jogador j, Posicao posicao) {
    if (j == null) {
        throw new RachaException("Jogador nulo.");
    }

    if (posicao == null) {
        throw new RachaException("Posição nula.");
    }

    if (jogadores.contains(j)) {
        throw new RachaException("O jogador já pertence ao time.");
    }

    jogadores.add(j);
    posicoes.put(j, posicao);
}
```
### 2.3. Herança e Classes Abstratas
* **Hierarquia // Cole aqui um pequeno trecho demonstrando encapsulamento e proteção de regra de negócio criada:** RachaException e todas as suas subclasses associadas: CadastroInvalidoException, JogadorNaoConfirmadoExecption, SorteioInvalidoException, NotaInvalidaException, TorneioInvalidoException. 
* **Motivação:** A herança foi aplicada na construção de uma hierarquia de exceções personalizadas. A classe RachaException representa uma exceção genérica relacionada ao domínio do sistema, enquanto suas subclasses representam situações de erro mais específicas. Essa estrutura permite reaproveitar os mecanismos de armazenamento e recuperação de mensagens de erro fornecidos pela superclasse RuntimeException, além de permitir que cada subclasse possua informações específicas relacionadas ao erro ocorrido.
A relação "é um" faz sentido nesse contexto, pois uma CadastroInvalidoException, por exemplo, é uma RachaException, assim como uma SorteioInvalidoException também é uma RachaException. Essa hierarquia possibilita tanto a captura genérica das exceções do domínio quanto o tratamento individual de erros específicos.

```java
public class CadastroInvalidoException extends RachaException {

    private String campo;

    public CadastroInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
```

DAVI DEVE COLOCAR O QUE IMPLEMENTOU DE CLASSE ABSTRATA


### 2.4. Polimorfismo
* **Cenário de uso:** O polimorfismo foi aplicado no sistema de sorteio de equipes, permitindo que diferentes algoritmos de distribuição dos jogadores sejam utilizados por meio de um mesmo contrato.
Foram desenvolvidas duas estratégias de sorteio:
SorteioAleatorio: distribui os jogadores de maneira aleatória, buscando manter a quantidade de participantes equilibrada entre as equipes. SorteioEquilibrado: considera as avaliações e posições dos jogadores, buscando reduzir as diferenças de nível técnico entre as equipes e distribuir os goleiros adequadamente.
Embora possuam implementações diferentes, ambas disponibilizam o mesmo método sortear() definido pela interface EstrategiaSorteio.
* **Classe/Método envolvido:** Racha.sortearTimes() e EstrategiaSorteio.sortear().

```java
@Override
public void sortearTimes(EstrategiaSorteio estrategia) {

    // Validações das regras

    this.times = estrategia.sortear(posicoesConfirmadas, qtdTimes);

    this.status = StatusRacha.TIMES_SORTEADOS;
}
```

### 2.5. Interfaces (Contratos)
* **Interface(s) criada(s):** EstrategiaSorteio
* **Motivação:** A interface EstrategiaSorteio foi criada para estabelecer um contrato comum entre os diferentes algoritmos responsáveis pela formação de equipes. Independentemente da lógica utilizada internamente, todas as estratégias devem receber os jogadores com suas respectivas posições, receber a quantidade de equipes desejada e retornar uma lista de times. A utilização de uma interface permite desacoplar a classe Racha das implementações concretas dos algoritmos, uma vez que ela passa a depender apenas do contrato definido.
Essa abordagem facilita a manutenção, a realização de testes e a expansão do sistema com novas estratégias de sorteio.
```java
public interface EstrategiaSorteio {

    List<Time> sortear(
        Map<Jogador, Posicao> posicoesConfirmadas,
        int qtdTimes
    );
}
public class SorteioEquilibrado implements EstrategiaSorteio {

    @Override
    public List<Time> sortear(
            Map<Jogador, Posicao> posicoesConfirmadas,
            int qtdTimes) {

        validarDados(posicoesConfirmadas, qtdTimes);

        // Criação das equipes, ordenação por nota
        // e distribuição equilibrada dos jogadores.
    }
}
```

---

## 3. Tratamento de Exceções

> *Liste as exceções personalizadas criadas para proteger as regras de negócio da aplicação*

| Exceção | Quando ocorre | Onde é tratada |
|---|---|---|
| `RachaException` | Regra de negócio do racha violada, como dados inválidos ou operação incompatível com o estado atual. | Na CLI, `PedidosInformacoes.pedirCriacaoRacha()` e `pedirBuscaRacha()`, além de `Funcoes` nos fluxos de confirmações, sorteio, fases, partidas e finalização, capturam `RachaException` e exibem sua mensagem. Na GUI, as ações correspondentes capturam `RuntimeException` e mostram o erro em diálogo. |
| `CadastroInvalidoException` | Dados inválidos no cadastro ou edição de jogador, como nome em formato inválido, nome duplicado ou posição nula. | Na CLI, `PedidosInformacoes.pedirCadastroIniciante()`, `pedirCadastroVeterano()` e `pedirNomeDisponivel()` capturam a exceção e informam o erro. Na GUI, o fluxo de cadastro em `JogadoresPanel.cadastrarJogador()` captura `RuntimeException` e exibe o erro. |
| `JogadorNaoConfirmadoException` | Tentativa de remover confirmação de presença de um jogador que não está confirmado no racha. | É capturada como `RachaException` em `CLI.Funcoes.removerJogadorRacha()`. Na GUI, `RachaDetalhePanel.alterarConfirmacao()` captura `RuntimeException` e exibe o erro. |
| `SorteioInvalidoException` | Não há jogadores suficientes para formar a quantidade de times solicitada. | É capturada como `RachaException` em `CLI.Funcoes.criarTimesRacha()`. Na GUI, `RachaDetalhePanel.criarTimes()` captura `RuntimeException` e exibe o erro. |
| `NotaInvalidaException` | Nota de jogador fora do intervalo permitido, de 0 a 10, ou não finita. | Na CLI, `PedidosInformacoes.pedirNotaInicial()`, `pedirHistoricoLinha()` e `pedirHistoricoGol()` capturam a exceção e solicitam uma entrada válida. Na GUI, o fluxo de cadastro em `JogadoresPanel.cadastrarJogador()` captura `RuntimeException` e exibe o erro. |
| `TorneioInvalidoException` | Operação de torneio inválida, como iniciar uma etapa sem cumprir os pré-requisitos ou alterar uma partida encerrada. | É capturada como `RachaException` em `CLI.Funcoes.comecarFaseDeGrupos()`, `registrarPartida()`, `comecarMataMata()` e `avancarRodadaMataMata()`. Na GUI, as ações de fase, partida e mata-mata capturam `RuntimeException` e exibem o erro. |

As exceções específicas listadas acima herdam de `RachaException`; por isso, vários fluxos da CLI as capturam pelo tipo base. A interface gráfica as trata como `RuntimeException` nos callbacks das ações.

---

## 4. Desafios Técnicos e Evolução do Código

> *Relate brevemente uma dificuldade enfrentada durante a modelagem ou implementação e como vocês refatoraram o código para resolver o problema.*

Um dos principais desafios enfrentados durante o desenvolvimento foi a modelagem das posições dos jogadores. Inicialmente, o sistema previa uma hierarquia com classes específicas para goleiros e jogadores de linha. Entretanto, identificamos que essa estrutura poderia limitar a flexibilidade da aplicação, uma vez que um mesmo jogador pode atuar em posições diferentes a cada racha.
Para solucionar esse problema, refatoramos a modelagem, utilizando uma única classe Jogador associada ao enum Posicao. Além disso, implementamos uma estrutura Map<Jogador, Posicao> para armazenar a posição escolhida por cada participante no momento da confirmação de presença.
Essa alteração exigiu adaptações nos métodos de confirmação, sorteio de equipes, sugestão de escalação e cálculo de pagamentos. Como resultado, obtivemos uma modelagem mais flexível, com menor duplicação de código e maior fidelidade às regras de negócio da aplicação.

---
 
## 5. Instruções de Execução

### 5.1. Pré-requisitos e Comandos para Rodar
* **Dependências:** nenhuma biblioteca externa. O projeto utiliza as APIs padrão do Java.
* **Pré-requisito:** JDK 11 ou superior, com `java` e `javac` disponíveis no terminal. Java 25.0.5 a versão utilizada no projeto.
* **Compilação:** na raiz do repositório, execute:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

* **Execução:**

```bash
java -cp out Main
```

No menu inicial, escolha `2` para abrir a interface de terminal (CLI) ou `1` para abrir a interface gráfica. O estado é carregado e salvo em `rachoutt.ser`, no diretório de execução. Para testar sem dados anteriores, a opção `3` do menu inicial apaga os dados salvos após confirmação com `s`.

### 5.2. Roteiro para Validação (Passo a Passo)
O sistema aplica encapsulamento mantendo a coleção de jogadores privada e expondo uma cópia não modificável. Também valida o nome antes do cadastro (não vazio, formato permitido e sem duplicidade, ignorando maiúsculas/minúsculas) e restringe notas ao intervalo de 0 a 10.

Trecho representativo das validações em `JogadoresCadastrados` e `Jogador`:

```java
private final Map<Long, Jogador> jogadores = new HashMap<>();

public List<Jogador> listarJogadores() {
    return List.copyOf(jogadores.values());
}

public String validarNomeDisponivel(String nome) {
    if (nome == null) {
        throw new CadastroInvalidoException("Nome");
    }

    String nomeLimpo = nome.trim();
    if (!nomeLimpo.matches("\\p{L}+( \\p{L}+)*")) {
        throw new CadastroInvalidoException("Nome");
    }
    if (jogadores.values().stream()
            .anyMatch(j -> j.getNome().equalsIgnoreCase(nomeLimpo))) {
        throw new CadastroInvalidoException("Jogador já cadastrado");
    }
    return nomeLimpo;
}

public static void validarNota(double nota) throws NotaInvalidaException {
    if (!Double.isFinite(nota) || nota < 0.0 || nota > 10.0) {
        throw new NotaInvalidaException(nota);
    }
}
```

1. **Fluxo Principal (Sucesso) — cadastrar e listar jogador:**
   1. Inicie o programa e escolha `2` (Terminal/CLI).
   2. No menu principal, escolha `1` (Jogadores) e, em seguida, `1` (Cadastrar Jogador).
   3. Informe `0` para indicar que o jogador não possui histórico de partidas.
   4. Digite `Ana` como nome, escolha `4` (Atacante) e informe `8.5` como nota inicial.
   5. No menu Jogadores, escolha `4` (Listar Jogador). **Resultado esperado:** Ana aparece na lista com o ID atribuído pelo sistema. Quando solicitado, digite `0` para voltar ao menu Jogadores.
   6. Escolha `0` para voltar ao menu principal e `0` novamente para sair. O estado será salvo no encerramento.

2. **Fluxo de Exceção (Erro esperado) — nota fora do intervalo:**
   1. Inicie o programa e escolha `2` (Terminal/CLI), `1` (Jogadores) e `1` (Cadastrar Jogador).
   2. Informe `0` para jogador sem histórico, digite `Bruno`, escolha `4` (Atacante) e informe `11` como nota.
   3. **Resultado esperado:** `NotaInvalidaException` é capturada durante a entrada e a CLI exibe `Nota inválida. Digite um valor entre 0 e 10.`. O sistema solicita a nota novamente; informe `7` para concluir o cadastro.

3. **Fluxo de Exceção (Erro esperado) — nome duplicado:**
   1. Com `Ana` já cadastrada, inicie outro cadastro de jogador: no menu Jogadores, escolha `1` (Cadastrar Jogador) e informe `0` (sem histórico).
   2. Digite `Ana` como nome.
   3. **Resultado esperado:** a exceção `CadastroInvalidoException` é tratada pelo fluxo de cadastro e a CLI exibe `ERRO: Campo inválido no cadastro: Jogador já cadastrado`, solicitando outro nome.

