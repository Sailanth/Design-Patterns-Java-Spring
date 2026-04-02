package one.digitalinnovation.gof.model;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório JPA para a entidade {@link Cliente}.
 * Herda operações CRUD do {@link CrudRepository}.
 *
 * <p>Padrão <b>Repository</b>: abstrai o acesso ao banco de dados,
 * desacoplando a camada de serviço da infraestrutura de persistência.</p>
 */
@Repository
public interface ClienteRepository extends CrudRepository<Cliente, Long> {
}
