
package hct.torres.martinez.ana.service;

import hct.torres.martinez.ana.model.Envio;
import java.util.List;

public interface EnvioService {

    List<Envio> listarTodos();

    List<Envio> listarActivos();

    List<Envio> listarInactivos();

    Envio buscarPorId(Long id);

    Envio registrar(Envio envio);

    Envio actualizar(Long id, Envio envio);

    Envio eliminar(Long id);

    Envio restaurar(Long id);

    List<Envio> buscar(
            String busqueda,
            String departamento,
            String provincia,
            String distrito
    );
}
