package one.digitalinnovation.gof.service;

import one.digitalinnovation.gof.model.Cliente;

import java.util.Optional;

/**
 * Interface que define o padrão <b>Strategy</b> no domínio de clientes.
 *
 * <p>Ao depender desta interface, e não de uma implementação concreta,
 * os componentes do sistema ficam desacoplados. Novas implementações
 * (ex: com cache, com auditoria) podem ser adicionadas sem alterar os
 * consumidores.</p>
 *
 * @author falvojr
 */
public interface ClienteService {

	Iterable<Cliente> buscarTodos();

	/**
	 * Busca um cliente pelo seu ID.
	 *
	 * @param id identificador do cliente
	 * @return {@link Optional} contendo o cliente, ou vazio se não encontrado
	 */
	Optional<Cliente> buscarPorId(Long id);

	void inserir(Cliente cliente);

	void atualizar(Long id, Cliente cliente);

	void deletar(Long id);
}
