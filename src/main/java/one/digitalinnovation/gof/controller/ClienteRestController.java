package one.digitalinnovation.gof.controller;

import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.service.ClienteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Controller REST que expõe os endpoints de gerenciamento de clientes.
 *
 * <p>Atua como <b>Facade</b>: abstrai toda a complexidade interna
 * (integração com banco de dados H2 e API ViaCEP) por trás de uma
 * interface REST simples e coesa.</p>
 *
 * <p>Documentação interativa disponível em:
 * <a href="http://localhost:8080/swagger-ui.html">Swagger UI</a></p>
 *
 * @author falvojr
 */
@RestController
@RequestMapping("clientes")
public class ClienteRestController {

	private final ClienteService clienteService;

	/**
	 * Injeção via construtor — torna a dependência explícita e facilita testes.
	 */
	public ClienteRestController(ClienteService clienteService) {
		this.clienteService = clienteService;
	}

	/**
	 * Lista todos os clientes cadastrados.
	 *
	 * @return 200 OK com a lista de clientes
	 */
	@GetMapping
	public ResponseEntity<Iterable<Cliente>> buscarTodos() {
		return ResponseEntity.ok(clienteService.buscarTodos());
	}

	/**
	 * Busca um cliente pelo ID.
	 *
	 * @return 200 OK com o cliente, ou 404 Not Found se não existir
	 */
	@GetMapping("/{id}")
	public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) {
		return clienteService.buscarPorId(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	/**
	 * Cadastra um novo cliente, buscando o endereço pelo CEP informado.
	 *
	 * @return 201 Created com o cliente criado e o Location no header
	 */
	@PostMapping
	public ResponseEntity<Cliente> inserir(@RequestBody Cliente cliente) {
		clienteService.inserir(cliente);
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(cliente.getId())
				.toUri();
		return ResponseEntity.created(location).body(cliente);
	}

	/**
	 * Atualiza os dados de um cliente existente.
	 *
	 * @return 200 OK com o cliente atualizado, ou 404 Not Found se não existir
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Cliente> atualizar(@PathVariable Long id, @RequestBody Cliente cliente) {
		return clienteService.buscarPorId(id)
				.map(existente -> {
					clienteService.atualizar(id, cliente);
					return ResponseEntity.ok(cliente);
				})
				.orElse(ResponseEntity.notFound().build());
	}

	/**
	 * Remove um cliente pelo ID.
	 *
	 * @return 204 No Content
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		clienteService.deletar(id);
		return ResponseEntity.noContent().build();
	}
}
