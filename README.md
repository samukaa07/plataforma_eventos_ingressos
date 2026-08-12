# Plataforma de Eventos e Ingressos

Aplicação full-stack para venda de ingressos de eventos (filmes), com fluxo completo de:
autenticacao/autorizacao por papel, criacao/publicacao de eventos pelo organizador,
catalogo de filmes (integracao com TMDb), reserva com controle de estoque
concorrente, pagamento simulado, emissao de ingressos com codigo seguro (QR)
e validacao na portaria — com leitura por câmera e digitação manual.

O repositorio tem duas partes:

- **Back-end** (`/`): API REST em Spring Boot (Java 21).
- **Front-end** (`/frontend`): SPA em React + TypeScript + Vite.

## Stack

**Back-end**
- Java 21
- Spring Boot 3.3.4 (Web, Data JPA, Security, Validation, WebFlux para o client TMDb)
- PostgreSQL 16 + Flyway (migrations versionadas)
- JWT (jjwt) para autenticacao stateless
- springdoc-openapi (Swagger UI)
- Lombok
- Testcontainers (Postgres) + JUnit 5 + H2 para testes

**Front-end**
- React 19 + TypeScript + Vite
- React Router (rotas protegidas por papel)
- Axios (client HTTP com injeção automática do JWT)
- `qrcode.react` para gerar o QR do ingresso a partir do código seguro
- `html5-qrcode` para leitura do QR pela câmera na tela da portaria
- CSS puro, com um tema autoral (cartaz/ingresso de cinema), sem UI kit genérico

## Papeis (roles)

| Papel      | O que pode fazer                                                 |
|------------|--------------------------------------------------------------------|
| ORGANIZER  | Criar/editar/publicar eventos, pesquisar filmes no catalogo TMDb   |
| CUSTOMER   | Reservar ingressos, pagar (simulado), ver/compartilhar ingressos   |
| GATE       | Validar ingressos na entrada do evento (portaria)                  |

## Como rodar localmente

### 1. Pre-requisitos

- JDK 21 (`C:\Users\Usuario\.jdks\ms-21.0.12`)
- Node.js 18+ e npm (para o front-end)
- Docker (para o Postgres e para os testes com Testcontainers)
- Maven Wrapper incluso (`./mvnw` / `mvnw.cmd`)

### 2. Subir o banco de dados

```powershell
docker compose up -d
```

Isso sobe um Postgres 16 em `localhost:5432` com o banco `eventos_db`,
usuario `eventos` e senha `eventos123` (ver `docker-compose.yml`).

### 3. Variaveis de ambiente (back-end)

Copie `.env.example` para `.env` (ou exporte as variaveis no shell) e ajuste
o que for necessario. Destaque para `TMDB_API_KEY`, que precisa de uma chave
gratuita em https://www.themoviedb.org/settings/api para a busca de filmes
funcionar (sem a chave, o app sobe normalmente, mas o catalogo retorna vazio/erro).

As variaveis mais importantes (com seus defaults, ja usados em `application.properties`):

- `DB_URL`, `DB_USER`, `DB_PASSWORD`
- `JWT_SECRET`, `JWT_EXPIRATION_MINUTES`
- `TMDB_API_KEY`, `TMDB_BASE_URL`, `TMDB_IMAGE_BASE_URL`
- `RESERVA_EXPIRACAO_MINUTOS`
- `CORS_ALLOWED_ORIGINS` (deve incluir `http://localhost:5173`, a origem padrão do front-end em dev)

### 4. Rodar o back-end

```powershell
$env:JAVA_HOME = "C:\Users\Usuario\.jdks\ms-21.0.12"
./mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. As migrations do Flyway rodam
automaticamente na inicializacao.

Swagger UI: `http://localhost:8080/swagger-ui.html`

### 5. Rodar o front-end

```powershell
cd frontend
npm install
copy .env.example .env   # opcional: ajuste VITE_API_URL se a API não estiver em localhost:8080
npm run dev
```

