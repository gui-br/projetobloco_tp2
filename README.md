# CampusLab, Projeto de Bloco (PB TP2)

Instituto Infnet - Análise de Sistemas  
Projeto de Bloco: Desenvolvimento Back-End (PB TP2)  
Aluno: Guilherme Rocha
Java 21 (LTS) - IntelliJ IDEA Community Edition

## O que é este trabalho

O CampusLab controla os equipamentos e os empréstimos de um laboratório. Ele cresce a cada TP. No TP1 levantei os requisitos (RF01 a RF12, RNF01 a RNF06), as regras de negócio (RN01 a RN05) e os casos de uso (UC01 a UC09), e fiz um programa simples sem classes.

No TP2 transformei isso em um modelo de classes e em código orientado a objetos:

- Diagrama de classes e três pares de diagramas de sequência e comunicação, para os cenários UC02, UC05/UC06 e UC07. Os arquivos editáveis estão em `docs/`.
- Código Java em `src/`. `Usuario` é abstrata e tem duas subclasses, `Solicitante` e `ResponsavelLaboratorio`. `Equipamento` e `Emprestimo` controlam sua própria situação.
- Coleções e arrays: `Map<String, Usuario>`, `Map<String, Equipamento>`, `List<Emprestimo>`, `String[] CATEGORIAS_VALIDAS`, `String[] obterPermissoes()` e `int[] obterResumoPorStatus()`.
- Tratamento de exceções nos pontos críticos com `IllegalArgumentException`, `IllegalStateException` e `NumberFormatException`.
- Um PDF único, `docs/Documento_Modelagem_CampusLab_TP2.pdf`, com os diagramas e o relatório de rastreabilidade entre modelo e código.

## Estrutura

```text
.
├── README.md
├── docs/
│   ├── Documento_Modelagem_CampusLab_TP2.pdf
│   └── *.drawio
└── src/
    ├── Usuario.java
    ├── Solicitante.java
    ├── ResponsavelLaboratorio.java
    ├── Equipamento.java
    ├── StatusEquipamento.java
    ├── Emprestimo.java
    ├── StatusEmprestimo.java
    ├── LaboratorioCampusLab.java
    └── Main.java
```

## Como compilar e executar

No terminal, dentro desta pasta:

```bash
mkdir -p out
javac --release 21 -encoding UTF-8 -d out src/*.java
java -cp out Main
```

No IntelliJ, abra o projeto com o JDK 21 e execute `Main`.

## Uso de IA

Usei IA para revisar, expandir, organizar e formatar os textos, gerar os arquivos `.drawio` com o MCP gratuito do draw.io a partir da modelagem do projeto, controlar tarefas, revisar conceitos e tirar dúvidas, transformar um monte de anotações em um txt em um README bem formatado, centralizar imagem no word e deixar o pdf bonito e mais legível, me ajudar com roteiro do video porque tenho extrema dificuldade de me gravar, e fazer uma validação geral para saber que não esqueci de nada.
