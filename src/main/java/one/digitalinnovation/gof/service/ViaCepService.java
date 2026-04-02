package one.digitalinnovation.gof.service;

import one.digitalinnovation.gof.model.Endereco;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client HTTP declarativo, criado via <b>OpenFeign</b>, para consumo da API do ViaCEP.
 *
 * <p>O Spring gera automaticamente a implementação desta interface em tempo de execução,
 * realizando as chamadas HTTP para o endereço configurado.</p>
 *
 * @see <a href="https://spring.io/projects/spring-cloud-openfeign">Spring Cloud OpenFeign</a>
 * @see <a href="https://viacep.com.br">ViaCEP</a>
 *
 * @author falvojr
 */
@FeignClient(name = "viacep", url = "https://viacep.com.br/ws")
public interface ViaCepService {

	/**
	 * Consulta os dados de endereço para um determinado CEP.
	 *
	 * @param cep CEP no formato {@code 00000-000} ou {@code 00000000}
	 * @return {@link Endereco} com os dados retornados pela API
	 */
	@GetMapping("/{cep}/json/")
	Endereco consultarCep(@PathVariable("cep") String cep);
}
