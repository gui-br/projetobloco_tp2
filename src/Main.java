import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Menu de console do CampusLab. Só lê a entrada, chama o serviço e mostra o resultado.
 */
public class Main {

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern(
        "dd/MM/yyyy"
    );

    public static void main(String[] args) {
        LaboratorioCampusLab lab = new LaboratorioCampusLab();
        try {
            carregarDadosIniciais(lab);
        } catch (RuntimeException e) {
            System.out.println(
                "Erro ao carregar os dados iniciais: " + e.getMessage()
            );
            return;
        }

        Scanner entrada = new Scanner(System.in);
        Usuario usuarioAtivo;
        try {
            usuarioAtivo = lab.buscarUsuarioPorMatricula("SOL-01");
        } catch (RuntimeException e) {
            System.out.println(
                "Erro ao selecionar usuário inicial: " + e.getMessage()
            );
            entrada.close();
            return;
        }

        boolean executando = true;
        System.out.println(
            "=========================================================================="
        );
        System.out.println(
            "            CAMPUSLAB: GERENCIAMENTO DE EQUIPAMENTOS (PB TP2)             "
        );
        System.out.println(
            "=========================================================================="
        );

        while (executando) {
            exibirCabecalhoSessao(usuarioAtivo, lab);
            exibirMenu();

            if (!entrada.hasNextLine()) {
                break;
            }
            String opcao = entrada.nextLine().trim();
            System.out.println();

            try {
                switch (opcao) {
                    case "1" -> listarEquipamentos(lab);
                    case "2" -> solicitarEmprestimo(entrada, lab, usuarioAtivo);
                    case "3" -> cancelarSolicitacao(entrada, lab, usuarioAtivo);
                    case "4" -> consultarMeuHistorico(lab, usuarioAtivo);
                    case "5" -> analisarSolicitacoes(
                        entrada,
                        lab,
                        usuarioAtivo
                    );
                    case "6" -> confirmarRetirada(entrada, lab, usuarioAtivo);
                    case "7" -> registrarDevolucao(entrada, lab, usuarioAtivo);
                    case "8" -> cadastrarEquipamento(
                        entrada,
                        lab,
                        usuarioAtivo
                    );
                    case "9" -> controlarManutencao(entrada, lab, usuarioAtivo);
                    case "10" -> consultarHistoricoGeral(lab, usuarioAtivo);
                    case "11" -> usuarioAtivo = trocarUsuarioAtivo(
                        entrada,
                        lab,
                        usuarioAtivo
                    );
                    case "12" -> exibirUsuariosEPermissoes(lab);
                    case "13" -> cadastrarNovoUsuario(
                        entrada,
                        lab,
                        usuarioAtivo
                    );
                    case "14" -> alterarSituacaoCadastral(
                        entrada,
                        lab,
                        usuarioAtivo
                    );
                    case "15" -> gerenciarDataSimulacao(entrada, lab);
                    case "0" -> {
                        executando = false;
                        System.out.println("Programa encerrado.");
                    }
                    default -> System.out.println(
                        "Opção inválida. Escolha um número do menu."
                    );
                }
            } catch (NumberFormatException e) {
                System.out.println(
                    "[ENTRADA INVÁLIDA] Digite apenas números inteiros válidos."
                );
            } catch (IllegalArgumentException e) {
                System.out.println("[DADOS INVÁLIDOS] " + e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println(
                    "[OPERAÇÃO NÃO PERMITIDA] " + e.getMessage()
                );
            }
        }
        entrada.close();
    }

    private static void carregarDadosIniciais(LaboratorioCampusLab lab) {
        Solicitante aluno = new Solicitante(
            "SOL-01",
            "Nome Completo 1",
            "nomecompleto@email.com",
            "Aluno"
        );
        Solicitante professor = new Solicitante(
            "PROF-01",
            "Nome Completo Professor 1",
            "nomecompleto2@email.com",
            "Professor"
        );
        ResponsavelLaboratorio responsavel = new ResponsavelLaboratorio(
            "RESP-01",
            "Nome Completo Professor 2",
            "nomecompleto3@email.com",
            "Laboratório de Tecnologia"
        );

        lab.cadastrarUsuario(aluno);
        lab.cadastrarUsuario(professor);
        lab.cadastrarUsuario(responsavel);

        // Os códigos de patrimônio continuam os do TP1.
        lab.cadastrarEquipamento(
            responsavel,
            "PAT-010",
            "Notebook Lenovo ThinkPad E14",
            "Notebook 16GB RAM SSD 512GB - Unidade 1",
            "Informática"
        );
        lab.cadastrarEquipamento(
            responsavel,
            "PAT-011",
            "Notebook Lenovo ThinkPad E14",
            "Notebook 16GB RAM SSD 512GB - Unidade 2",
            "Informática"
        );
        lab.cadastrarEquipamento(
            responsavel,
            "PAT-205",
            "Projetor BenQ Full HD",
            "Projetor 3500 lumens HDMI",
            "Multimídia"
        );
        lab.cadastrarEquipamento(
            responsavel,
            "PAT-302",
            "Câmera Sony Alpha A6400",
            "Câmera mirrorless 4K com lente 16-50mm",
            "Audiovisual"
        );
        lab.cadastrarEquipamento(
            responsavel,
            "PAT-410",
            "Microfone Shure SM58",
            "Microfone dinâmico cardioide com cabo XLR",
            "Audiovisual"
        );
    }

    private static void exibirCabecalhoSessao(
        Usuario usuarioAtivo,
        LaboratorioCampusLab lab
    ) {
        System.out.println(
            "\n--------------------------------------------------------------------------"
        );
        // gerarResumo() muda conforme o usuário seja Solicitante ou ResponsavelLaboratorio.
        System.out.println("Usuário ativo: " + usuarioAtivo.gerarResumo());
        System.out.println(
            "Data de referência do laboratório: " +
                lab.getDataReferencia().format(DF)
        );
        System.out.println(
            "--------------------------------------------------------------------------"
        );
    }

    private static void exibirMenu() {
        System.out.println("--- MENU PRINCIPAL ---");
        System.out.println(
            " 1 - [UC01] Listar equipamentos e resumo do inventário"
        );
        System.out.println(" 2 - [UC02] Solicitar empréstimo (Solicitante)");
        System.out.println(
            " 3 - [UC03] Cancelar solicitação pendente (Solicitante)"
        );
        System.out.println(
            " 4 - [UC04] Consultar meu histórico de empréstimos (Solicitante)"
        );
        System.out.println(
            " 5 - [UC05] Analisar solicitações pendentes, autorizar ou rejeitar (Responsável)"
        );
        System.out.println(
            " 6 - [UC06] Confirmar retirada de equipamento autorizado (Responsável)"
        );
        System.out.println(
            " 7 - [UC07] Registrar devolução de equipamento (Responsável)"
        );
        System.out.println(
            " 8 - [UC08] Cadastrar novo equipamento (Responsável)"
        );
        System.out.println(
            " 9 - [UC08] Controlar manutenção de equipamento (Responsável)"
        );
        System.out.println(
            "10 - [UC09] Consultar histórico geral do laboratório (Responsável)"
        );
        System.out.println(
            "11 - Trocar usuário ativo (testa o controle de acesso, RF01 e RNF05)"
        );
        System.out.println("12 - Listar usuários e permissões");
        System.out.println("13 - Cadastrar novo usuário (Responsável)");
        System.out.println(
            "14 - Ativar ou inativar cadastro de usuário (Responsável)"
        );
        System.out.println(
            "15 - Avançar dias ou voltar para hoje (para testar atraso)"
        );
        System.out.println(" 0 - Sair");
        System.out.print("Opção: ");
    }

    private static void listarEquipamentos(LaboratorioCampusLab lab) {
        List<Equipamento> lista = lab.consultarEquipamentos();
        System.out.println(
            "Patrimônio | Equipamento                    | Categoria      | Situação"
        );
        System.out.println(
            "-----------+--------------------------------+----------------+--------------"
        );
        for (Equipamento eq : lista) {
            System.out.println(eq);
        }
        int[] resumo = lab.obterResumoPorStatus();
        StatusEquipamento[] estados = StatusEquipamento.values();
        System.out.println(
            "\nResumo do inventário (" + lista.size() + " unidades):"
        );
        for (int i = 0; i < estados.length; i++) {
            System.out.printf(
                "  - %-14s: %d%n",
                estados[i].getDescricao(),
                resumo[i]
            );
        }
    }

    private static void solicitarEmprestimo(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        System.out.print("Digite o código de patrimônio desejado: ");
        String cod = entrada.nextLine();
        Emprestimo emp = lab.solicitarEmprestimo(ator, cod);
        System.out.println(
            "Solicitação registrada. Protocolo #" + emp.getProtocolo()
        );
        System.out.println(
            "Equipamento " +
                emp.getEquipamento().getCodigoPatrimonio() +
                " reservado (aguardando análise do responsável)."
        );
    }

    private static void cancelarSolicitacao(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        System.out.print("Digite o número do protocolo para cancelar: ");
        int protocolo = Integer.parseInt(entrada.nextLine().trim());
        lab.cancelarSolicitacao(ator, protocolo);
        System.out.println(
            "Solicitação #" +
                protocolo +
                " cancelada. O equipamento voltou a ficar disponível."
        );
    }

    private static void consultarMeuHistorico(
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        List<Emprestimo> historico = lab.consultarHistoricoSolicitante(ator);
        System.out.println(
            "--- Meu histórico de empréstimos (" +
                ator.getNomeCompleto() +
                ") ---"
        );
        if (historico.isEmpty()) {
            System.out.println(
                "Nenhum empréstimo registrado para este usuário até o momento."
            );
            return;
        }
        for (Emprestimo emp : historico) {
            System.out.println(emp.formatarResumo(lab.getDataReferencia()));
        }
    }

    private static void analisarSolicitacoes(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        List<Emprestimo> pendentes = lab.listarSolicitacoesPendentes(ator);
        System.out.println("--- Solicitações aguardando análise ---");
        if (pendentes.isEmpty()) {
            System.out.println("Nenhuma solicitação pendente no momento.");
            return;
        }
        for (Emprestimo emp : pendentes) {
            System.out.println(emp.formatarResumo(lab.getDataReferencia()));
        }
        System.out.print("Informe o número do protocolo: ");
        int protocolo = Integer.parseInt(entrada.nextLine().trim());
        System.out.print("Autorizar (A) ou Rejeitar (R)? ");
        String decisao = entrada.nextLine().trim().toUpperCase();

        if (decisao.equals("A")) {
            Emprestimo autorizado = lab.autorizarSolicitacao(ator, protocolo);
            System.out.println(
                "Solicitação #" +
                    autorizado.getProtocolo() +
                    " autorizada. Use a opção 6 para confirmar a retirada física."
            );
        } else if (decisao.equals("R")) {
            lab.rejeitarSolicitacao(ator, protocolo);
            System.out.println(
                "Solicitação #" +
                    protocolo +
                    " rejeitada. Equipamento liberado para disponível."
            );
        } else {
            System.out.println(
                "Decisão não reconhecida. Nenhuma alteração foi realizada."
            );
        }
    }

    private static void confirmarRetirada(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        List<Emprestimo> autorizadas = lab.listarSolicitacoesAutorizadas(ator);
        System.out.println(
            "--- Solicitações autorizadas aguardando retirada ---"
        );
        if (autorizadas.isEmpty()) {
            System.out.println(
                "Nenhuma solicitação autorizada aguardando retirada."
            );
            return;
        }
        for (Emprestimo emp : autorizadas) {
            System.out.println(emp.formatarResumo(lab.getDataReferencia()));
        }
        System.out.print(
            "Informe o número do protocolo para confirmar a retirada: "
        );
        int protocolo = Integer.parseInt(entrada.nextLine().trim());
        Emprestimo ativo = lab.confirmarRetirada(ator, protocolo);
        System.out.println(
            "Retirada confirmada. Protocolo #" + ativo.getProtocolo()
        );
        System.out.println(
            "Data da retirada: " +
                ativo.getDataRetirada().format(DF) +
                " | Prazo de devolução (7 dias): " +
                ativo.getDataPrevistaDevolucao().format(DF)
        );
    }

    private static void registrarDevolucao(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        System.out.print("Informe o código de patrimônio devolvido: ");
        String cod = entrada.nextLine();
        Emprestimo finalizado = lab.registrarDevolucao(ator, cod);
        System.out.println(
            "Devolução confirmada em " +
                finalizado.getDataEfetivaDevolucao().format(DF) +
                " para o protocolo #" +
                finalizado.getProtocolo() +
                ". Equipamento " +
                finalizado.getEquipamento().getCodigoPatrimonio() +
                " disponível novamente."
        );
    }

    private static void cadastrarEquipamento(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        System.out.println(
            "Categorias válidas: " +
                String.join(", ", LaboratorioCampusLab.CATEGORIAS_VALIDAS)
        );
        System.out.print("Código de patrimônio: ");
        String cod = entrada.nextLine();
        System.out.print("Nome do equipamento: ");
        String nome = entrada.nextLine();
        System.out.print("Descrição: ");
        String desc = entrada.nextLine();
        System.out.print("Categoria: ");
        String cat = entrada.nextLine();

        Equipamento novo = lab.cadastrarEquipamento(ator, cod, nome, desc, cat);
        System.out.println("Equipamento cadastrado como Disponível: " + novo);
    }

    private static void controlarManutencao(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        System.out.print("Informe o código de patrimônio: ");
        String cod = entrada.nextLine();
        System.out.print(
            "Enviar para manutenção (E) ou Concluir manutenção (C)? "
        );
        String acao = entrada.nextLine().trim().toUpperCase();

        if (acao.equals("E")) {
            lab.alterarManutencao(ator, cod, true);
            System.out.println("Equipamento encaminhado para manutenção.");
        } else if (acao.equals("C")) {
            lab.alterarManutencao(ator, cod, false);
            System.out.println(
                "Manutenção concluída. Equipamento disponível novamente."
            );
        } else {
            System.out.println("Opção inválida. Informe E ou C.");
        }
    }

    private static void consultarHistoricoGeral(
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        List<Emprestimo> historico = lab.consultarHistoricoGeral(ator);
        System.out.println("--- Histórico geral do laboratório ---");
        if (historico.isEmpty()) {
            System.out.println("Nenhuma movimentação registrada ainda.");
            return;
        }
        for (Emprestimo emp : historico) {
            System.out.println(emp.formatarResumo(lab.getDataReferencia()));
        }
    }

    private static Usuario trocarUsuarioAtivo(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario atual
    ) {
        System.out.println("Usuários cadastrados:");
        for (Usuario u : lab.listarUsuarios()) {
            System.out.println("  - " + u.gerarResumo());
        }
        System.out.print("Digite a matrícula do usuário desejado: ");
        String mat = entrada.nextLine();
        Usuario escolhido = lab.buscarUsuarioPorMatricula(mat);
        System.out.println(
            "Sessão alterada para: " +
                escolhido.getNomeCompleto() +
                " [" +
                escolhido.getTipoPerfil() +
                "]"
        );
        return escolhido;
    }

    private static void exibirUsuariosEPermissoes(LaboratorioCampusLab lab) {
        System.out.println("--- Usuários cadastrados e permissões ---");
        for (Usuario u : lab.listarUsuarios()) {
            System.out.println(u.gerarResumo());
            String[] permissoes = u.obterPermissoes();
            for (String p : permissoes) {
                System.out.println("    * " + p);
            }
        }
    }

    private static void cadastrarNovoUsuario(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        if (!ator.podeGerenciarLaboratorio()) {
            throw new IllegalStateException(
                "Apenas Responsáveis pelo Laboratório podem cadastrar novos usuários."
            );
        }
        System.out.print("Perfil: Solicitante (S) ou Responsável (R)? ");
        String tipo = entrada.nextLine().trim().toUpperCase();
        System.out.print("Matrícula institucional: ");
        String mat = entrada.nextLine();
        System.out.print("Nome completo: ");
        String nome = entrada.nextLine();
        System.out.print("E-mail institucional: ");
        String email = entrada.nextLine();

        Usuario novo;
        if (tipo.equals("S")) {
            System.out.print("Vínculo: Aluno (A) ou Professor (P)? ");
            String vinc = entrada.nextLine().trim().toUpperCase();
            String vinculo = vinc.equals("P") ? "Professor" : "Aluno";
            novo = new Solicitante(mat, nome, email, vinculo);
        } else if (tipo.equals("R")) {
            System.out.print("Setor de atuação: ");
            String setor = entrada.nextLine();
            novo = new ResponsavelLaboratorio(mat, nome, email, setor);
        } else {
            throw new IllegalArgumentException(
                "Tipo de perfil inválido. Use S ou R."
            );
        }
        lab.cadastrarUsuario(novo);
        System.out.println("Usuário cadastrado: " + novo.gerarResumo());
    }

    private static void alterarSituacaoCadastral(
        Scanner entrada,
        LaboratorioCampusLab lab,
        Usuario ator
    ) {
        System.out.print("Matrícula do usuário: ");
        String mat = entrada.nextLine();
        System.out.print("Ativar (A) ou Inativar (I)? ");
        String op = entrada.nextLine().trim().toUpperCase();
        if (op.equals("A")) {
            lab.alterarSituacaoUsuario(ator, mat, true);
            System.out.println("Cadastro ativado.");
        } else if (op.equals("I")) {
            lab.alterarSituacaoUsuario(ator, mat, false);
            System.out.println(
                "Cadastro inativado. O usuário não poderá realizar novas solicitações (RN02)."
            );
        } else {
            System.out.println("Opção inválida. Informe A ou I.");
        }
    }

    private static void gerenciarDataSimulacao(
        Scanner entrada,
        LaboratorioCampusLab lab
    ) {
        System.out.print(
            "Avançar dias (digite o número de dias) ou digite 0 para resetar para hoje: "
        );
        int dias = Integer.parseInt(entrada.nextLine().trim());
        if (dias == 0) {
            lab.resetarDataReferencia();
            System.out.println(
                "Data de referência restaurada para hoje: " +
                    lab.getDataReferencia().format(DF)
            );
        } else {
            lab.avancarDiasSimulacao(dias);
            System.out.println(
                "Data de referência avançada para: " +
                    lab.getDataReferencia().format(DF)
            );
        }
    }
}
