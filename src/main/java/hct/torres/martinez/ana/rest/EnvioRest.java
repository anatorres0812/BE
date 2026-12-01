
package hct.torres.martinez.ana.rest;

import hct.torres.martinez.ana.model.Envio;
import hct.torres.martinez.ana.service.EnvioService;
import hct.torres.martinez.ana.service.EnvioImportExportService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/envios")
@CrossOrigin(origins = "*")
public class EnvioRest {

    private final EnvioService envioService;
    private final EnvioImportExportService importExportService;

    public EnvioRest(
            EnvioService envioService,
            EnvioImportExportService importExportService) {

        this.envioService = envioService;
        this.importExportService = importExportService;
    }

    // LISTAR TODOS
    @GetMapping
    public ResponseEntity<List<Envio>> listarTodos(
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) String departamento,
            @RequestParam(required = false) String provincia,
            @RequestParam(required = false) String distrito) {

        if (busqueda != null || departamento != null ||
                provincia != null || distrito != null) {

            return ResponseEntity.ok(
                    envioService.buscar(
                            busqueda, departamento, provincia, distrito)
            );
        }

        return ResponseEntity.ok(envioService.listarTodos());
    }

    // LISTAR ACTIVOS
    @GetMapping("/activos")
    public ResponseEntity<List<Envio>> listarActivos() {
        return ResponseEntity.ok(envioService.listarActivos());
    }

    // LISTAR INACTIVOS
    @GetMapping("/inactivos")
    public ResponseEntity<List<Envio>> listarInactivos() {
        return ResponseEntity.ok(envioService.listarInactivos());
    }

    // CONSULTAR POR ID
    @GetMapping("/{id}")
    public ResponseEntity<Envio> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(envioService.buscarPorId(id));
    }

    // REGISTRAR
    @PostMapping
    public ResponseEntity<Envio> registrar(
            @Valid @RequestBody Envio envio) {

        return ResponseEntity.status(201)
                .body(envioService.registrar(envio));
    }

    // EDITAR
    @PutMapping("/{id}")
    public ResponseEntity<Envio> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Envio envio) {

        return ResponseEntity.ok(
                envioService.actualizar(id, envio));
    }

    // ELIMINAR LOGICAMENTE
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(
            @PathVariable Long id) {

        Envio eliminado = envioService.eliminar(id);

        return ResponseEntity.ok(Map.of(
                "mensaje", "Envío eliminado correctamente",
                "codigoSeguimiento", eliminado.getCodigoSeguimiento(),
                "estadoRegistro", eliminado.getEstadoRegistro()
        ));
    }

    // RESTAURAR
    @PatchMapping("/{id}/restaurar")
    public ResponseEntity<Envio> restaurar(
            @PathVariable Long id) {

        return ResponseEntity.ok(envioService.restaurar(id));
    }

    // IMPORTAR CSV / EXCEL
    @PostMapping(
            value = "/importar",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> importar(
            @RequestParam("archivo") MultipartFile archivo)
            throws IOException {

        int cantidad = importExportService.importar(archivo);

        return ResponseEntity.ok(Map.of(
                "mensaje", "Importación realizada correctamente",
                "registrosImportados", cantidad
        ));
    }

    // EXPORTAR EXCEL
    @GetMapping("/exportar/excel")
    public ResponseEntity<byte[]> exportarExcel()
            throws IOException {

        byte[] archivo = importExportService.exportarExcel();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=Reporte_ValExpress.xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(archivo);
    }

    // EXPORTAR PDF
    @GetMapping("/exportar/pdf")
    public ResponseEntity<byte[]> exportarPDF()
            throws IOException {

        byte[] archivo = importExportService.exportarPDF();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=Reporte_ValExpress.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(archivo);
    }
}
