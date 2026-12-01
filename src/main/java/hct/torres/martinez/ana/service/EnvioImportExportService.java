
package hct.torres.martinez.ana.service;

import hct.torres.martinez.ana.model.*;
import hct.torres.martinez.ana.repository.EnvioRepository;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EnvioImportExportService {

    private static final int MINIMO_REGISTROS = 10;

    private static final String[] COLUMNAS = {
        "remitente",
        "destinatario",
        "documentoDestinatario",
        "telefonoContacto",
        "pesoKg",
        "tipoServicio",
        "departamento",
        "provincia",
        "distrito",
        "direccionEntrega",
        "estadoEnvio"
    };

    private final EnvioRepository repository;
    private final EnvioService envioService;
    private final Validator validator;

    public EnvioImportExportService(
            EnvioRepository repository,
            EnvioService envioService,
            Validator validator) {
        this.repository = repository;
        this.envioService = envioService;
        this.validator = validator;
    }

    // =========================================
    // IMPORTAR CSV O EXCEL
    // =========================================

    @Transactional(rollbackFor = Exception.class)
    public int importar(MultipartFile archivo) throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException(
                "Debes seleccionar un archivo."
            );
        }

        String nombre = archivo.getOriginalFilename();

        if (nombre == null) {
            throw new IllegalArgumentException(
                "Nombre de archivo inválido."
            );
        }

        nombre = nombre.toLowerCase(Locale.ROOT);

        List<Envio> envios = new ArrayList<>();

        if (nombre.endsWith(".csv")) {
            importarCSV(archivo, envios);
        } else if (nombre.endsWith(".xlsx")) {
            importarExcel(archivo, envios);
        } else {
            throw new IllegalArgumentException(
                "Solo se permiten archivos CSV o XLSX."
            );
        }

        if (envios.size() < MINIMO_REGISTROS) {
            throw new IllegalArgumentException(
                "El archivo debe contener al menos 10 registros."
            );
        }

        for (int i = 0; i < envios.size(); i++) {
            validarEnvio(envios.get(i), i + 1);
        }

        for (Envio envio : envios) {
            envioService.registrar(envio);
        }

        return envios.size();
    }

    // =========================================
    // IMPORTAR CSV
    // =========================================

    private void importarCSV(
            MultipartFile archivo,
            List<Envio> envios) throws IOException {

        try (
            Reader reader = new InputStreamReader(
                archivo.getInputStream(),
                StandardCharsets.UTF_8
            );

            CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .get()
                .parse(reader)
        ) {

            Map<String, Integer> encabezados = new HashMap<>();

            parser.getHeaderMap().forEach((nombre, indice) ->
                encabezados.put(normalizar(nombre), indice)
            );

            for (String columna : COLUMNAS) {
                if (!encabezados.containsKey(normalizar(columna))) {
                    throw new IllegalArgumentException(
                        "Falta la columna: " + columna
                    );
                }
            }

            int numeroFila = 1;

            for (CSVRecord fila : parser) {
                numeroFila++;

                try {
                    Envio envio = new Envio();

                    envio.setRemitente(
                        obtenerCSV(fila, encabezados, "remitente")
                    );
                    envio.setDestinatario(
                        obtenerCSV(fila, encabezados, "destinatario")
                    );
                    envio.setDocumentoDestinatario(
                        obtenerCSV(fila, encabezados, "documentoDestinatario")
                    );
                    envio.setTelefonoContacto(
                        obtenerCSV(fila, encabezados, "telefonoContacto")
                    );
                    envio.setPesoKg(new BigDecimal(
                        obtenerCSV(fila, encabezados, "pesoKg")
                    ));
                    envio.setTipoServicio(
                        obtenerCSV(fila, encabezados, "tipoServicio")
                    );
                    envio.setDepartamento(
                        obtenerCSV(fila, encabezados, "departamento")
                    );
                    envio.setProvincia(
                        obtenerCSV(fila, encabezados, "provincia")
                    );
                    envio.setDistrito(
                        obtenerCSV(fila, encabezados, "distrito")
                    );
                    envio.setDireccionEntrega(
                        obtenerCSV(fila, encabezados, "direccionEntrega")
                    );
                    envio.setEstadoEnvio(
                        convertirEstado(
                            obtenerCSV(fila, encabezados, "estadoEnvio")
                        )
                    );

                    envios.add(envio);

                } catch (RuntimeException e) {
                    throw new IllegalArgumentException(
                        "Error en la fila CSV " + numeroFila +
                        ": " + e.getMessage(), e
                    );
                }
            }

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException(
                "Error al procesar CSV: " + e.getMessage(), e
            );
        }
    }

    private String normalizar(String texto) {
        return texto.replace("\uFEFF", "")
            .trim()
            .toLowerCase(Locale.ROOT);
    }

    private String obtenerCSV(
            CSVRecord fila,
            Map<String, Integer> encabezados,
            String columna) {

        Integer indice = encabezados.get(normalizar(columna));

        if (indice == null || indice >= fila.size()) {
            throw new IllegalArgumentException(
                "No se encontró la columna " + columna
            );
        }

        return fila.get(indice).trim();
    }

    // =========================================
    // IMPORTAR EXCEL
    // =========================================

    private void importarExcel(
            MultipartFile archivo,
            List<Envio> envios) throws IOException {

        try (
            InputStream entrada = archivo.getInputStream();
            Workbook workbook = new XSSFWorkbook(entrada)
        ) {

            if (workbook.getNumberOfSheets() == 0) {
                throw new IllegalArgumentException(
                    "El Excel no contiene hojas."
                );
            }

            Sheet hoja = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            Row encabezado = hoja.getRow(0);

            if (encabezado == null) {
                throw new IllegalArgumentException(
                    "No se encontraron encabezados."
                );
            }

            for (int i = 0; i < COLUMNAS.length; i++) {
                String valor = celda(encabezado, i, formatter);

                if (!normalizar(valor).equals(normalizar(COLUMNAS[i]))) {
                    throw new IllegalArgumentException(
                        "Encabezado incorrecto en columna " + (i + 1) +
                        ". Se esperaba: " + COLUMNAS[i]
                    );
                }
            }

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);

                if (fila == null || filaVacia(fila, formatter)) {
                    continue;
                }

                try {
                    Envio envio = new Envio();

                    envio.setRemitente(celda(fila, 0, formatter));
                    envio.setDestinatario(celda(fila, 1, formatter));
                    envio.setDocumentoDestinatario(celda(fila, 2, formatter));
                    envio.setTelefonoContacto(celda(fila, 3, formatter));
                    envio.setPesoKg(new BigDecimal(celda(fila, 4, formatter)));
                    envio.setTipoServicio(celda(fila, 5, formatter));
                    envio.setDepartamento(celda(fila, 6, formatter));
                    envio.setProvincia(celda(fila, 7, formatter));
                    envio.setDistrito(celda(fila, 8, formatter));
                    envio.setDireccionEntrega(celda(fila, 9, formatter));
                    envio.setEstadoEnvio(
                        convertirEstado(celda(fila, 10, formatter))
                    );

                    envios.add(envio);

                } catch (RuntimeException e) {
                    throw new IllegalArgumentException(
                        "Error en la fila Excel " + (i + 1) +
                        ": " + e.getMessage(), e
                    );
                }
            }

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException(
                "Error al procesar Excel: " + e.getMessage(), e
            );
        }
    }

    private String celda(
            Row fila,
            int indice,
            DataFormatter formatter) {

        Cell celda = fila.getCell(
            indice,
            Row.MissingCellPolicy.RETURN_BLANK_AS_NULL
        );

        return celda == null
            ? ""
            : formatter.formatCellValue(celda).trim();
    }

    private boolean filaVacia(
            Row fila,
            DataFormatter formatter) {

        for (int i = 0; i < COLUMNAS.length; i++) {
            if (!celda(fila, i, formatter).isBlank()) {
                return false;
            }
        }

        return true;
    }

    // =========================================
    // ESTADO DEL ENVIO
    // =========================================

    private EstadoEnvio convertirEstado(String estado) {

        if (estado == null || estado.isBlank()) {
            return EstadoEnvio.PENDIENTE;
        }

        try {
            return EstadoEnvio.valueOf(
                estado.trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Estado inválido: " + estado
            );
        }
    }

    // =========================================
    // VALIDAR REGISTRO
    // =========================================

    private void validarEnvio(Envio envio, int fila) {

        Set<ConstraintViolation<Envio>> errores =
            validator.validate(envio);

        if (!errores.isEmpty()) {

            String detalle = errores.stream()
                .map(error ->
                    error.getPropertyPath() + ": " +
                    error.getMessage()
                )
                .sorted()
                .collect(Collectors.joining("; "));

            throw new IllegalArgumentException(
                "Error en registro " + fila + ": " + detalle
            );
        }
    }

    private void validarCantidad(List<Envio> envios) {
        if (envios.size() < MINIMO_REGISTROS) {
            throw new IllegalStateException(
                "Se necesitan al menos 10 registros. " +
                "Encontrados: " + envios.size()
            );
        }
    }

    // =========================================
    // EXPORTAR EXCEL
    // =========================================

    @Transactional(readOnly = true)
    public byte[] exportarExcel() throws IOException {

        List<Envio> envios = repository.findAll();

        validarCantidad(envios);

        try (
            Workbook workbook = new XSSFWorkbook();
            ByteArrayOutputStream salida = new ByteArrayOutputStream()
        ) {

            Sheet hoja = workbook.createSheet("Envios");

            String[] columnas = {
                "Codigo", "Remitente", "Destinatario",
                "Documento", "Telefono", "Peso KG",
                "Servicio", "Departamento", "Provincia",
                "Distrito", "Direccion", "Estado",
                "Fecha Registro", "Estado Registro"
            };

            Row encabezado = hoja.createRow(0);

            // CORREGIDO: Font de Apache POI
            org.apache.poi.ss.usermodel.Font fuenteExcel =
                workbook.createFont();

            fuenteExcel.setBold(true);

            CellStyle estilo = workbook.createCellStyle();
            estilo.setFont(fuenteExcel);

            for (int i = 0; i < columnas.length; i++) {
                Cell celda = encabezado.createCell(i);
                celda.setCellValue(columnas[i]);
                celda.setCellStyle(estilo);
            }

            int numeroFila = 1;

            for (Envio envio : envios) {

                Row fila = hoja.createRow(numeroFila++);

                String[] datos = {
                    envio.getCodigoSeguimiento(),
                    envio.getRemitente(),
                    envio.getDestinatario(),
                    envio.getDocumentoDestinatario(),
                    envio.getTelefonoContacto(),
                    envio.getPesoKg().toString(),
                    envio.getTipoServicio(),
                    envio.getDepartamento(),
                    envio.getProvincia(),
                    envio.getDistrito(),
                    envio.getDireccionEntrega(),
                    envio.getEstadoEnvio().name(),
                    envio.getFechaRegistro().toString(),
                    envio.getEstadoRegistro().name()
                };

                for (int i = 0; i < datos.length; i++) {
                    fila.createCell(i).setCellValue(
                        datos[i] == null ? "" : datos[i]
                    );
                }
            }

            for (int i = 0; i < columnas.length; i++) {
                hoja.autoSizeColumn(i);
            }

            workbook.write(salida);

            return salida.toByteArray();
        }
    }

    // =========================================
    // EXPORTAR PDF
    // =========================================

    @Transactional(readOnly = true)
    public byte[] exportarPDF() throws IOException {

        List<Envio> envios = repository.findAll();

        validarCantidad(envios);

        try (
            ByteArrayOutputStream salida = new ByteArrayOutputStream()
        ) {

            Document documento = new Document(
                PageSize.A4.rotate(),
                25, 25, 30, 30
            );

            PdfWriter.getInstance(documento, salida);

            documento.open();

            com.lowagie.text.Font titulo =
                FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 18
                );

            Paragraph encabezado = new Paragraph(
                "VALEXPRESS - REPORTE DE ENVIOS",
                titulo
            );

            encabezado.setAlignment(Element.ALIGN_CENTER);

            documento.add(encabezado);

            documento.add(new Paragraph(" "));
            documento.add(new Paragraph(
                "Total de registros: " + envios.size()
            ));
            documento.add(new Paragraph(
                "Fecha de generacion: " +
                java.time.LocalDateTime.now()
            ));
            documento.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(7);
            tabla.setWidthPercentage(100);

            tabla.setWidths(new float[]{
                1.5f, 1.5f, 1.5f, 1.2f,
                0.8f, 1.2f, 1.2f
            });

            String[] titulos = {
                "Codigo", "Remitente", "Destinatario",
                "Documento", "Peso KG", "Estado", "Registro"
            };

            com.lowagie.text.Font fuenteEncabezado =
                FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 9
                );

            for (String texto : titulos) {

                PdfPCell celda = new PdfPCell(
                    new Phrase(texto, fuenteEncabezado)
                );

                celda.setHorizontalAlignment(Element.ALIGN_CENTER);
                celda.setPadding(6);

                tabla.addCell(celda);
            }

            com.lowagie.text.Font fuenteDatos =
                FontFactory.getFont(
                    FontFactory.HELVETICA, 8
                );

            for (Envio envio : envios) {

                tabla.addCell(new Phrase(
                    envio.getCodigoSeguimiento(), fuenteDatos
                ));

                tabla.addCell(new Phrase(
                    envio.getRemitente(), fuenteDatos
                ));

                tabla.addCell(new Phrase(
                    envio.getDestinatario(), fuenteDatos
                ));

                tabla.addCell(new Phrase(
                    envio.getDocumentoDestinatario(), fuenteDatos
                ));

                tabla.addCell(new Phrase(
                    envio.getPesoKg().toString(), fuenteDatos
                ));

                tabla.addCell(new Phrase(
                    envio.getEstadoEnvio().name(), fuenteDatos
                ));

                tabla.addCell(new Phrase(
                    envio.getEstadoRegistro().name(), fuenteDatos
                ));
            }

            documento.add(tabla);
            documento.close();

            return salida.toByteArray();

        } catch (DocumentException e) {
            throw new IOException(
                "Error al generar PDF: " + e.getMessage(), e
            );
        }
    }
}
