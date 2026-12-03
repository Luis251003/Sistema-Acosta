package com.upc.acosta.app.utils.archivos;

import java.util.Set;

public record PoliticaImagen(long maxBytes, int maxCantidad, Set<String> tiposPermitidos) {

    private static final Set<String> JPEG_PNG = Set.of("image/jpeg", "image/png");

    public static final PoliticaImagen FOTO_EVENTO =
            new PoliticaImagen(5L * 1024 * 1024, 5, JPEG_PNG);

    public static final PoliticaImagen FOTO_PERFIL =
            new PoliticaImagen(2L * 1024 * 1024, 1, JPEG_PNG);
}