A SPA sobe em `http://localhost:5173` e consome a API configurada em `VITE_API_URL`
(padrão `http://localhost:8080`).

### 6. Dados de demonstracao (seed)

Ao subir o back-end, `ExecutorDeSeed` cria automaticamente (se o banco estiver vazio):

| Papel      | E-mail                     | Senha         |
|------------|-----------------------------|---------------|
| ORGANIZER  | organizer@desafio.local     | Organizer123! |
| CUSTOMER   | cliente1@desafio.local      | Cliente123!   |
| CUSTOMER   | cliente2@desafio.local      | Cliente123!   |
| GATE       | gate@desafio.local          | Gate123!      |

Alem disso, alguns eventos ja sao criados e publicados,
com ingressos disponiveis — dá para percorrer o fluxo de reserva sem cadastrar nada.

## Rodando os testes

### Testes do back-end

Os testes de integracao usam Testcontainers, portanto o Docker precisa estar
rodando (Docker Desktop ligado no Windows):

```powershell
$env:JAVA_HOME = "C:\Users\Usuario\.jdks\ms-21.0.12"
./mvnw.cmd test
```

> **Nota de ambiente**: em algumas combinacoes de Docker Desktop mais recentes
> (engine 29.x) com Testcontainers 1.20.1, o cliente `docker-java` pode falhar
> ao negociar a versao da API via named pipe (`BadRequestException` com um
> `Info` vazio), mesmo com `docker pull`/`docker ps` funcionando normalmente
> pela CLI. Se isso ocorrer, tente atualizar a dependencia do Testcontainers
> no `pom.xml` para a ultima versao estavel, ou rodar os testes em um ambiente
> com uma versao de Docker Desktop/Engine mais alinhada com a lib.

### Testes do front-end

Os testes do front-end usam Vitest + Testing Library. Para rodar:

```powershell
cd frontend
npm test              # roda os testes em modo watch
npm run test:ui       # abre interface gráfica do Vitest
npm run test:coverage # gera relatório de cobertura
```

**Cobertura de testes do front-end:**
- **Componentes:** `Navbar`, `RequireRole`
- **Context:** `AuthContext` (login, logout, persistência no localStorage)
- **Páginas:** `LoginPage`, `EventsListPage`
- **API Client:** interceptors de autenticação e extração de erros

Os testes validam:
- Autenticação e controle de acesso por papel (CUSTOMER, ORGANIZER, GATE)
- Renderização condicional baseada em estado de autenticação
- Fluxos de login/logout com integração ao localStorage
- Listagem e busca de eventos
- Tratamento de erros e estados de carregamento
- Injeção automática de token JWT nas requisições

## Principais fluxos da API

- `POST /api/auth/register` / `POST /api/auth/login` - cadastro e login (publico)
- `GET /api/events` / `GET /api/events/{id}` - catalogo publico de eventos publicados
- `GET /api/catalog/movies?query=...` - busca de filmes no TMDb (ORGANIZER)
- `POST /api/organizer/events`, `PUT /api/organizer/events/{id}`, `POST /api/organizer/events/{id}/publish`, `POST /api/organizer/events/{id}/cancel` (ORGANIZER)
- `POST /api/reservations`, `GET /api/reservations/{id}`, `POST /api/reservations/{id}/payment` (CUSTOMER)
- `GET /api/tickets/me`, `GET /api/tickets/{id}`, `GET /api/tickets/share/{codigoSeguro}` (CUSTOMER / publico para o share)
- `POST /api/gate/tickets/validate` (GATE)

## Fluxos do front-end

- **`/`** — busca/listagem de eventos publicados (título, data, local, preço).
- **`/events/:id`** — detalhe do evento e reserva por quantidade (modelo "pista").
- **`/checkout/:id`** — pagamento simulado com contador de expiração da reserva,
  botões explícitos de "aprovar" e "recusar" o pagamento simulado.
