package one.digitalinnovation.gof;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Projeto Spring Boot gerado via Spring Initializr.
 * Módulos utilizados:
 * <ul>
 *   <li>Spring Data JPA</li>
 *   <li>Spring Web</li>
 *   <li>H2 Database</li>
 *   <li>OpenFeign</li>
 * </ul>
 *
 * Padrões de projeto demonstrados:
 * <ul>
 *   <li><b>Singleton</b> — beans gerenciados pelo Spring</li>
 *   <li><b>Strategy</b> — interface {@code ClienteService} com múltiplas implementações possíveis</li>
 *   <li><b>Facade</b> — {@code ClienteRestController} abstraindo a complexidade interna</li>
 * </ul>
 *
 * @author falvojr
 */
@EnableFeignClients
@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
}
