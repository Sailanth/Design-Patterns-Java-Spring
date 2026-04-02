package one.digitalinnovation.gof;

import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.service.ClienteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ClienteRestControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ClienteService clienteService;

	private Cliente clienteFixo;

	@BeforeEach
	void setUp() {
		Endereco endereco = new Endereco();
		endereco.setCep("01001-000");
		endereco.setLogradouro("Praça da Sé");
		endereco.setLocalidade("São Paulo");
		endereco.setUf("SP");

		clienteFixo = new Cliente();
		clienteFixo.setId(1L);
		clienteFixo.setNome("João Silva");
		clienteFixo.setEndereco(endereco);
	}

	@Test
	@DisplayName("GET /clientes deve retornar 200 com lista de clientes")
	void buscarTodos_deveRetornar200() throws Exception {
		when(clienteService.buscarTodos()).thenReturn(List.of(clienteFixo));

		mockMvc.perform(get("/clientes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].nome").value("João Silva"));
	}

	@Test
	@DisplayName("GET /clientes/{id} deve retornar 200 quando cliente existe")
	void buscarPorId_deveRetornar200_quandoExiste() throws Exception {
		when(clienteService.buscarPorId(1L)).thenReturn(Optional.of(clienteFixo));

		mockMvc.perform(get("/clientes/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("João Silva"))
				.andExpect(jsonPath("$.endereco.cep").value("01001-000"));
	}

	@Test
	@DisplayName("GET /clientes/{id} deve retornar 404 quando cliente não existe")
	void buscarPorId_deveRetornar404_quandoNaoExiste() throws Exception {
		when(clienteService.buscarPorId(99L)).thenReturn(Optional.empty());

		mockMvc.perform(get("/clientes/99"))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("POST /clientes deve retornar 201 ao criar cliente")
	void inserir_deveRetornar201() throws Exception {
		doNothing().when(clienteService).inserir(any(Cliente.class));

		String body = """
				{
				  "nome": "Maria Souza",
				  "endereco": { "cep": "01310-100" }
				}
				""";

		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated());
	}

	@Test
	@DisplayName("PUT /clientes/{id} deve retornar 200 ao atualizar cliente existente")
	void atualizar_deveRetornar200_quandoExiste() throws Exception {
		when(clienteService.buscarPorId(1L)).thenReturn(Optional.of(clienteFixo));
		doNothing().when(clienteService).atualizar(eq(1L), any(Cliente.class));

		String body = """
				{
				  "nome": "João Atualizado",
				  "endereco": { "cep": "01001-000" }
				}
				""";

		mockMvc.perform(put("/clientes/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isOk());
	}

	@Test
	@DisplayName("PUT /clientes/{id} deve retornar 404 quando cliente não existe")
	void atualizar_deveRetornar404_quandoNaoExiste() throws Exception {
		when(clienteService.buscarPorId(99L)).thenReturn(Optional.empty());

		String body = """
				{
				  "nome": "Ninguém",
				  "endereco": { "cep": "00000-000" }
				}
				""";

		mockMvc.perform(put("/clientes/99")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("DELETE /clientes/{id} deve retornar 204")
	void deletar_deveRetornar204() throws Exception {
		doNothing().when(clienteService).deletar(1L);

		mockMvc.perform(delete("/clientes/1"))
				.andExpect(status().isNoContent());
	}
}
