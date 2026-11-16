public class Promotor extends Usuario {
    
    private String razaoSocial;
    private String cnpj;

    // Construtor recebendo os dados do Usuario + os dados específicos do Promotor
    public Promotor(Long id, String email, String senha, String razaoSocial, String cnpj) {
        super(id, email, senha); 
        this.razaoSocial = razaoSocial;
        this.cnpj = cnpj;
    }

    // Getters
    public String getRazaoSocial() {
        return razaoSocial;
    } 
    public String getCnpj() {
        return cnpj;
    } 

    // Métodos comportamentais exigidos pelo diagrama
    public void cadastrarEvento() {
        // Lógica para cadastrar um novo evento
        System.out.println("Cadastrando novo evento para o promotor: " + this.razaoSocial);
    }

    public void consultarVendas() {
        // Lógica para consultar as vendas dos eventos do promotor
        System.out.println("Consultando vendas do promotor: " + this.razaoSocial);
    }
}