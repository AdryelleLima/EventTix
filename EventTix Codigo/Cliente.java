import java.time.LocalDate;
import java.time.Period;

public class Cliente extends Usuario {
    private String nomeCompleto;    
    private String cpf;
    private String telefone;
    private LocalDate dataNascimento;

    // Construtor recebendo os dados do Usuario + os dados específicos do Cliente
    public Cliente (Long id, String email, String senha, String nomeCompleto, String cpf, String telefone, LocalDate dataNascimento) {
        super(id, email, senha); 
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
    
    public LocalDate getDateNascimento() {
        return dataNascimento;
    } 
    public int calcularIdade() {
        // Lógica para calcular a idade com base na data de nascimento
        return Period.between(this.dataNascimento, LocalDate.now()).getYears();
    }
}
