
/**
 * Estados possíveis de uma unidade física de equipamento no inventário do CampusLab.
 */
public enum StatusEquipamento {
    DISPONIVEL("Disponível"),
    RESERVADO("Reservado"),
    EMPRESTADO("Emprestado"),
    EM_MANUTENCAO("Em manutenção");

    private final String descricao;

    StatusEquipamento(String descricao) {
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
