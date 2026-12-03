package com.upc.acosta.app.utils.archivos;

import com.upc.acosta.app.error.ArchivoInvalidoException;
import com.upc.acosta.app.error.BadRequestException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class FotoUtils {

    public void validar(List<MultipartFile> archivos, PoliticaImagen politica) {
        if (archivos == null || archivos.isEmpty()) return;

        if (archivos.size() > politica.maxCantidad()) {
            throw new ArchivoInvalidoException(
                    "Máximo " + politica.maxCantidad() + " archivos permitidos");
        }
        archivos.forEach(a -> validar(a, politica));
    }

    public void validar(MultipartFile archivo, PoliticaImagen politica) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ArchivoInvalidoException("El archivo está vacío");
        }
        if (archivo.getSize() > politica.maxBytes()) {
            throw new ArchivoInvalidoException("El archivo supera el tamaño máximo permitido");
        }
        if (!politica.tiposPermitidos().contains(archivo.getContentType())) {
            throw new ArchivoInvalidoException("Formato no permitido");
        }
        if (!firmaValida(archivo)) {
            throw new ArchivoInvalidoException("El contenido no corresponde a una imagen válida");
        }
    }

    // El Content-Type lo manda el cliente y se puede falsear: se revisan los primeros bytes
    public boolean firmaValida(MultipartFile f) {
        try (InputStream in = f.getInputStream()) {
            byte[] h = in.readNBytes(4);
            boolean jpeg = h.length >= 3 && (h[0] & 0xFF) == 0xFF
                    && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
            boolean png = h.length >= 4 && (h[0] & 0xFF) == 0x89
                    && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
            return jpeg || png;
        } catch (IOException e) {
            return false;
        }
    }

    //METODO PARA OBTENER LA EXTENSION
    public String obtenerExtension(String contentType) {
        return switch (contentType) {
            case "application/pdf" -> ".pdf";
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> throw new BadRequestException("Tipo de archivo no soportado");
        };
    }

}
