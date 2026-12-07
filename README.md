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
DB_URL=
DB_USERNAME=
DB_PASSWORD=
```

No painel do Supabase, clique em **Connect** para ver os dados de conexão. Use a **Direct connection** ou, se a sua rede não tiver IPv6, o **Session pooler**. A URL do `.env` precisa começar com `jdbc:postgresql://`.

> ⚠️ Nunca faça commit do arquivo `.env`. Ele já está no `.gitignore`.

**3. Rode a aplicação**

```bash
# Windows
.\mvnw spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Quando aparecer `Started ApoiaelaBackendApplication` no console, está funcionando.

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
- Para uma mudança nova, crie o próximo arquivo da sequência: `V3__descricao_da_mudanca.sql`, `V4__...` e assim por diante.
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