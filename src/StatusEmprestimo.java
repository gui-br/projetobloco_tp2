
/**
 * Estados do ciclo de vida de uma solicitação/empréstimo no CampusLab.
 */
public enum StatusEmprestimo {
    AGUARDANDO_ANALISE("Aguardando análise"),
    AUTORIZADO("Autorizado, aguardando retirada"),
    ATIVO("Ativo"),
    FINALIZADO("Finalizado"),
    REJEITADO("Rejeitado"),
    CANCELADO("Cancelado");

    private final String descricao;

    StatusEmprestimo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
