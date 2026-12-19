
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Uma solicitação de empréstimo e seu ciclo de vida. Controla as mudanças de situação,
 * o prazo de 7 dias corridos (RN03) e o atraso (RN02).
 */
public class Emprestimo {

    public static final int PRAZO_DIAS_CORRIDOS = 7;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final int protocolo;
    private final Solicitante solicitante;
    private final Equipamento equipamento;
    private ResponsavelLaboratorio responsavelAnalise;
    private final LocalDate dataSolicitacao;
    private LocalDate dataRetirada;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataEfetivaDevolucao;
    private StatusEmprestimo status;

    public Emprestimo(int protocolo, Solicitante solicitante, Equipamento equipamento, LocalDate dataSolicitacao) {
        if (protocolo <= 0) {
            throw new IllegalArgumentException("O número de protocolo deve ser positivo.");
        }
        if (solicitante == null || equipamento == null || dataSolicitacao == null) {
            throw new IllegalArgumentException("Solicitante, equipamento e data de solicitação são obrigatórios.");
        }
        this.protocolo = protocolo;
        this.solicitante = solicitante;
        this.equipamento = equipamento;
        this.dataSolicitacao = dataSolicitacao;
        this.status = StatusEmprestimo.AGUARDANDO_ANALISE;
    }

    public int getProtocolo() {
        return protocolo;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public ResponsavelLaboratorio getResponsavelAnalise() {
        return responsavelAnalise;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataEfetivaDevolucao() {
        return dataEfetivaDevolucao;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    /**
     * Autoriza uma solicitação pendente (UC05). O equipamento continua reservado até a retirada.
     */
    public void autorizar(ResponsavelLaboratorio responsavel) {
        if (responsavel == null) {
            throw new IllegalArgumentException("Responsável pela análise é obrigatório.");
        }
        if (this.status != StatusEmprestimo.AGUARDANDO_ANALISE) {
            throw new IllegalStateException(
                    "O protocolo #" + protocolo + " não está aguardando análise (situação atual: " + status + ").");
        }
        this.responsavelAnalise = responsavel;
        this.status = StatusEmprestimo.AUTORIZADO;
    }

    /**
     * Confirma a retirada física de uma solicitação autorizada e define o prazo de 7 dias (UC06, RN03).
     */
    public void confirmarRetirada(ResponsavelLaboratorio responsavel, LocalDate dataRetirada) {
        if (responsavel == null || dataRetirada == null) {
            throw new IllegalArgumentException("Responsável e data de retirada são obrigatórios.");
        }
        if (this.status != StatusEmprestimo.AUTORIZADO) {
            throw new IllegalStateException(
                    "Só é possível confirmar retirada de solicitação autorizada (protocolo #" + protocolo
                            + ", situação atual: " + status + ").");
        }
        this.equipamento.confirmarRetirada();
        this.responsavelAnalise = responsavel;
        this.dataRetirada = dataRetirada;
        this.dataPrevistaDevolucao = dataRetirada.plusDays(PRAZO_DIAS_CORRIDOS);
        this.status = StatusEmprestimo.ATIVO;
    }

    /**
     * Rejeita uma solicitação pendente e libera o equipamento (UC05, FA01).
     */
    public void rejeitar(ResponsavelLaboratorio responsavel) {
        if (responsavel == null) {
            throw new IllegalArgumentException("Responsável pela análise é obrigatório.");
        }
        if (this.status != StatusEmprestimo.AGUARDANDO_ANALISE) {
            throw new IllegalStateException(
                    "Só é possível rejeitar solicitações aguardando análise (situação atual: " + status + ").");
        }
        this.responsavelAnalise = responsavel;
        this.status = StatusEmprestimo.REJEITADO;
        this.equipamento.liberarDisponibilidade();
    }

    /**
     * Cancela uma solicitação pendente a pedido do próprio solicitante (UC03, RF06).
     */
    public void cancelar(Solicitante solicitanteAutor) {
        if (solicitanteAutor == null) {
            throw new IllegalArgumentException("Solicitante é obrigatório para cancelamento.");
        }
        if (!this.solicitante.equals(solicitanteAutor)) {
            throw new IllegalStateException("Você só pode cancelar suas próprias solicitações.");
        }
        if (this.status != StatusEmprestimo.AGUARDANDO_ANALISE) {
            throw new IllegalStateException(
                    "Não é possível cancelar o protocolo #" + protocolo + ": situação atual é " + status + ".");
        }
        this.status = StatusEmprestimo.CANCELADO;
        this.equipamento.liberarDisponibilidade();
    }

    /**
     * Registra a devolução de um empréstimo ativo e libera o equipamento (UC07, RF09).
     */
    public void registrarDevolucao(ResponsavelLaboratorio responsavel, LocalDate dataDevolucao) {
        if (responsavel == null || dataDevolucao == null) {
            throw new IllegalArgumentException("Responsável e data de devolução são obrigatórios.");
        }
        if (this.status != StatusEmprestimo.ATIVO) {
            throw new IllegalStateException(
                    "Não é possível registrar devolução: o protocolo #" + protocolo + " não está ativo (situação: " + status + ").");
        }
        this.dataEfetivaDevolucao = dataDevolucao;
        this.status = StatusEmprestimo.FINALIZADO;
        this.equipamento.liberarDisponibilidade();
    }

    /**
     * Informa se o empréstimo ocupa uma das 2 vagas simultâneas (RN01).
     */
    public boolean estaEmAberto() {
        return this.status == StatusEmprestimo.AGUARDANDO_ANALISE
                || this.status == StatusEmprestimo.AUTORIZADO
                || this.status == StatusEmprestimo.ATIVO;
    }

    /**
     * Informa se o empréstimo ativo passou da data prevista de devolução (RN02, RN03).
     */
    public boolean estaAtrasado(LocalDate dataReferencia) {
        if (this.status != StatusEmprestimo.ATIVO || this.dataPrevistaDevolucao == null || dataReferencia == null) {
            return false;
        }
        return dataReferencia.isAfter(this.dataPrevistaDevolucao);
    }

    public boolean estaAtrasado() {
        return estaAtrasado(LocalDate.now());
    }

    public String formatarResumo(LocalDate dataReferencia) {
        StringBuilder sb = new StringBuilder();
        sb.append("Protocolo #").append(protocolo)
                .append(" | Patrimônio: ").append(equipamento.getCodigoPatrimonio())
                .append(" (").append(equipamento.getNome()).append(")")
                .append(" | Solicitante: ").append(solicitante.getNomeCompleto())
                .append(" (").append(solicitante.getMatricula()).append(")")
                .append(" | Situação: ").append(status.getDescricao());
        if (estaAtrasado(dataReferencia)) {
            sb.append(" [EM ATRASO]");
        }
        sb.append(" | Pedido: ").append(dataSolicitacao.format(FORMATO_DATA));
        if (dataRetirada != null) {
            sb.append(" | Retirada: ").append(dataRetirada.format(FORMATO_DATA));
            sb.append(" | Prazo: ").append(dataPrevistaDevolucao.format(FORMATO_DATA));
        }
        if (dataEfetivaDevolucao != null) {
            sb.append(" | Devolução: ").append(dataEfetivaDevolucao.format(FORMATO_DATA));
        }
        if (responsavelAnalise != null) {
            sb.append(" | Analisado por: ").append(responsavelAnalise.getNomeCompleto());
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return formatarResumo(LocalDate.now());
    }
}
