# Atividade 5 - automanager
Esta pasta é o automanager da atividade 4, com a claim `perfis` no token JWT (`ServicoJwt` e `Autenticador`). As APIs da atividade 5 estão nos projetos `servico-*`; veja o README da pasta raiz.

---

# Atividade 4 - Atualização de segurança (JWT)

API do automanager com **autenticação e autorização via JSON Web Token**.

## Como autenticar
`POST /login` é a única rota pública. Corpo:
```json
{ "nomeUsuario": "admin", "senha": "123456" }
```
A resposta traz o token no cabeçalho `Authorization: Bearer <token>` e no corpo (`{"token":"..."}`).
Nas demais requisições envie o cabeçalho `Authorization: Bearer <token>`.

| Situação | Resposta |
|---|---|
| Sem token, token inválido ou expirado | 401 |
| Token válido, mas o perfil não pode fazer isso | 403 |

Usuários criados na subida da aplicação (senha de todos: `123456`):

| nomeUsuario | Perfil |
|---|---|
| `admin` | ADMINISTRADOR |
| `gerente` | GERENTE |
| `dompedrofuncionario` | VENDEDOR |
| `dompedrocliente` | CLIENTE |
| `dompedrofornecedor` | FORNECEDOR (sem autorização na API) |

As senhas são gravadas com **BCrypt**. O token vale 1 hora (`jwt.expiracao` em `application.properties`).

## Autorização por perfil (Tabela 1)
| Recurso | Administrador | Gerente | Vendedor | Cliente |
|---|---|---|---|---|
| Usuários | CRUD em todos | CRUD em gerente, vendedor e cliente | CRUD somente em cliente | lê só o próprio cadastro |
| Credenciais | CRUD (lista geral só admin) | CRUD das contas dos usuários que gerencia | CRUD das contas de clientes | lê só a própria |
| Serviços e mercadorias | CRUD | CRUD | somente leitura | sem acesso |
| Vendas | CRUD | CRUD | cria as suas (funcionário = ele mesmo) e lê as suas | lê as vendas em que foi cliente |
| Veículos | CRUD | CRUD | CRUD | lê os próprios |
| Empresas | CRUD | somente leitura | sem acesso | sem acesso |

Decisões onde a Tabela 1 é omissa: veículos acompanham o cliente; empresas só o administrador altera; fornecedor
(perfil que já existia na base) só o administrador gerencia; qualquer usuário autenticado pode ler o próprio cadastro.

Como funciona: `@PreAuthorize` em cada endpoint decide pelo perfil; regras que dependem do dado ficam em
`modelos/Permissoes` (ex.: o vendedor não consegue criar nem promover um usuário a perfil acima de cliente) e nos controllers
(listas filtradas, venda só do próprio vendedor).

## Estrutura nova
- `configuracao/Seguranca` - rotas públicas, filtros, BCrypt e `@EnableGlobalMethodSecurity`
- `filtros/Autenticador` (login) e `filtros/Autorizador` (lê o token em cada requisição)
- `jwt/ServicoJwt` - gera e valida o token
- `adaptadores/UserDetailsImpl` e `UserDetailsServiceImpl` - ligam `Usuario`/`CredencialUsuarioSenha` ao Spring Security
- `modelos/Permissoes`, `CodificadorSenha`, `LoginRequisicao`

## Roteiro de testes (Postman)
1. `POST /login` como `dompedrofuncionario` (vendedor) e guarde o token.
2. `GET /mercadorias` com o token: 200. `DELETE /mercadoria/excluir/1`: 403.
3. `POST /usuario/cadastro/1` com `"perfis": ["GERENTE"]`: 403. Com `"perfis": ["CLIENTE"]`: 201.
4. `POST /venda/cadastro/1` com `funcionarioId` de outro usuário: 403.
5. `GET /vendas` como `dompedrocliente`: só as vendas dele. `GET /usuarios`: só o próprio cadastro.
6. Qualquer rota sem token: 401.
7. Como `admin`, `POST /usuario/cadastro/1` com `"perfis": ["ADMINISTRADOR"]`: 201.

---

# Atividade 3 - Atualização de base
## Endpoints
| Recurso | GET um | GET todos | POST | PUT | DELETE |
|---|---|---|---|---|---|
| Empresa | `/empresa/{id}` | `/empresas` | `/empresa/cadastro` | `/empresa/atualizar` | `/empresa/excluir/{id}` |
| Usuário | `/usuario/{id}` | `/usuarios` | `/usuario/cadastro/{empresaId}` | `/usuario/atualizar` | `/usuario/excluir/{id}` |
| Veículo | `/veiculo/{id}` | `/veiculos` | `/veiculo/cadastro/{usuarioId}` | `/veiculo/atualizar` | `/veiculo/excluir/{id}` |
| Mercadoria | `/mercadoria/{id}` | `/mercadorias` | `/mercadoria/cadastro/{empresaId}?fornecedorId=` | `/mercadoria/atualizar` | `/mercadoria/excluir/{id}` |
| Serviço | `/servico/{id}` | `/servicos` | `/servico/cadastro/{empresaId}` | `/servico/atualizar` | `/servico/excluir/{id}` |
| Venda | `/venda/{id}` | `/vendas` | `/venda/cadastro/{empresaId}` | `/venda/atualizar/{id}` | `/venda/excluir/{id}` |
| Credencial | `/credencial/{id}` | `/credenciais` | `/credencial/cadastro/{usuarioId}` | `/credencial/atualizar` | `/credencial/excluir/{id}` |


## Exemplos de corpo (JSON)
Usuário (`POST /usuario/cadastro/1`):
```json
{ "nome": "Maria Souza", "perfis": ["CLIENTE"],
  "telefones": [{ "ddd": "12", "numero": "999990000" }],
  "emails": [{ "endereco": "maria@email.com" }],
  "documentos": [{ "tipo": "CPF", "dataEmissao": "2020-01-10", "numero": "11122233344" }] }
```
Credencial (`POST /credencial/cadastro/2`) — o campo `tipo` é obrigatório:
```json
{ "tipo": "usuario-senha", "nomeUsuario": "maria", "senha": "123456", "inativo": false }
{ "tipo": "codigo-barra", "codigo": 98765432101, "inativo": false }
```
Veículo (`POST /veiculo/cadastro/3`, usuário com perfil CLIENTE):
```json
{ "tipo": "HATCH", "modelo": "etios", "placa": "XYZ-1234" }
```
Venda (`POST /venda/cadastro/1`; todos precisam pertencer à empresa e o veículo ao cliente):
```json
{ "identificacao": "V-0003", "clienteId": 4, "funcionarioId": 2, "veiculoId": 1,
  "mercadoriasIds": [1], "servicosIds": [1, 2] }
```
