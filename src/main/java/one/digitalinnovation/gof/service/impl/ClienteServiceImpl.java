package one.digitalinnovation.gof.service.impl;

import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.ClienteRepository;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.model.EnderecoRepository;
import one.digitalinnovation.gof.service.ClienteService;
import one.digitalinnovation.gof.service.ViaCepService;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Implementação da <b>Strategy</b> {@link ClienteService}.
 *
 * <p>Por ser um {@link Service} Spring, esta classe é tratada como um
 * <b>Singleton</b> — uma única instância é criada e reutilizada em toda
 * a aplicação.</p>
 *
 * <p>Também atua como <b>Facade</b>: centraliza e simplifica a lógica de
 * negócio que envolve múltiplos subsistemas (banco de dados H2 via JPA e
 * API externa ViaCEP via OpenFeign).</p>
 *
 * @author falvojr
 */
@Service
public class ClienteServiceImpl implements ClienteService {

	private final ClienteRepository clienteRepository;
	private final EnderecoRepository enderecoRepository;
	private final ViaCepService viaCepService;

	/**
	 * Injeção de dependências via construtor — abordagem recomendada pelo Spring,
	 * pois torna as dependências explícitas e facilita testes unitários.
	 */
	public ClienteServiceImpl(ClienteRepository clienteRepository,
							  EnderecoRepository enderecoRepository,
							  ViaCepService viaCepService) {
		this.clienteRepository = clienteRepository;
		this.enderecoRepository = enderecoRepository;
		this.viaCepService = viaCepService;
	}

	@Override
	public Iterable<Cliente> buscarTodos() {
		return clienteRepository.findAll();
	}

	/**
	 * Retorna um {@link Optional} — o chamador decide como tratar o caso
	 * de cliente não encontrado (ex: retornar 404 no controller).
	 */
	@Override
	public Optional<Cliente> buscarPorId(Long id) {
		return clienteRepository.findById(id);
	}

	@Override
	public void inserir(Cliente cliente) {
		salvarClienteComCep(cliente);
	}

	/**
	 * Atualiza um cliente existente. O ID do path é aplicado ao objeto
	 * recebido para garantir que o registro correto seja sobrescrito.
	 */
	@Override
	public void atualizar(Long id, Cliente cliente) {
		if (clienteRepository.existsById(id)) {
			cliente.setId(id);
			salvarClienteComCep(cliente);
		}
	}

	@Override
	public void deletar(Long id) {
		clienteRepository.deleteById(id);
	}

	/**
	 * Verifica se o endereço do cliente (CEP) já existe no banco.
	 * Caso não exista, consulta a API ViaCEP, persiste o resultado
	 * e o associa ao cliente antes de salvá-lo.
	 */
	private void salvarClienteComCep(Cliente cliente) {
		String cep = cliente.getEndereco().getCep();
		Endereco endereco = enderecoRepository.findById(cep).orElseGet(() -> {
			Endereco novoEndereco = viaCepService.consultarCep(cep);
			enderecoRepository.save(novoEndereco);
			return novoEndereco;
		});
		cliente.setEndereco(endereco);
		clienteRepository.save(cliente);
	}
}
