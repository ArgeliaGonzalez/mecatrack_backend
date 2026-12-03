package com.mecatrack.api.proyecto.modules.importacion.application;

import com.mecatrack.api.proyecto.modules.importacion.domain.model.FilaImportacionAlumno;
import com.mecatrack.api.proyecto.modules.importacion.domain.model.PreviewImportacion;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.PreviewImportacionResponse;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.mapper.ImportacionMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class PreviewArchivoImportacionUseCase {

    private final ImportacionMapper mapper;

    public PreviewArchivoImportacionUseCase(ImportacionMapper mapper) {
        this.mapper = mapper;
    }

    public PreviewImportacionResponse execute(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo no puede estar vacío.");
        }

        String nombre = archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "archivo";
        String lower = nombre.toLowerCase();

        if (!lower.endsWith(".csv") && !lower.endsWith(".xlsx")) {
            throw new IllegalArgumentException("Solo se admiten archivos .xlsx y .csv.");
        }

        String formato = lower.endsWith(".xlsx") ? "XLSX" : "CSV";
        List<String> columnas = List.of(
                "Matricula", "NombreCompleto",
                "Unidad1", "Unidad2", "Unidad3", "Unidad4", "Unidad5", "Unidad6",
                "AsistenciaPorcentaje"
        );
        List<String> advertencias = new ArrayList<>();
        List<FilaImportacionAlumno> filas = new ArrayList<>();

        if ("CSV".equals(formato)) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8))) {
                String linea;
                int numLinea = 0;
                while ((linea = br.readLine()) != null) {
                    numLinea++;
                    if (linea.isBlank()) continue;

                    String[] partes = linea.split("[,;]", -1);
                    if (numLinea == 1 && partes[0].trim().equalsIgnoreCase("matricula")) {
                        continue; // Encabezado
                    }
                    if (partes.length < 2) {
                        advertencias.add("Línea " + numLinea + " omitida por falta de matrícula o nombre.");
                        continue;
                    }
                    try {
                        BigDecimal u1 = parseDecimalOrNull(partes, 2);
                        BigDecimal u2 = parseDecimalOrNull(partes, 3);
                        BigDecimal u3 = parseDecimalOrNull(partes, 4);
                        BigDecimal u4 = parseDecimalOrNull(partes, 5);
                        BigDecimal u5 = parseDecimalOrNull(partes, 6);
                        BigDecimal u6 = parseDecimalOrNull(partes, 7);
                        BigDecimal asist = parseDecimalOrNull(partes, 8);

                        filas.add(new FilaImportacionAlumno(
                                partes[0].trim(),
                                partes[1].trim(),
                                u1, u2, u3, u4, u5, u6,
                                asist
                        ));
                    } catch (NumberFormatException ex) {
                        advertencias.add("Línea " + numLinea + " omitida por valores numéricos inválidos.");
                    }
                }
            } catch (Exception e) {
                throw new IllegalArgumentException("No se pudo leer el archivo CSV: " + e.getMessage());
            }
        } else {
            advertencias.add("Archivo .xlsx recibido: asegúrate de enviar las filas mapeadas al confirmar la importación.");
        }

        PreviewImportacion preview = new PreviewImportacion(
                nombre, formato, columnas, filas.size(), advertencias, filas
        );
        return mapper.toPreviewResponse(preview);
    }

    private BigDecimal parseDecimalOrNull(String[] partes, int index) {
        if (index >= partes.length) {
            return null;
        }
        String val = partes[index].trim();
        if (val.isEmpty() || "null".equalsIgnoreCase(val) || "-".equals(val)) {
            return null;
        }
        return new BigDecimal(val);
    }
}