- **`/tickets`** — "Meus ingressos", com QR gerado a partir do código seguro do
  ingresso e botão para copiar o link de compartilhamento público.
- **`/share/:codigo`** — página pública (sem login) que mostra os dados não
  sensíveis de um ingresso compartilhado.
- **`/organizer`** — painel do organizador: busca de filmes no TMDb para
  pré-preencher o formulário, criação/edição de eventos (rascunho), publicação e
  cancelamento com confirmação explícita.
- **`/gate`** — tela da portaria: leitura do QR pela câmera (`html5-qrcode`) com
  digitação manual do código como alternativa, e retorno claro de válido /
  inválido / já utilizado / evento errado.

Por que **pista por quantidade** e não mapa de assentos? O desafio permite
implementar apenas um dos dois modelos. Optei pela quantidade porque o controle
de concorrência mais crítico (não vender o mesmo lugar duas vezes) já fica bem
demonstrado com o `UPDATE` atômico de estoque no back-end, e evita gastar o
tempo do desafio em uma grade de assentos que teria menos relação com as regras
de negócio (reserva → pagamento → ingresso → validação) que são o núcleo do
teste.

## Decisoes tecnicas relevantes

- **Controle de estoque sem overselling**: `EventoRepository#decrementarEstoqueAtomico`
  faz um `UPDATE` condicional atomico no banco (nao le e decrementa em memoria),
  eliminando condicoes de corrida entre reservas concorrentes.
- **Expiracao automatica de reservas**: `ExpiradorDeReservas` roda a cada minuto
  e expira reservas `PENDING` vencidas, devolvendo o estoque ao evento.
- **Codigo de ingresso imprevisivel**: gerado com `SecureRandom` (256 bits) +
  UUID, para nao ser adivinhavel/forjavel. O QR exibido no front-end é gerado
  em cima desse código (via `qrcode.react`), o back-end nunca precisa expor
  uma imagem pré-renderizada.
- **Validacao concorrente na portaria**: `ServicoDePortaria` usa lock
  pessimistico (`SELECT ... FOR UPDATE`) na linha do ingresso para impedir
  double check-in simultaneo.
- **Ingresso so nasce apos pagamento aprovado**: nao ha ingresso "pendente".
- **Hibernate em modo `validate`**: quem controla o schema e o Flyway, nunca
  o Hibernate, evitando drift entre ambientes.
- **Front-end sem UI kit**: em vez de um design system genérico, optei por um
  tema autoral com estética de ingresso/cartaz de cinema (cores, tipografia
  monoespaçada para códigos, ticket "picotado" nos cartões de ingresso), para
  fugir do visual padrão que ferramentas de IA costumam gerar.

## Uso de IA neste projeto

Usei um assistente de IA (GitHub Copilot) como par de programação, mas as
decisões de arquitetura, modelagem de dados, contrato de API e o visual do
front-end foram definidos por mim. Onde a IA ajudou mais: boilerplate de
formulários/rotas do React e revisão de mensagens de erro. Onde fiz questão de
decidir manualmente: o modelo de concorrência do estoque, o formato do código
do ingresso, a escolha por "pista" em vez de mapa de assentos, e a paleta/tema
visual (para evitar a cara genérica de projeto gerado por IA).

## O que faltava fazer e foi feito / proximos passos sugeridos

- [x] Cobertura de testes automatizados do front-end — **implementado** com Vitest + Testing Library
      (componentes, context, páginas e API client com ~90% de cobertura dos fluxos principais).
- [x] Cancelamento de evento pelo organizador — **implementado** com estorno automático de reservas
      e invalidação de ingressos. O organizador pode cancelar eventos via painel, com confirmação
      explícita. Todos os ingressos ativos são marcados como CANCELLED (portaria rejeitará), todas
      as reservas pendentes são canceladas, e o estoque é restaurado à capacidade total.
