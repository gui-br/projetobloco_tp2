
/**
 * Representa alunos e professores que solicitam empréstimos de equipamentos (RF01).
 */
public class Solicitante extends Usuario {

    public static final int LIMITE_EMPRESTIMOS = 2;

    private final String vinculo;

    public Solicitante(String matricula, String nomeCompleto, String email, String vinculo) {
        super(matricula, nomeCompleto, email);
        if (vinculo == null || vinculo.isBlank()) {
            throw new IllegalArgumentException("O vínculo acadêmico (Aluno ou Professor) é obrigatório.");
        }
        this.vinculo = vinculo.trim();
    }

    public String getVinculo() {
        return vinculo;
    }

    @Override
    public String getTipoPerfil() {
        return "Solicitante (" + vinculo + ")";
    }

    @Override
    public String[] obterPermissoes() {
        return new String[] {
            "UC01: Consultar equipamentos",
            "UC02: Solicitar empréstimo (limite de " + LIMITE_EMPRESTIMOS + " simultâneos)",
            "UC03: Cancelar solicitação pendente",
            "UC04: Consultar meu histórico de empréstimos"
        };
    }

    @Override
    public boolean podeSolicitarEmprestimo() {
        return true;
    }

    @Override
    public boolean podeGerenciarLaboratorio() {
        return false;
    }

    @Override
    public String gerarResumo() {
        return super.gerarResumo() + " | Limite simultâneo: " + LIMITE_EMPRESTIMOS;
    }
}
