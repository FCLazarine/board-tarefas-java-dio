# Board de Tarefas em Java ☕ | Desafio DIO

Projeto de console inspirado no desafio de board de tarefas da DIO. Nesta versão de estudo, tudo funciona **sem banco externo**: os dados são salvos automaticamente em `boards.dat` usando serialização Java. **Não é uma reprodução exata da versão JDBC/MySQL com migrations.**

## Funcionalidades
- Criar, listar, abrir e excluir boards.
- Criar cards com título e descrição.
- Visualizar cards separados nas colunas INICIAL, EM_ANDAMENTO, CONCLUIDO e CANCELADO.
- Avançar cards, seguindo a ordem das colunas.
- Cancelar cards que ainda não foram concluídos.
- Bloquear e desbloquear cards informando o motivo.
- Consultar o histórico de ações de cada card.
- Salvar e recuperar boards ao reiniciar o programa.

## Requisitos
- Java JDK 17 ou superior
- Maven 3.8+ (ou use `javac`/`java` abaixo)

## Executar com Maven
Na pasta onde está `pom.xml`:

```bash
mvn compile exec:java
```

## Executar sem Maven
Na pasta do projeto, em Linux/macOS:
```bash
mkdir -p out
javac -encoding UTF-8 -d out src/main/java/br/com/fernando/board/*.java
java -cp out br.com.fernando.board.Main
```
No Windows PowerShell:
```powershell
mkdir out
javac -encoding UTF-8 -d out src/main/java/br/com/fernando/board/*.java
java -cp out br.com.fernando.board.Main
```

## Testes automatizados
```bash
mvn test
```

## Segurança
- `boards.dat` só é aceito se contiver as classes esperadas pelo projeto; arquivos com outras classes ou corrompidos são recusados e mantidos intactos.
- A gravação usa um arquivo temporário e substitui o original apenas no final, reduzindo o risco de perda de dados se o programa for interrompido.
- Caracteres de controle são removidos dos textos digitados e exibidos.
- Os dados **não são criptografados**: não guarde senhas ou informações sigilosas nos cards.

## Sugestão de teste manual
1. Crie um board `Estudos Java`.
2. Abra o board e crie o card `Aprender Maven`.
3. Visualize o board: card estará em `INICIAL`.
4. Avance o card para `EM_ANDAMENTO`.
5. Bloqueie o card informando um motivo; tente avançar (a ação será impedida).
6. Desbloqueie, avance para `CONCLUIDO` e confira o histórico.
7. Reinicie o programa e veja que os dados permaneceram salvos.

## Estrutura
```text
src/main/java/br/com/fernando/board/
  Main.java           # Menus e leitura de dados
  Board.java          # Quadro e seus cards
  Card.java           # Regras de negócio dos cards
  Armazenamento.java  # Leitura e gravação segura de boards.dat
  Texto.java          # Remoção de caracteres de controle
src/test/java/        # Testes automatizados (JUnit 5)
pom.xml
README.md
.gitignore
```

## Próximos passos para aproximar do projeto DIO
Trocar o arquivo de persistência por MySQL + JDBC, criar DAO/Service separados, usar migrations (por exemplo, Flyway ou Liquibase) e permitir colunas personalizadas, caso solicitado na descrição do seu desafio específico.
