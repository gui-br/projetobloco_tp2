import java.util.Objects;

/**
 * Classe base dos usuários (RF01, RF02, RNF05). Guarda os dados comuns e define o que cada perfil precisa implementar.
 */
public abstract class Usuario {

    private final String matricula;
    private String nomeCompleto;
    private String email;
    private boolean ativo;

    protected Usuario(String matricula, String nomeCompleto, String email) {
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException(
                "A matrícula institucional é obrigatória."
            );
        }
        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            throw new IllegalArgumentException(
                "O nome completo do usuário é obrigatório."
            );
        }
        if (
            email == null ||
            email.isBlank() ||
            !email.contains("@") ||
            !email.contains(".")
        ) {
            throw new IllegalArgumentException(
                "Informe um endereço de e-mail institucional válido."
            );
        }
        this.matricula = matricula.trim().toUpperCase();
        this.nomeCompleto = nomeCompleto.trim();
        this.email = email.trim().toLowerCase();
        this.ativo = true;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setNomeCompleto(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            throw new IllegalArgumentException(
                "O nome completo não pode ficar vazio."
            );
        }
        this.nomeCompleto = nomeCompleto.trim();
    }

    public void setEmail(String email) {
        if (
            email == null ||
            email.isBlank() ||
            !email.contains("@") ||
            !email.contains(".")
        ) {
            throw new IllegalArgumentException("Endereço de e-mail inválido.");
        }
        this.email = email.trim().toLowerCase();
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }

    public abstract String getTipoPerfil();

    public abstract String[] obterPermissoes();

    public abstract boolean podeSolicitarEmprestimo();

    public abstract boolean podeGerenciarLaboratorio();

    /**
     * Resumo do usuário. As subclasses sobrescrevem para acrescentar o que é do perfil.
     */
    public String gerarResumo() {
        String situacao = ativo ? "Ativo" : "Inativo";
        return String.format(
            "%s | %s (%s) | %s | Situação: %s",
            matricula,
            nomeCompleto,
            getTipoPerfil(),
            email,
            situacao
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario usuario)) return false;
        return Objects.equals(matricula, usuario.matricula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricula);
    }

    @Override
    public String toString() {
        return gerarResumo();
    }
}
