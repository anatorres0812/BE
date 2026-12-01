
package hct.torres.martinez.ana.service;

import hct.torres.martinez.ana.model.*;
import hct.torres.martinez.ana.repository.EnvioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class EnvioServiceImpl implements EnvioService {

    private final EnvioRepository repository;

    public EnvioServiceImpl(EnvioRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Envio> listarTodos() {
        return repository.findAll()
                .stream()
                .sorted((a, b) ->
                    b.getFechaRegistro().compareTo(a.getFechaRegistro()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Envio> listarActivos() {
        return repository.findByEstadoRegistroOrderByFechaRegistroDesc(
                EstadoRegistro.ACTIVO
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Envio> listarInactivos() {
        return repository.findByEstadoRegistroOrderByFechaRegistroDesc(
                EstadoRegistro.INACTIVO
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Envio buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("No se encontró el envío con ID: " + id));
    }

    @Override
    public Envio registrar(Envio envio) {

        envio.setId(null);

        if (envio.getCodigoSeguimiento() == null ||
                envio.getCodigoSeguimiento().isBlank()) {

            String codigo;

            do {
                codigo = "VEX-" +
                        UUID.randomUUID().toString()
                                .substring(0, 10).toUpperCase();
            } while (repository.existsByCodigoSeguimiento(codigo));

            envio.setCodigoSeguimiento(codigo);

        } else if (repository.existsByCodigoSeguimiento(
                envio.getCodigoSeguimiento())) {

            throw new IllegalArgumentException(
                    "El código de seguimiento ya existe."
            );
        }

        envio.setEstadoRegistro(EstadoRegistro.ACTIVO);

        if (envio.getEstadoEnvio() == null) {
            envio.setEstadoEnvio(EstadoEnvio.PENDIENTE);
        }

        return repository.save(envio);
    }

    @Override
    public Envio actualizar(Long id, Envio datos) {

        Envio actual = buscarPorId(id);

        if (actual.getEstadoRegistro() == EstadoRegistro.INACTIVO) {
            throw new IllegalStateException(
                    "No se puede editar un envío eliminado."
            );
        }

        actual.setRemitente(datos.getRemitente());
        actual.setDestinatario(datos.getDestinatario());
        actual.setDocumentoDestinatario(datos.getDocumentoDestinatario());
        actual.setTelefonoContacto(datos.getTelefonoContacto());
        actual.setPesoKg(datos.getPesoKg());
        actual.setTipoServicio(datos.getTipoServicio());
        actual.setDepartamento(datos.getDepartamento());
        actual.setProvincia(datos.getProvincia());
        actual.setDistrito(datos.getDistrito());
        actual.setDireccionEntrega(datos.getDireccionEntrega());
        actual.setEstadoEnvio(datos.getEstadoEnvio());

        return repository.save(actual);
    }

    @Override
    public Envio eliminar(Long id) {

        Envio envio = buscarPorId(id);

        envio.setEstadoRegistro(EstadoRegistro.INACTIVO);

        return repository.save(envio);
    }

    @Override
    public Envio restaurar(Long id) {

        Envio envio = buscarPorId(id);

        envio.setEstadoRegistro(EstadoRegistro.ACTIVO);

        return repository.save(envio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Envio> buscar(
            String busqueda,
            String departamento,
            String provincia,
            String distrito) {

        return repository.buscarEnvios(
                vacioANull(busqueda),
                vacioANull(departamento),
                vacioANull(provincia),
                vacioANull(distrito)
        );
    }

    private String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
