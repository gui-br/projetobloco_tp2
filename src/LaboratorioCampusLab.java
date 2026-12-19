import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda usuários, equipamentos e empréstimos e implementa os casos de uso UC01 a UC09
 * com as regras RN01 a RN05.
 */
public class LaboratorioCampusLab {

    public static final String[] CATEGORIAS_VALIDAS = {
        "Informática",
        "Multimídia",
        "Audiovisual",
        "Eletrônica",
        "Instrumentação",
    };

    private final Map<String, Usuario> usuarios;
    private final Map<String, Equipamento> equipamentos;
    private final List<Emprestimo> emprestimos;
    private int proximoProtocolo;
    private LocalDate dataReferencia;

    public LaboratorioCampusLab() {
        this.usuarios = new LinkedHashMap<>();
        this.equipamentos = new LinkedHashMap<>();
        this.emprestimos = new ArrayList<>();
        this.proximoProtocolo = 101;
        this.dataReferencia = LocalDate.now();
    }

    public LocalDate getDataReferencia() {
        return dataReferencia;
    }

    /**
     * Avança a data de referência para testar atrasos sem mexer no relógio do sistema (RN02, RN03).
     */
    public void avancarDiasSimulacao(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException(
                "Informe uma quantidade positiva de dias para simulação."
            );
        }
        this.dataReferencia = this.dataReferencia.plusDays(dias);
    }

    public void resetarDataReferencia() {
        this.dataReferencia = LocalDate.now();
    }

    // Usuários (RF01, RF02, RNF05)

    public void cadastrarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException(
                "O usuário informado não pode ser nulo."
            );
        }
        String chave = usuario.getMatricula();
        if (usuarios.containsKey(chave)) {
            throw new IllegalArgumentException(
                "Já existe usuário cadastrado com a matrícula " + chave + "."
            );
        }
        usuarios.put(chave, usuario);
    }

    public Usuario buscarUsuarioPorMatricula(String matricula) {
        String chave = normalizarCodigo(matricula, "matrícula");
        Usuario usuario = usuarios.get(chave);
        if (usuario == null) {
            throw new IllegalArgumentException(
                "Usuário com matrícula " + chave + " não encontrado."
            );
        }
        return usuario;
    }

    public List<Usuario> listarUsuarios() {
        return Collections.unmodifiableList(new ArrayList<>(usuarios.values()));
    }

    public void alterarSituacaoUsuario(
        Usuario ator,
        String matriculaAlvo,
        boolean ativo
    ) {
        exigirResponsavel(ator);
        Usuario alvo = buscarUsuarioPorMatricula(matriculaAlvo);
        if (ativo) {
            alvo.ativar();
        } else {
            alvo.inativar();
        }
    }

    // UC01 e UC08: equipamentos e manutenção (RF03, RF04, RF10, RN05)

    public Equipamento cadastrarEquipamento(
        Usuario ator,
        String codigoPatrimonio,
        String nome,
        String descricao,
        String categoria
    ) {
        exigirResponsavel(ator);
        String chave = normalizarCodigo(
            codigoPatrimonio,
            "código de patrimônio"
        );
        if (equipamentos.containsKey(chave)) {
            throw new IllegalArgumentException(
                "Já existe equipamento cadastrado com o patrimônio " +
                    chave +
                    "."
            );
        }
        String categoriaNormalizada = validarCategoria(categoria);
        Equipamento novo = new Equipamento(
            chave,
            nome,
            descricao,
            categoriaNormalizada
        );
        equipamentos.put(chave, novo);
        return novo;
    }

    public List<Equipamento> consultarEquipamentos() {
        return Collections.unmodifiableList(
            new ArrayList<>(equipamentos.values())
        );
    }

    public List<Equipamento> consultarEquipamentosDisponiveis() {
        List<Equipamento> disponiveis = new ArrayList<>();
        for (Equipamento eq : equipamentos.values()) {
            if (eq.estaDisponivel()) {
                disponiveis.add(eq);
            }
        }
        return Collections.unmodifiableList(disponiveis);
    }

    public Equipamento buscarEquipamentoPorPatrimonio(String codigoPatrimonio) {
        String chave = normalizarCodigo(
            codigoPatrimonio,
            "código de patrimônio"
        );
        Equipamento equip = equipamentos.get(chave);
        if (equip == null) {
            throw new IllegalArgumentException(
                "Equipamento com patrimônio " + chave + " não encontrado."
            );
        }
        return equip;
    }

    public void alterarManutencao(
        Usuario ator,
        String codigoPatrimonio,
        boolean emManutencao
    ) {
        exigirResponsavel(ator);
        Equipamento equip = buscarEquipamentoPorPatrimonio(codigoPatrimonio);
        if (emManutencao) {
            equip.iniciarManutencao();
        } else {
            equip.concluirManutencao();
        }
    }

    /**
     * Conta equipamentos por situação, na ordem do enum StatusEquipamento:
     * [0]=DISPONIVEL, [1]=RESERVADO, [2]=EMPRESTADO, [3]=EM_MANUTENCAO.
     */
    public int[] obterResumoPorStatus() {
        int[] contadores = new int[StatusEquipamento.values().length];
        for (Equipamento eq : equipamentos.values()) {
            contadores[eq.getStatus().ordinal()]++;
        }
        return contadores;
    }

    // UC02, UC03 e UC04: operações do solicitante (RF05, RF06, RF11, RN01, RN02, RN04)

    public Emprestimo solicitarEmprestimo(
        Usuario ator,
        String codigoPatrimonio
    ) {
        Solicitante solicitante = exigirSolicitante(ator);

        // RN02: o cadastro precisa estar ativo
        if (!solicitante.isAtivo()) {
            throw new IllegalStateException(
                "Solicitação bloqueada (RN02): o cadastro do solicitante está inativo."
            );
        }

        // RN02: quem tem devolução em atraso não pode solicitar
        if (possuiEmprestimoAtrasado(solicitante)) {
            throw new IllegalStateException(
                "Solicitação bloqueada (RN02): você possui equipamento com devolução em atraso."
            );
        }

        // RN01: no máximo 2 empréstimos simultâneos (pendentes e ativos)
        int emAberto = contarEmprestimosEmAberto(solicitante);
        if (emAberto >= Solicitante.LIMITE_EMPRESTIMOS) {
            throw new IllegalStateException(
                "Solicitação bloqueada (RN01): limite de " +
                    Solicitante.LIMITE_EMPRESTIMOS +
                    " empréstimos simultâneos atingido."
            );
        }

        // FA03: o equipamento precisa existir e estar disponível
        Equipamento equipamento = buscarEquipamentoPorPatrimonio(
            codigoPatrimonio
        );
        if (!equipamento.estaDisponivel()) {
            throw new IllegalStateException(
                "Equipamento " +
                    equipamento.getCodigoPatrimonio() +
                    " indisponível para solicitação (situação: " +
                    equipamento.getStatus() +
                    ")."
            );
        }

        // RN04: reserva o equipamento e cria a solicitação aguardando análise
        equipamento.reservar();
        Emprestimo emprestimo = new Emprestimo(
            proximoProtocolo++,
            solicitante,
            equipamento,
            dataReferencia
        );
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    public void cancelarSolicitacao(Usuario ator, int protocolo) {
        Solicitante solicitante = exigirSolicitante(ator);
        Emprestimo emprestimo = buscarEmprestimoPorProtocolo(protocolo);
        emprestimo.cancelar(solicitante);
    }

    public List<Emprestimo> consultarHistoricoSolicitante(Usuario ator) {
        Solicitante solicitante = exigirSolicitante(ator);
        List<Emprestimo> historico = new ArrayList<>();
        for (Emprestimo emp : emprestimos) {
            if (emp.getSolicitante().equals(solicitante)) {
                historico.add(emp);
            }
        }
        return Collections.unmodifiableList(historico);
    }

    // UC05, UC06, UC07 e UC09: operações do responsável (RF07, RF08, RF09, RF12, RN03)

    public List<Emprestimo> listarSolicitacoesPendentes(Usuario ator) {
        exigirResponsavel(ator);
        List<Emprestimo> pendentes = new ArrayList<>();
        for (Emprestimo emp : emprestimos) {
            if (emp.getStatus() == StatusEmprestimo.AGUARDANDO_ANALISE) {
                pendentes.add(emp);
            }
        }
        return Collections.unmodifiableList(pendentes);
    }

    public List<Emprestimo> listarSolicitacoesAutorizadas(Usuario ator) {
        exigirResponsavel(ator);
        List<Emprestimo> autorizadas = new ArrayList<>();
        for (Emprestimo emp : emprestimos) {
            if (emp.getStatus() == StatusEmprestimo.AUTORIZADO) {
                autorizadas.add(emp);
            }
        }
        return Collections.unmodifiableList(autorizadas);
    }

    public Emprestimo autorizarSolicitacao(Usuario ator, int protocolo) {
        ResponsavelLaboratorio responsavel = exigirResponsavel(ator);
        Emprestimo emprestimo = buscarEmprestimoPorProtocolo(protocolo);
        emprestimo.autorizar(responsavel);
        return emprestimo;
    }

    public Emprestimo confirmarRetirada(Usuario ator, int protocolo) {
        ResponsavelLaboratorio responsavel = exigirResponsavel(ator);
        Emprestimo emprestimo = buscarEmprestimoPorProtocolo(protocolo);
        emprestimo.confirmarRetirada(responsavel, dataReferencia);
        return emprestimo;
    }

    public void rejeitarSolicitacao(Usuario ator, int protocolo) {
        ResponsavelLaboratorio responsavel = exigirResponsavel(ator);
        Emprestimo emprestimo = buscarEmprestimoPorProtocolo(protocolo);
        emprestimo.rejeitar(responsavel);
    }

    public Emprestimo registrarDevolucao(
        Usuario ator,
        String codigoPatrimonio
    ) {
        ResponsavelLaboratorio responsavel = exigirResponsavel(ator);
        String chave = normalizarCodigo(
            codigoPatrimonio,
            "código de patrimônio"
        );
        Emprestimo ativo = buscarEmprestimoAtivoPorPatrimonio(chave);
        if (ativo == null) {
            throw new IllegalStateException(
                "Não existe empréstimo ativo para o patrimônio " +
                    chave +
                    " (FA01)."
            );
        }
        ativo.registrarDevolucao(responsavel, dataReferencia);
        return ativo;
    }

    public List<Emprestimo> consultarHistoricoGeral(Usuario ator) {
        exigirResponsavel(ator);
        return Collections.unmodifiableList(new ArrayList<>(emprestimos));
    }

    // Métodos privados de apoio

    private Solicitante exigirSolicitante(Usuario ator) {
        if (
            ator == null ||
            !ator.podeSolicitarEmprestimo() ||
            !(ator instanceof Solicitante sol)
        ) {
            throw new IllegalStateException(
                "Acesso negado (RF01/RNF05): esta operação é exclusiva de usuários com perfil Solicitante."
            );
        }
        return sol;
    }

    private ResponsavelLaboratorio exigirResponsavel(Usuario ator) {
        if (
            ator == null ||
            !ator.podeGerenciarLaboratorio() ||
            !(ator instanceof ResponsavelLaboratorio resp)
        ) {
            throw new IllegalStateException(
                "Acesso negado (RF01/RNF05): esta operação é exclusiva de Responsáveis pelo Laboratório."
            );
        }
        return resp;
    }

    private int contarEmprestimosEmAberto(Solicitante solicitante) {
        int total = 0;
        for (Emprestimo emp : emprestimos) {
            if (
                emp.getSolicitante().equals(solicitante) && emp.estaEmAberto()
            ) {
                total++;
            }
        }
        return total;
    }

    private boolean possuiEmprestimoAtrasado(Solicitante solicitante) {
        for (Emprestimo emp : emprestimos) {
            if (
                emp.getSolicitante().equals(solicitante) &&
                emp.estaAtrasado(dataReferencia)
            ) {
                return true;
            }
        }
        return false;
    }

    private Emprestimo buscarEmprestimoPorProtocolo(int protocolo) {
        for (Emprestimo emp : emprestimos) {
            if (emp.getProtocolo() == protocolo) {
                return emp;
            }
        }
        throw new IllegalArgumentException(
            "Protocolo #" + protocolo + " não encontrado."
        );
    }

    private Emprestimo buscarEmprestimoAtivoPorPatrimonio(
        String codigoPatrimonio
    ) {
        for (Emprestimo emp : emprestimos) {
            if (
                emp.getStatus() == StatusEmprestimo.ATIVO &&
                emp
                    .getEquipamento()
                    .getCodigoPatrimonio()
                    .equalsIgnoreCase(codigoPatrimonio)
            ) {
                return emp;
            }
        }
        return null;
    }

    private String normalizarCodigo(String valor, String nomeCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                "O campo " + nomeCampo + " não pode ficar vazio."
            );
        }
        return valor.trim().toUpperCase();
    }

    private String validarCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException(
                "A categoria do equipamento é obrigatória."
            );
        }
        String limpa = categoria.trim();
        for (String valida : CATEGORIAS_VALIDAS) {
            if (valida.equalsIgnoreCase(limpa)) {
                return valida;
            }
        }
        throw new IllegalArgumentException(
            "Categoria inválida: '" +
                limpa +
                "'. Categorias permitidas: " +
                String.join(", ", CATEGORIAS_VALIDAS) +
                "."
        );
    }
}
