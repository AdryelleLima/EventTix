package objetos;

import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

public class Ingresso {
    private Long id;
    private String qrCode;
    private boolean impresso;
    private boolean utilizado;
    private String nomeParticipante;
    private String cpfParticipante;
    private LocalDate dataNascParticipante;

    // Construtor recebendo os dados do participante vinculado ao ingresso
    public Ingresso(Long id, String nomeParticipante, String cpfParticipante, LocalDate dataNascParticipante) {
        this.id = id;
        this.nomeParticipante = nomeParticipante;
        this.cpfParticipante = cpfParticipante;
        this.dataNascParticipante = dataNascParticipante;
        this.impresso = false;
        this.utilizado = false;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getQrCode() {
        return qrCode;
    }

    public boolean isImpresso() {
        return impresso;
    }

    public boolean isUtilizado() {
        return utilizado;
    }

    public String getNomeParticipante() {
        return nomeParticipante;
    }

    public String getCpfParticipante() {
        return cpfParticipante;
    }

    public LocalDate getDataNascParticipante() {
        return dataNascParticipante;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public void setImpresso(boolean impresso) {
        this.impresso = impresso;
    }

    public void setUtilizado(boolean utilizado) {
        this.utilizado = utilizado;
    }

    // Métodos comportamentais exigidos pelo diagrama
    public int calcularIdadeParticipante() {
        // Lógica para calcular a idade do participante com base na data de nascimento
        return Period.between(this.dataNascParticipante, LocalDate.now()).getYears();
    }

    public String gerarQRCode() {
        // Gera um código único vinculando o ingresso ao participante
        this.qrCode = "ING-" + this.id + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return this.qrCode;
    }

    public void imprimirTotem() {
        // Garante que o QR Code exista antes de imprimir o ingresso no totem
        if (this.qrCode == null) {
            gerarQRCode();
        }
        System.out.println("Imprimindo ingresso no totem para: " + this.nomeParticipante + " | QR Code: " + this.qrCode);
        this.impresso = true;
    }

    public void marcarComoUtilizado() {
        // Usado na entrada do evento, ao validar o ingresso
        if (this.utilizado) {
            throw new IllegalStateException("Ingresso já foi utilizado.");
        }
        this.utilizado = true;
    }
}
