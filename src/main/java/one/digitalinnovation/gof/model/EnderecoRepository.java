package one.digitalinnovation.gof.model;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório JPA para a entidade {@link Endereco}.
 * Usa o CEP (String) como chave primária.
 *
 * <p>Permite verificar se um CEP já foi consultado e persistido anteriormente,
 * evitando chamadas desnecessárias à API do ViaCEP.</p>
 */
@Repository
public interface EnderecoRepository extends CrudRepository<Endereco, String> {
}
