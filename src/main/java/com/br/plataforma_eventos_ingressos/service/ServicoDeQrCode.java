package com.br.plataforma_eventos_ingressos.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

/**
 * Gera a imagem (PNG) do QR Code a partir do codigo seguro do ingresso.
 *
 * Decisao tecnica: o QR Code carrega apenas a URL publica de compartilhamento do
 * ingresso (a mesma usada no link, ver /api/tickets/share/{codigoSeguro}), nunca o
 * codigo em texto puro isolado. Assim, quem escaneia sempre cai numa pagina que
 * mostra o status atual do ingresso, e a portaria consegue validar tanto lendo o QR
 * (que basta extrair o codigo da URL) quanto digitando o codigo manualmente.
 */
@Service
public class ServicoDeQrCode {

    private static final int TAMANHO_PADRAO_PIXELS = 300;

    public byte[] gerarPng(String conteudo) {
        return gerarPng(conteudo, TAMANHO_PADRAO_PIXELS);
    }

    public byte[] gerarPng(String conteudo, int tamanhoEmPixels) {
        try {
            Map<com.google.zxing.EncodeHintType, Object> dicas = new EnumMap<>(com.google.zxing.EncodeHintType.class);
            dicas.put(com.google.zxing.EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            dicas.put(com.google.zxing.EncodeHintType.MARGIN, 1);

            QRCodeWriter escritor = new QRCodeWriter();
            BitMatrix matriz = escritor.encode(conteudo, BarcodeFormat.QR_CODE, tamanhoEmPixels, tamanhoEmPixels, dicas);

            try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
                MatrixToImageWriter.writeToStream(matriz, "PNG", saida);
                return saida.toByteArray();
            }
        } catch (WriterException | IOException excecao) {
            throw new IllegalStateException("Nao foi possivel gerar o QR Code do ingresso.", excecao);
        }
    }
}
