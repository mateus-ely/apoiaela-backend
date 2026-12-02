# apoiaEla — Back-end

API da plataforma **apoiaEla**, feita com Spring Boot. Ela atende duas áreas públicas, **Apoio gratuito** e **Serviços e vagas**, além da área de ofertantes e da revisão feita pelos administradores.

As regras de negócio e os requisitos estão na pasta [`docs/`](docs/).

## Tecnologias

- Java 21
- Spring Boot 4.2
- Spring Web MVC, Spring Data JPA, Spring Security e Bean Validation
- PostgreSQL (Supabase)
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

> ⚠️ Nunca faça commit do arquivo `.env`. Ele já está no `.gitignore`.

**3. Rode a aplicação**

```bash
# Windows
.\mvnw spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Quando aparecer `Started ApoiaelaBackendApplication` no console, está funcionando.

## Estrutura do projeto

O código é organizado **por funcionalidade**: cada pasta reúne a entidade, o repository, o service, o controller e os DTOs de uma parte do sistema.

```
src/main/java/br/com/apoiaela/
├── ApoiaelaBackendApplication.java   # classe principal
├── config/        # configurações gerais (segurança, CORS)
├── accounts/      # contas de ofertantes e administradores
├── offers/        # serviços e vagas
├── support/       # apoio gratuito (programas e canais oficiais)
└── moderation/    # revisão e aprovação de ofertas
```

## Combinados do grupo

- **Nomes de pastas, classes e mensagens de commit em inglês.**
- **O banco é compartilhado.** Como o projeto usa `ddl-auto=update`, qualquer mudança numa entidade altera as tabelas para todos. Avise no grupo antes de mexer em entidades.
- O front-end liberado no CORS por padrão é o `http://localhost:5173`. Se o de vocês rodar em outra porta, ajuste em `config/CorsConfig.java`.

## Executar com Docker

O Docker Compose inicia somente o backend. O banco permanece no Supabase; configure as variáveis de conexão no arquivo `.env` local, sem versionar credenciais:

```properties
DB_URL=jdbc:postgresql://<host-do-supabase>:5432/postgres?sslmode=require
DB_USERNAME=<usuario-do-banco>
DB_PASSWORD=<senha-do-banco>
```

Use o host, a porta e o usuário fornecidos pelas configurações de conexão do Supabase. Em seguida, construa a imagem e inicie a API:

```bash
docker compose up --build
```

A API ficará disponível em `http://localhost:8080`. Para encerrar, pressione `Ctrl+C` e execute `docker compose down`.
