# Microsserviços de cliente e produto

Atividade do curso Desenvolvedor Back-End Java (EBAC), Módulo 42: dois microsserviços independentes, um de **clientes** e um de **produtos**, que cadastram, alteram e pesquisam. Cada um é um projeto Spring Boot separado, com a própria porta e o próprio banco no MongoDB.

**Autora:** Clarisse Montenegro

![Endereços do serviço de produto na página do Swagger](docs/produto-swagger.png)

## Objetivo

| O que a atividade pede | Onde está |
|---|---|
| Dois projetos separados | [ClienteService](ClienteService) e [ProdutoService](ProdutoService) |
| Cadastrar | `POST /cliente` e `POST /produto` |
| Alterar | `PUT /cliente/{id}` e `PUT /produto/{codigo}` |
| Pesquisar | Os endereços `GET` de cada serviço |

## Como funciona

```mermaid
flowchart LR
    N[Navegador ou outro sistema] -->|porta 8081| C[ClienteService]
    N -->|porta 8082| P[ProdutoService]
    C --> BC[(banco cliente)]
    P --> BP[(banco produto)]
```

Um serviço não conhece o outro: com o de cliente parado, o de produto continua respondendo.

### Serviço de cliente, porta 8081

| Endereço | O que faz | Resposta |
|---|---|---|
| `POST /cliente` | Cadastra | 201 |
| `PUT /cliente/{id}` | Altera | 200 |
| `GET /cliente` | Lista, em páginas | 200 |
| `GET /cliente/{id}` | Busca pelo id | 200 |
| `GET /cliente/cpf/{cpf}` | Busca pelo CPF, só com números | 200 |
| `DELETE /cliente/{id}` | Remove | 204 |

### Serviço de produto, porta 8082

| Endereço | O que faz | Resposta |
|---|---|---|
| `POST /produto` | Cadastra, sempre como `ATIVO` | 201 |
| `PUT /produto/{codigo}` | Altera, sem mudar o status | 200 |
| `GET /produto` | Lista, em páginas | 200 |
| `GET /produto/{codigo}` | Busca pelo código | 200 |
| `GET /produto/status/{status}` | Lista os `ATIVO` ou os `INATIVO` | 200 |
| `DELETE /produto/{codigo}` | Inativa, sem apagar, porque o produto pode estar em vendas antigas | 200 |

As listas aceitam `page`, `size` e `sort`, como em `GET /cliente?page=0&size=10&sort=nome`.

### As regras

| Campo | Regra |
|---|---|
| CPF | 11 números, com os dígitos verificadores corretos, sem repetição |
| E-mail | Formato válido, sem repetição. É guardado em minúsculas |
| Telefone | DDD e número, só com algarismos |
| Estado | 2 letras maiúsculas |
| Código do produto | De 2 a 10 letras, números ou hifens, sem repetição. É guardado em maiúsculas |
| Valor | Maior que zero, com até 10 algarismos e 2 casas decimais |

Os demais textos são obrigatórios e têm tamanho máximo. Os erros seguem um único formato, o `ProblemDetail` do Spring:

| Situação | Código |
|---|---|
| Dados inválidos, com a explicação de cada campo em `campos` | 400 |
| Cliente ou produto não encontrado | 404 |
| CPF, e-mail ou código já cadastrado | 409 |

```json
{"detail": "Dados inválidos", "status": 400, "title": "Bad Request", "campos": {"email": "deve ser um endereço de e-mail bem formado"}}
```

## Ambiente

| Item | Versão |
|---|---|
| Java (JDK) | 21 |
| Spring Boot | 4.2.0 |
| springdoc-openapi (Swagger) | 3.3.0 |
| Maven | testado com o 3.10.2 |
| MongoDB | testado com o 9.0.9 |

## Instalação

```powershell
git clone https://github.com/MontenegroEngComp/Microsservicos_Mod42.git
cd Microsservicos_Mod42
```

O MongoDB pode ser iniciado com o Docker:

