
import java.util.Objects;

/**
 * Uma unidade física do inventário, identificada pelo código de patrimônio (RF03, RN04, RN05).
 */
public class Equipamento {

    private final String codigoPatrimonio;
    private String nome;
    private String descricao;
    private String categoria;
    private StatusEquipamento status;

    public Equipamento(String codigoPatrimonio, String nome, String descricao, String categoria) {
        if (codigoPatrimonio == null || codigoPatrimonio.isBlank()) {
            throw new IllegalArgumentException("O código de patrimônio é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do equipamento é obrigatório.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição do equipamento é obrigatória.");
        }
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("A categoria do equipamento é obrigatória.");
        }
        this.codigoPatrimonio = codigoPatrimonio.trim().toUpperCase();
        this.nome = nome.trim();
        this.descricao = descricao.trim();
        this.categoria = categoria.trim();
        this.status = StatusEquipamento.DISPONIVEL; // Todo item recém-cadastrado inicia Disponível (RF03)
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public StatusEquipamento getStatus() {
        return status;
    }

    public boolean estaDisponivel() {
        return this.status == StatusEquipamento.DISPONIVEL;
    }

    public void reservar() {
        if (this.status != StatusEquipamento.DISPONIVEL) {
            throw new IllegalStateException(
                    "O equipamento " + codigoPatrimonio + " não está disponível para reserva (situação atual: " + status + ").");
        }
        this.status = StatusEquipamento.RESERVADO;
    }

    public void confirmarRetirada() {
        if (this.status != StatusEquipamento.RESERVADO) {
            throw new IllegalStateException(
                    "Só é possível confirmar retirada de equipamento reservado (situação atual: " + status + ").");
        }
        this.status = StatusEquipamento.EMPRESTADO;
    }

    public void liberarDisponibilidade() {
        this.status = StatusEquipamento.DISPONIVEL;
    }

    public void iniciarManutencao() {
        if (this.status != StatusEquipamento.DISPONIVEL) {
            throw new IllegalStateException(
                    "RN05 violada: somente equipamentos disponíveis podem ir para manutenção (situação atual: " + status + ").");
        }
        this.status = StatusEquipamento.EM_MANUTENCAO;
    }

    public void concluirManutencao() {
        if (this.status != StatusEquipamento.EM_MANUTENCAO) {
            throw new IllegalStateException(
                    "O equipamento " + codigoPatrimonio + " não está em manutenção (situação atual: " + status + ").");
        }
        this.status = StatusEquipamento.DISPONIVEL;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipamento that)) return false;
        return Objects.equals(codigoPatrimonio, that.codigoPatrimonio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoPatrimonio);
    }

    @Override
    public String toString() {
        return String.format("%-10s | %-30s | %-14s | %s",
                codigoPatrimonio, nome, categoria, status.getDescricao());
    }
}
