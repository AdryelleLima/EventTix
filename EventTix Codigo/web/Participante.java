package web;

import java.io.Serializable;

/** Dados de um participante como digitados na tela (texto), guardados na sessao ate o pagamento. */
public class Participante implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String nome;
    public final String cpf;        // ja formatado 000.000.000-00
    public final String nascimento; // dd/mm/aaaa

    public Participante(String nome, String cpf, String nascimento) {
        this.nome = nome;
        this.cpf = cpf;
        this.nascimento = nascimento;
    }
}
