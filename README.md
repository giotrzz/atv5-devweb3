# Atividade 5 (ATVV) - APIs RESTful como micro-serviços com JWT

O automanager continua dono do banco e do login. Cada informação pedida pela atividade virou um **micro-serviço
Spring Boot independente**, que valida o JWT, confere o perfil e consulta o automanager para montar a resposta.

```
                    POST /login  (JWT com os perfis)
 Diretor / Postman ------------------------------------> automanager :8080  (banco H2, entidades, login)
        |                                                      ^
        |  Authorization: Bearer <token>                       | GET /empresa/{id}, /empresas
        v                                                      | (repassa o mesmo token)
 servico-clientes :8081   servico-funcionarios :8082   servico-catalogo :8083
 servico-vendas   :8084   servico-veiculos     :8085
```

| Projeto | Porta | Informação (PDF) |
|---|---|---|
| `automanager` | 8080 | base + `/login` (atividade 4, com 2 arquivos alterados) |
| `servico-clientes` | 8081 | clientes por empresa, com informações completas |
| `servico-funcionarios` | 8082 | funcionários por empresa, com informações completas |
| `servico-catalogo` | 8083 | serviços e mercadorias disponíveis para venda por empresa |
| `servico-vendas` | 8084 | serviços e peças vendidos por empresa em um período |
| `servico-veiculos` | 8085 | veículos atendidos por empresa |

## Como rodar
Java 17. Suba **primeiro** o automanager e depois os serviços (um terminal para cada, dentro da pasta):
```
cd automanager         && ./mvnw spring-boot:run
cd servico-clientes    && ./mvnw spring-boot:run
cd servico-funcionarios && ./mvnw spring-boot:run
cd servico-catalogo    && ./mvnw spring-boot:run
cd servico-vendas      && ./mvnw spring-boot:run
cd servico-veiculos    && ./mvnw spring-boot:run
```
No Windows use `mvnw.cmd`. No Eclipse: *Import > Existing Maven Projects* na pasta raiz e rode a classe `...Application`
de cada projeto. O banco do automanager é H2 em memória (recomeça a cada subida, com os dados de exemplo).

## Endpoints
Todos são `GET`, exigem `Authorization: Bearer <token>` e respondem em JSON.

| Serviço | Uma empresa | Todas as empresas |
|---|---|---|
| clientes (8081) | `/empresa/{empresaId}/clientes` | `/empresas/clientes` |
| funcionários (8082) | `/empresa/{empresaId}/funcionarios` | `/empresas/funcionarios` |
| catálogo (8083) | `/empresa/{empresaId}/catalogo` | `/empresas/catalogo` |
| vendas (8084) | `/empresa/{empresaId}/vendas?inicio=2026-01-01&fim=2026-12-31` | `/empresas/vendas?inicio=...&fim=...` |
| veículos (8085) | `/empresa/{empresaId}/veiculos` | `/empresas/veiculos` |

Detalhes de cada resposta:
- **clientes / funcionários**: usuários da empresa com perfil CLIENTE (ou ADMINISTRADOR, GERENTE e VENDEDOR para funcionários),
  com documentos, telefones, e-mails, endereço e perfis. Vem também `quantidade`.
- **catálogo**: `servicos` (todos) e `mercadorias` (só as com `quantidade` > 0), com data de cadastro, nome, descrição e valor.
- **vendas**: `inicio` e `fim` são obrigatórios (`yyyy-MM-dd`, inclusive, fuso America/Sao_Paulo; início depois do fim = 400).
  Devolve `vendas` do período (com cliente, funcionário, veículo, serviços, mercadorias e `valorTotal`), `quantidadeVendas`,
  `valorTotal` e as listas agregadas `servicosVendidos` e `mercadoriasVendidas` (id, nome, valor unitário, quantidade vendida e total).
- **veículos**: veículos que aparecem em alguma venda da empresa, uma vez cada, com o `cliente` dono e `atendimentos` (nº de vendas).

As **credenciais** (nome de usuário e hash da senha) e os links HATEOAS internos nunca saem nas respostas dos micro-serviços.

## Autenticação e autorização
1. `POST http://localhost:8080/login` com `{ "nomeUsuario": "admin", "senha": "123456" }` devolve o token.
2. O token é o mesmo para todos os serviços (mesmo `jwt.secret` em todos os `application.properties`).
3. Cada micro-serviço valida a assinatura e a validade do token (`filtros/Autorizador`) e usa a claim `perfis` para o `@PreAuthorize`.
4. Só **ADMINISTRADOR** e **GERENTE** acessam as 5 APIs (são as consultas dos diretores dos grupos); VENDEDOR e CLIENTE recebem 403.
5. Ao consultar o automanager, o serviço repassa o token; o automanager confere o perfil de novo com os dados atuais do banco.

| Situação | Resposta |
|---|---|
| Sem token, token inválido ou expirado | 401 |
| Token válido, perfil sem permissão | 403 |
| Empresa inexistente | 404 |
| Período inválido ou ausente (vendas) | 400 |
| automanager fora do ar | 503 |

## O que mudou no automanager (2 arquivos)
- `jwt/ServicoJwt`: `gerar(nomeUsuario, perfis)` coloca a claim `perfis` no token (o `gerar(nomeUsuario)` antigo continua existindo).
- `filtros/Autenticador`: passa os perfis do usuário ao gerar o token no login.

Todo o resto é a atividade 4, sem alteração. Os micro-serviços usam só endpoints que já existiam (`/empresa/{id}` e `/empresas`).

## Roteiro de testes (Postman: `postman/atv5.postman_collection.json`)
Importe a coleção; os pedidos de login guardam o token na variável `token`.
1. Login como `admin` -> chame as 5 APIs: 200 em todas. Em `/empresa/1/vendas` use um período que inclua hoje (as vendas de exemplo são de hoje).
2. Login como `gerente` -> 200 nas 5 APIs.
3. Login como `dompedrofuncionario` (vendedor) -> as 5 APIs devolvem 403.
4. Login como `dompedrocliente` -> as 5 APIs devolvem 403.
5. Sem o cabeçalho `Authorization` -> 401. Com um token adulterado -> 401.
6. `/empresa/999/clientes` como admin -> 404. `/empresa/1/vendas` sem `inicio`/`fim` -> 400.
7. Derrube o automanager e chame qualquer API com um token ainda válido -> 503.

## Observações
- O token vale 1 hora e carrega os perfis de quando foi emitido. Se o perfil mudar nesse intervalo, o automanager (que lê o banco) passa a
  recusar com 403, mesmo que o micro-serviço ainda aceite o token.
- Em produção o `jwt.secret` viria de variável de ambiente, e não do `application.properties`.
- A classe `Autorizador`, `ServicoJwt`, `AutomanagerCliente` e `JsonUtil` se repetem nos 5 serviços de propósito: cada micro-serviço
  é um projeto independente, sem biblioteca compartilhada.
