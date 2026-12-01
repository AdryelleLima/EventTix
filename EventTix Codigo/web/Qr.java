package web;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import javax.imageio.ImageIO;

/** Gera o QR Code do ingresso como imagem SVG (sem arquivos, direto no HTML). */
public class Qr {

    public static String svg(String texto, int tamanhoPx) {
        try {
            BitMatrix m = new QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, 0, 0,
                    Map.of(EncodeHintType.MARGIN, 1));
            int n = m.getWidth();
            StringBuilder caminho = new StringBuilder();
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    if (m.get(x, y)) {
                        caminho.append('M').append(x).append(' ').append(y).append("h1v1h-1z");
                    }
                }
            }
            return "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" + tamanhoPx + "\" height=\"" + tamanhoPx
                    + "\" viewBox=\"0 0 " + n + " " + n + "\" shape-rendering=\"crispEdges\">"
                    + "<rect width=\"100%\" height=\"100%\" fill=\"#fff\"/>"
                    + "<path d=\"" + caminho + "\" fill=\"#000\"/></svg>";
        } catch (WriterException e) {
            return "";
        }
    }

    /** QR Code como imagem PNG (e-mails nao aceitam SVG). tamanhoPx e aproximado: o QR e ampliado em numero inteiro de pixels. */
    public static byte[] png(String texto, int tamanhoPx) {
        try {
            BitMatrix m = new QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, 0, 0,
                    Map.of(EncodeHintType.MARGIN, 2));
            int n = m.getWidth();
            int escala = Math.max(1, tamanhoPx / n);
            int tam = n * escala;
            BufferedImage img = new BufferedImage(tam, tam, BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < tam; y++) {
                for (int x = 0; x < tam; x++) {
                    img.setRGB(x, y, m.get(x / escala, y / escala) ? 0x000000 : 0xFFFFFF);
                }
            }
            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            ImageIO.write(img, "png", saida);
            return saida.toByteArray();
        } catch (WriterException | IOException e) {
            throw new RuntimeException("Não foi possível gerar o QR Code: " + e.getMessage(), e);
        }
    }
}
