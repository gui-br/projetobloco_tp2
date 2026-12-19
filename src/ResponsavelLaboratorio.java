/**
 * Representa o funcionário responsável pela administração do laboratório e análise dos pedidos (RF01).
 */
public class ResponsavelLaboratorio extends Usuario {

    private final String setor;

    public ResponsavelLaboratorio(String matricula, String nomeCompleto, String email, String setor) {
        super(matricula, nomeCompleto, email);
        if (setor == null || setor.isBlank()) {
            throw new IllegalArgumentException("O setor de atuação do responsável é obrigatório.");
        }
        this.setor = setor.trim();
    }

    public String getSetor() {
        return setor;
    }

    @Override
    public String getTipoPerfil() {
        return "Responsável pelo Laboratório";
    }

    @Override
    public String[] obterPermissoes() {
        return new String[] {
            "UC01: Consultar equipamentos",
            "UC05: Analisar solicitações (aprovar/rejeitar)",
            "UC06: Confirmar retirada de equipamentos",
            "UC07: Registrar devolução de equipamentos",
            "UC08: Cadastrar equipamentos e controlar manutenção",
            "UC09: Consultar histórico geral do laboratório"
        };
    }

    @Override
    public boolean podeSolicitarEmprestimo() {
        return false;
    }

    @Override
    public boolean podeGerenciarLaboratorio() {
        return true;
    }

    @Override
    public String gerarResumo() {
        return super.gerarResumo() + " | Setor: " + setor;
    }
}
