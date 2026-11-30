import java.time.LocalDate;
import java.time.Period;

public class Cliente extends Usuario {
    private String nomeCompleto;    
    private String cpf;
    private String telefone;
    private LocalDate dataNascimento;
    private boolean eh_adulto;

    // Construtor recebendo os dados do Usuario + os dados específicos do Cliente
    public Cliente (Long id, String email, String senha, String nomeCompleto, String cpf, String telefone, LocalDate dataNascimento) {
        super(id, email, senha);
        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            throw new IllegalArgumentException("Nome completo é obrigatório.");
        }
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF é obrigatório.");
        }
        if (dataNascimento == null) {
            throw new IllegalArgumentException("Data de nascimento é obrigatória.");
        }
        if (dataNascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento não pode ser futura.");
        }
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.telefone = telefone;
        this.dataNascimento = dataNascimento;
    }

     // Getters
    public String getNomeCompleto() {
        return nomeCompleto;
    } 
    public String getCpf() {
        return cpf;
    } 
    public String getTelefone() {
        return telefone;
    } 
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public void setNomeCompleto(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            throw new IllegalArgumentException("Nome completo é obrigatório.");
        }
        this.nomeCompleto = nomeCompleto;
    }

    public void setCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF é obrigatório.");
        }
        this.cpf = cpf;
    }
    
    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        if (dataNascimento == null) {
            throw new IllegalArgumentException("Data de nascimento é obrigatória.");
        }
        if (dataNascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento não pode ser futura.");
        }
        this.dataNascimento = dataNascimento;
    }

    public int calcularIdade() {
        return Period.between(this.dataNascimento, LocalDate.now()).getYears();
    }
    public boolean eh_adulto(){
        if (dataNascimento == null) {
            return eh_adulto = false;
        }
        return eh_adulto = calcularIdade() >= 18;
    }

    @Override
    public String getTipo() {
        return "CLIENTE";
    }
}
