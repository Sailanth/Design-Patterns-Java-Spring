# 🧩 Lab Padrões de Projeto com Spring Boot

> API REST em Java com Spring Boot que demonstra na prática três padrões de projeto clássicos do GoF: **Singleton**, **Strategy** e **Facade** — integrada ao banco H2 e à API pública ViaCEP.

---

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Padrões de Projeto](#padrões-de-projeto)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Pré-requisitos](#pré-requisitos)
- [Como Executar](#como-executar)
- [Endpoints da API](#endpoints-da-api)
- [Melhorias Implementadas](#melhorias-implementadas)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Contribuindo](#contribuindo)

---

## 📖 Sobre o Projeto

Este projeto implementa um CRUD de **Clientes** em que o endereço é automaticamente preenchido a partir do **CEP** informado, consumindo a API pública [ViaCEP](https://viacep.com.br). Os dados são persistidos em banco de dados H2 em memória.

O objetivo principal é demonstrar como padrões de projeto GoF se manifestam naturalmente no ecossistema Spring Boot.

---

## 🎯 Padrões de Projeto

| Padrão | Onde é aplicado |
|--------|-----------------|
| **Singleton** | Todos os beans Spring (`@Service`, `@Repository`, `@RestController`) são singletons por padrão — uma única instância gerenciada pelo contexto da aplicação |
| **Strategy** | `ClienteService` é uma interface que define o contrato de negócio. `ClienteServiceImpl` é a implementação concreta, mas outras podem ser criadas sem alterar os consumidores |
| **Facade** | `ClienteRestController` expõe uma API REST simples, ocultando toda a complexidade interna: acesso ao banco via JPA, cache de CEPs e integração com o ViaCEP via OpenFeign |

---

## 🛠 Tecnologias

- **Java 11**
- **Spring Boot 2.7.x**
- **Spring Data JPA** — persistência com H2
- **Spring Cloud OpenFeign** — client HTTP declarativo para o ViaCEP
- **H2 Database** — banco em memória (sem necessidade de instalação)
- **springdoc-openapi** — documentação Swagger UI automática
- **JUnit 5 + MockMvc** — testes de integração

---

## 🏗 Arquitetura

```
┌─────────────────────────────────────────────────────┐
│               ClienteRestController                  │  ← Facade (REST API)
│          GET / POST / PUT / DELETE /clientes         │
└────────────────────┬────────────────────────────────┘
                     │ usa
          ┌──────────▼──────────┐
          │   ClienteService    │  ← Strategy (interface)
          │   (interface)       │
          └──────────┬──────────┘
                     │ implementado por
          ┌──────────▼──────────┐
          │ ClienteServiceImpl  │  ← Singleton (Spring @Service)
          └──────┬──────┬───────┘
                 │      │
    ┌────────────▼─┐  ┌─▼──────────────┐
    │ ClienteRepo  │  │  EnderecoRepo  │  ← Repository (Spring Data)
    │   (H2 JPA)   │  │   (H2 JPA)    │
    └──────────────┘  └───────┬────────┘
                              │ cache miss
                    ┌─────────▼────────┐
                    │  ViaCepService   │  ← OpenFeign Client
                    │  (API externa)   │
                    └──────────────────┘
```

---

## ✅ Pré-requisitos

- Java JDK 11 ou superior
- Maven 3.6+

---

## ▶️ Como Executar

```bash
# 1. Clone o repositório
git clone https://github.com/seu-usuario/lab-padroes-projeto-spring.git
cd lab-padroes-projeto-spring

# 2. Execute com Maven Wrapper
./mvnw spring-boot:run
```

A aplicação sobe na porta **8080** por padrão.

**Links úteis após subir:**

| Recurso | URL |
|---------|-----|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Console H2 | http://localhost:8080/h2-console |
| API Clientes | http://localhost:8080/clientes |

> **H2 Console:** JDBC URL: `jdbc:h2:mem:clientesdb` · Usuário: `sa` · Senha: _(vazio)_

---

## 🔌 Endpoints da API

### `GET /clientes`
Retorna todos os clientes cadastrados.

**Response `200 OK`:**
```json
[
  {
    "id": 1,
    "nome": "João Silva",
    "endereco": {
      "cep": "01001-000",
      "logradouro": "Praça da Sé",
      "bairro": "Sé",
      "localidade": "São Paulo",
      "uf": "SP"
    }
  }
]
```

---

### `GET /clientes/{id}`
Retorna um cliente pelo ID.

- `200 OK` — cliente encontrado
- `404 Not Found` — cliente não existe

---

### `POST /clientes`
Cria um novo cliente. O endereço é preenchido automaticamente via ViaCEP.

**Request body:**
```json
{
  "nome": "Maria Souza",
  "endereco": {
    "cep": "01310-100"
  }
}
```

- `201 Created` — cliente criado (com `Location` no header)

---

### `PUT /clientes/{id}`
Atualiza os dados de um cliente existente.

- `200 OK` — cliente atualizado
- `404 Not Found` — cliente não existe

---

### `DELETE /clientes/{id}`
Remove um cliente pelo ID.

- `204 No Content`

---

## 🔧 Melhorias Implementadas

Em relação ao código original, as seguintes melhorias foram aplicadas:

### 1. Bug corrigido: `atualizar()` não aplicava o ID ao cliente
O método original buscava o cliente no banco pelo ID, mas salvava o objeto recebido do body **sem o ID**, causando a criação de um novo registro em vez de atualizar o existente. Corrigido com `cliente.setId(id)` antes de salvar.

### 2. Bug corrigido: `buscarPorId()` lançava exceção silenciosa
O original chamava `Optional.get()` diretamente, lançando `NoSuchElementException` se o ID não existisse. Substituído por `Optional<Cliente>` como retorno, deixando o tratamento para o controller.

### 3. HTTP status codes corrigidos no controller
- `POST` agora retorna **`201 Created`** com o header `Location` apontando para o recurso criado (anteriormente retornava `200 OK`)
- `DELETE` agora retorna **`204 No Content`** (anteriormente retornava `200 OK`)
- `GET /{id}` e `PUT /{id}` agora retornam **`404 Not Found`** quando o recurso não existe

### 4. Injeção de dependências via construtor
`@Autowired` em campos foi substituído por injeção via construtor em `ClienteServiceImpl` e `ClienteRestController`. Isso torna as dependências explícitas, facilita testes unitários e é a prática recomendada pelo Spring desde a versão 4.x.

### 5. `application.properties` adicionado
O projeto original não tinha nenhum arquivo de configuração. Adicionado com configurações do H2, JPA/Hibernate e Swagger UI.

### 6. Testes reais com MockMvc
O teste original apenas verificava se o contexto Spring subia (`contextLoads()`). Adicionada suíte de testes de integração com `MockMvc` cobrindo todos os endpoints: GET all, GET by id (200 e 404), POST (201), PUT (200 e 404) e DELETE (204).

### 7. `toString()` adicionado em `Cliente` e `Endereco`
Facilita logging e debug sem depender de um serializador externo.

### 8. `@Column(nullable = false)` em `Cliente.nome`
Garante integridade no banco: o campo nome não pode ser nulo.

### 9. Versões atualizadas no `pom.xml`
Spring Boot atualizado de `2.5.4` para `2.7.18` (última versão da linha 2.x, com suporte de segurança estendido) e Spring Cloud de `2020.0.3` para `2021.0.8`.

### 10. Javadoc aprimorado
Documentação inline adicionada ou expandida em todas as classes e métodos relevantes, explicando os padrões de projeto aplicados em cada ponto.

---

## 📁 Estrutura do Projeto

```
lab-padroes-projeto-spring/
├── src/
│   ├── main/
│   │   ├── java/one/digitalinnovation/gof/
│   │   │   ├── Application.java                     ← entry point
│   │   │   ├── controller/
│   │   │   │   └── ClienteRestController.java        ← Facade (REST)
│   │   │   ├── model/
│   │   │   │   ├── Cliente.java                      ← entidade JPA
│   │   │   │   ├── ClienteRepository.java            ← Repository pattern
│   │   │   │   ├── Endereco.java                     ← entidade JPA
│   │   │   │   └── EnderecoRepository.java           ← Repository pattern
│   │   │   └── service/
│   │   │       ├── ClienteService.java               ← Strategy (interface)
│   │   │       ├── ViaCepService.java                ← OpenFeign client
│   │   │       └── impl/
│   │   │           └── ClienteServiceImpl.java       ← Singleton + Facade
│   │   └── resources/
│   │       └── application.properties               ← configurações H2/JPA/Swagger
│   └── test/
│       └── java/one/digitalinnovation/gof/
│           └── ClienteRestControllerTest.java        ← testes MockMvc
└── pom.xml
```

---

## 🤝 Contribuindo

Contribuições são bem-vindas!

- ⭐ Deixe uma estrela se o projeto te ajudou
- 🐛 Abra uma *issue* para reportar problemas
- 🔀 Faça um *fork* e envie um *pull request* com melhorias

---

*Projeto baseado no código original de [Venilton FalvoJr](https://github.com/falvojr), criado para a plataforma [Digital Innovation One](https://web.digitalinnovation.one/) como laboratório prático de Padrões de Projeto com Spring Boot.*
