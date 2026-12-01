package objetos;

public abstract class Usuario {
    private Long id;
    private String email;
    private String senha;

    protected Usuario(){  }
    
    public Usuario(Long id, String email, String senha) {
        this.id = id;
        this.email = email;
        this.senha = senha;
    }
    public abstract String getTipo();

    // Getters e Setters
    public Long getId() {
        return id;
    } 

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    } 

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    } 

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