```powershell
docker run --name mongodb_ebac -p 27017:27017 -e MONGO_INITDB_ROOT_USERNAME=admin -e MONGO_INITDB_ROOT_PASSWORD=admin -v mongodb_ebac_dados:/data/db -d mongo:latest
```

Se o contêiner já existir, basta `docker start mongodb_ebac`. Os bancos `cliente` e `produto` são criados pelos próprios serviços.

A senha `admin` só serve para este exercício, em um banco local. Para usar outro servidor, defina a variável `MONGO_SERVIDOR`, cujo valor padrão é `mongodb://admin:admin@localhost:27017`.

## Como rodar

**Só os testes**, sem MongoDB:

```powershell
mvn -f ClienteService/pom.xml test
mvn -f ProdutoService/pom.xml test
```

Os resultados esperados são `Tests run: 17, Failures: 0` e `Tests run: 20, Failures: 0`, com `BUILD SUCCESS`.

**Os serviços**, cada um em um terminal:

```powershell
mvn -f ClienteService/pom.xml spring-boot:run
```

```powershell
mvn -f ProdutoService/pom.xml spring-boot:run
```

Abra as páginas do Swagger, http://localhost:8081/swagger-ui.html e http://localhost:8082/swagger-ui.html. Em um endereço, clique em **Try it out**, preencha e clique em **Execute**. Exemplos para o `POST`, com dados fictícios:

```json
{"nome": "Ana", "cpf": "12345678909", "email": "ana@teste.com", "telefone": "11999990000", "cidade": "São Paulo", "estado": "SP"}
```

```json
{"codigo": "A1", "nome": "Caneca", "descricao": "Caneca azul", "valor": 29.90}
```

| Cliente | Produto |
|---|---|
| ![Endereços do serviço de cliente](docs/cliente-swagger.png) | ![Endereços do serviço de produto](docs/produto-swagger.png) |
| ![Cadastro de cliente com resposta 201](docs/cliente-cadastro.png) | ![Cadastro de produto com resposta 201](docs/produto-cadastro.png) |

### Se algo der errado

| Sintoma | O que verificar |
|---|---|
| `Connection refused` ou `Timed out` ao iniciar | O MongoDB não está em execução |
| `Exception authenticating` | Usuário ou senha do MongoDB diferentes |
| `Port 8081 was already in use` | O serviço já está em execução em outro terminal |
| O CPF repetido é aceito | Já havia repetidos no banco, e o índice único não foi criado. Apague-os e reinicie |

## Os testes

São 37 testes em JUnit, com objetos simulados (Mockito) no lugar do banco.

| Classe | Testes | O que verifica |
|---|---|---|
| [ClienteControllerTest](ClienteService/src/test/java/br/com/rpires/cliente/ClienteControllerTest.java) | 13 | Códigos de resposta, validação de cada campo e mensagens |
| [ClienteServiceTest](ClienteService/src/test/java/br/com/rpires/cliente/ClienteServiceTest.java) | 4 | Alterar e remover só o que existe, e e-mail em minúsculas |
| [ProdutoControllerTest](ProdutoService/src/test/java/br/com/rpires/produto/ProdutoControllerTest.java) | 15 | Códigos de resposta, valor, código e mensagens |
| [ProdutoServiceTest](ProdutoService/src/test/java/br/com/rpires/produto/ProdutoServiceTest.java) | 5 | Status, inativação e código em maiúsculas |

Os dois serviços também foram executados com um MongoDB 9.0.9 temporário, por requisições e pela página do Swagger:

| Ação | Resultado |
|---|---|
| Cadastrar um cliente e repetir | 201 e depois 409 |
| Cadastrar com `ANA@teste.com`, já existindo `ana@teste.com` | 409 |
| Alterar a cidade e buscar pelo CPF | 200, com a cidade nova |
| Alterar usando o CPF de outro cliente | 409 |
| Alterar, buscar ou remover um cliente que não existe | 404 |
| Cadastrar um produto e inativar | `ATIVO` e depois `INATIVO`, e ele aparece na busca por status |
| Enviar um valor com 40 algarismos | 400 |
| Parar o serviço de cliente | O de produto continua respondendo |

