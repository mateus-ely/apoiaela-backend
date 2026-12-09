# apoiaEla — Back-end

API da plataforma **apoiaEla**, feita com Spring Boot. Ela atende duas áreas públicas, **Apoio gratuito** e **Serviços e vagas**, além da área de ofertantes e da revisão feita pelos administradores.

As regras de negócio e os requisitos estão na pasta [`docs/`](docs/).

## Tecnologias

- Java 21
- Spring Boot 4.2
- Spring Web MVC, Spring Data JPA, Spring Security e Bean Validation
- PostgreSQL (Supabase)
- Flyway (migrations do banco)
- Lombok
- Maven (via Maven Wrapper, não precisa instalar)

## Pré-requisitos

- [JDK 21](https://adoptium.net/) instalado
- Git
- Uma IDE Java (STS, VS Code ou IntelliJ)

## Como rodar o projeto

**1. Clone o repositório**

```bash
git clone https://github.com/mateus-ely/apoiaela-backend.git
cd apoiaela-backend
```

**2. Configure as variáveis de ambiente**

Copie o arquivo `.env.example` e renomeie a cópia para `.env`, na raiz do projeto:

```bash
# Windows (PowerShell)
Copy-Item .env.example .env

# Linux / macOS
cp .env.example .env
```

Preencha o `.env` com os dados do banco. Peça a senha no grupo, ela **não** fica no GitHub:

```properties
DB_URL=jdbc:postgresql://banco-aqui
DB_USERNAME=usario-aqui
DB_PASSWORD=replace-with-your-database-password
JWT_SECRET=coloque-uma-jwt-aleatoria
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

No painel do Supabase, clique em **Connect** para ver os dados de conexão. Use a **Direct connection** ou, se a sua rede não tiver IPv6, o **Session pooler**. A URL do `.env` precisa começar com `jdbc:postgresql://`.

> ⚠️ Nunca faça commit do arquivo `.env`. Ele já está no `.gitignore`.

`JWT_SECRET` fica fora do código e é carregado como `app.jwt.secret`. O fluxo de autenticação atualmente documentado pela API continua usando sessão HTTP e CSRF.

**3. Rode a aplicação**

```bash
# Windows
.\mvnw spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Quando aparecer `Started ApoiaelaBackendApplication` no console, está funcionando.

## Provisionamento de ADMIN

O cadastro público não cria contas ADMIN. Para provisionar a conta inicial, configure `ADMIN_BOOTSTRAP_ENABLED=true`, `ADMIN_BOOTSTRAP_NAME`, `ADMIN_BOOTSTRAP_EMAIL` e `ADMIN_BOOTSTRAP_PASSWORD` no ambiente do servidor ou no `.env` local, então inicie a aplicação. Use uma senha forte e exclusiva. Uma conta nova será criada com a senha armazenada com hash. Para promover uma conta existente, o e-mail deve corresponder e a senha configurada deve ser a senha atual dessa conta. Desative o bootstrap (`ADMIN_BOOTSTRAP_ENABLED=false`) após o provisionamento. O processo é idempotente para uma conta que já seja ADMIN e não registra senhas nos logs.

Não configure esses valores em arquivos versionados nem os envie ao frontend.

## API

As rotas públicas não exigem login. Para as rotas privadas, use sessão HTTP. Como a API mantém a proteção CSRF, o cliente deve chamar `GET /api/auth/csrf` e enviar o token retornado no cabeçalho indicado no campo `headerName` (atualmente `X-CSRF-TOKEN`) nas requisições `POST`, `PUT` e `DELETE`. No navegador, envie também os cookies (`credentials: "include"`).

| Rota | Acesso | Uso |
|---|---|---|
| `POST /api/accounts` | Público | Cadastra profissional, ONG ou empresa. O perfil ADMIN é atribuído pela equipe. |
| `POST /api/auth/login` | Público | Autentica e inicia a sessão. |
| `POST /api/auth/logout` | Conta autenticada | Encerra e invalida a sessão. |
| `GET /api/accounts/me` | Conta autenticada | Retorna o perfil da sessão atual. |
| `GET /api/support?category=&city=` | Público | Lista programas gratuitos e canais oficiais ativos. |
| `GET /api/support/{id}` | Público | Retorna os detalhes de um apoio ativo. |
| `POST /api/support`, `PUT /api/support/{id}`, `DELETE /api/support/{id}` | ADMIN | Mantém ou inativa apoios gratuitos. |
| `GET /api/offers?type=&category=&city=` | Público | Lista apenas serviços e vagas aprovados, ativos e visíveis. |
| `GET /api/offers/{id}` | Público | Retorna os detalhes de uma oferta publicada. |
| `GET /api/offers/services/{id}` | Público | Retorna os detalhes de um serviço publicado; outros tipos ou serviços indisponíveis retornam 404. |
| `GET /api/offers/jobs/{id}` | Público | Retorna os detalhes de uma vaga publicada; outros tipos ou vagas indisponíveis retornam 404. |
| `POST /api/offers` | Profissional, ONG ou empresa | Envia um serviço ou vaga para revisão. |
| `GET /api/offers/mine` | Ofertante autenticado | Consulta status e motivo de correção das próprias ofertas. |
| `PUT /api/offers/{id}`, `DELETE /api/offers/{id}` | Titular da oferta | Envia uma edição para revisão ou inativa a oferta. |
| `GET /api/admin/reviews/pending` | ADMIN | Consulta a fila de versões pendentes. |
| `POST /api/admin/reviews/{versionId}` | ADMIN | Aprova a versão ou a devolve com motivo para correção. |

`SERVICE` (serviços de profissionais e ONGs) e `SUPPORT` (apoio gratuito e canais oficiais) são mantidos em módulos e rotas separados. Empresas podem enviar `JOB`; contas ADMIN não podem ser criadas pelo cadastro público.

**4. Rode os testes**

```bash
# Windows
.\mvnw test

# Linux / macOS
./mvnw test
```

Os testes usam um banco H2 em memória, então não precisam do `.env` nem do Supabase.

## Banco de dados e migrations

As tabelas são criadas pelo **Flyway**, a partir dos arquivos em `src/main/resources/db/migration`. Ao rodar a aplicação, o Flyway aplica automaticamente as migrations que ainda não rodaram no banco.

- **Não crie nem altere tabelas pelo painel do Supabase.** Toda mudança no banco deve virar um arquivo de migration.
- Para uma mudança nova, crie o próximo arquivo da sequência (atualmente `V4__descricao_da_mudanca.sql`) e assim por diante.
- **Nunca edite uma migration que já foi aplicada.** Crie uma nova.
- O Hibernate está com `ddl-auto=validate`: ele só confere se as entidades batem com as tabelas. Se você mudar uma entidade, crie a migration correspondente, senão a aplicação não sobe.
- As tabelas têm **RLS (Row Level Security)** ativado para bloquear a API pública do Supabase. O back-end acessa normalmente.
- A tabela `flyway_schema_history` é criada pelo próprio Flyway. Em um banco novo, ative o RLS nela pelo SQL Editor do Supabase, depois da primeira execução e com a aplicação parada:

```sql
ALTER TABLE flyway_schema_history ENABLE ROW LEVEL SECURITY;
```

## Estrutura do projeto

O código é organizado **por funcionalidade**: cada pasta reúne a entidade, o repository, o service, o controller e os DTOs de uma parte do sistema.

```
src/main/java/br/com/apoiaela/
├── ApoiaelaBackendApplication.java   # classe principal
├── config/        # configurações gerais (segurança, CORS)
├── shared/        # enums compartilhados entre funcionalidades
├── accounts/      # contas de ofertantes e administradores
├── offers/        # serviços e vagas
├── support/       # apoio gratuito (programas e canais oficiais)
└── moderation/    # revisão e aprovação de ofertas

src/main/resources/
├── application.properties
├── application-test.properties   # configuração dos testes (H2)
└── db/migration/                 # migrations do Flyway
```

## Combinados do grupo

- **Nomes de pastas, classes e mensagens de commit em inglês.**
- **O banco é compartilhado.** Mudanças no banco só por migration, e avise no grupo antes de subir uma nova.
- O front-end liberado no CORS por padrão é o `http://localhost:5173`. Se o de vocês rodar em outra porta, ajuste em `config/CorsConfig.java`.