### Falhas provocadas

Para conferir se os testes encontram erros, alterei o código de propósito e desfiz cada alteração depois:

| Alteração no serviço de cliente | Testes que falham |
|---|---|
| Não conferir os dígitos do CPF | 1 |
| Não conferir o e-mail | 2 |
| Aceitar qualquer telefone | 2 |
| Guardar o e-mail como foi digitado | 1 |
| Alterar sem conferir se o cliente existe | 1 |
| Remover sem conferir se o cliente existe | 1 |
| Tirar o `@Valid` do cadastro | 9 |
| Responder 400 para cadastro repetido | 1 |
| Tirar a prioridade do tratador de erros | 9 |
| Usar o idioma de quem chama | 1 |

| Alteração no serviço de produto | Testes que falham |
|---|---|
| Aceitar qualquer código | 2 |
| Aceitar 3 casas decimais | 1 |
| Aceitar valor zero ou negativo | 2 |
| Guardar o código como foi digitado | 1 |
| Perder o status ao alterar | 1 |
| Apagar em vez de inativar | 1 |

## Melhorias aplicadas

Em relação à proposta inicial da atividade:

| Melhoria | Antes | Agora |
|---|---|---|
| E-mail repetido | `ANA@teste.com` e `ana@teste.com` eram dois cadastros | São o mesmo, e o segundo é recusado |
| Código repetido | `A1`, `a1` e ` A1 ` eram três produtos | `a1` é recusado como repetido, e o código com espaços, como inválido |
| Valor exagerado | Um número com 40 algarismos causava erro 500 | Resposta 400, com a explicação |
| Casas decimais | `29.999` era aceito | Até 2 casas |
| Código com barra | `X/1` era cadastrado, mas não podia ser consultado | É recusado |
| Telefone e estado | Aceitavam qualquer texto, como `abc` e `??` | São conferidos |
| Formato dos erros | JSON inválido e endereço inexistente respondiam de outra forma, sem explicação | Mesmo formato, com a explicação em português |
| Idioma | Dependia de quem chamava | Sempre português |
| Endereço do banco | Fixo no arquivo | Pode ser trocado pela variável `MONGO_SERVIDOR` |
| Testes | 7, e nenhum do controller de produto | 37 |

O ponto de partida é o [projeto do professor](https://github.com/digaomilleniun/backend-java-ebac/tree/main/mod42), que usa o Spring Boot 2.6.4 e tem também um Config Server e o serviço de venda, que a atividade não pede.

## Organização do código

Os dois projetos têm a mesma estrutura:

```text
ClienteService/
├── pom.xml                        Bibliotecas e versão do Java
├── mvnw, mvnw.cmd e .mvn/         Executam o Maven sem instalação
└── src/
    ├── main/java/br/com/rpires/cliente/
    │   ├── controller/            Endereços da API
    │   ├── service/               Regras
    │   ├── repository/            Acesso ao MongoDB
    │   ├── domain/                Cliente e as validações dos campos
    │   └── exception/             Transforma exceções em respostas
    ├── main/resources/            Configuração e mensagens
    └── test/java/                 Testes
ProdutoService/                    Igual, com o pacote br.com.rpires.produto
docs/                              Prints do Swagger
```

## Limites do projeto

- Não há login: quem acessa o endereço pode cadastrar, alterar e remover.
- Um produto inativo não pode ser reativado.
- O código do produto pode ser alterado, e o endereço antigo deixa de funcionar.
- Com o MongoDB desligado, a resposta demora 30 segundos e vem como erro 500. Quando ele volta, o serviço também volta, sem reiniciar.
- Se duas pessoas alteram o mesmo cadastro ao mesmo tempo, vale a última gravação.
- As classes de erro se repetem nos dois projetos, para que cada um continue independente.
