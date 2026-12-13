# ApoiaEla — Requisitos funcionais e não funcionais do MVP

O MVP permite consultar programas gratuitos e canais oficiais sem login. Para receber atendimento voluntário de Psicologia ou Jurídico pelo ApoiaEla, a usuária cria uma conta, envia uma solicitação e acompanha o aceite de um voluntário aprovado.

As referências RN correspondem ao documento [Regras de negócio do MVP](regras_de_negocio_mvp.md).

## Requisitos funcionais

### Apoio gratuito

| ID | Requisito | Critério de aceite | Regras |
|---|---|---|---|
| RF01 | Consultar Apoio gratuito sem login. | A visitante consegue listar e abrir programas institucionais e canais oficiais ativos sem criar conta. | RN01, RN05 |
| RF02 | Filtrar apoios por tipo e cidade. | A busca aplica os filtros informados e mantém os canais oficiais nacionais entre os resultados compatíveis quando há filtro de cidade. | RN07 |
| RF03 | Exibir as condições de acesso ao apoio. | O detalhe mostra instituição, tipo de apoio, região, critérios, orientações e contato ou link oficial, quando cadastrado. | RN05 |
| RF04 | Administrar programas e canais oficiais. | O ADMIN pode cadastrar, editar e inativar itens. Um item inativo sai da lista pública e fica indisponível pelo link direto. Outros perfis ficam sem acesso à gestão. | RN06 |
| RF05 | Iniciar uma solicitação com **Demonstrar interesse**. | A visitante escolhe Psicologia ou Jurídico. Se precisar entrar ou se cadastrar, a área escolhida é preservada e o formulário correspondente abre após a autenticação. | RN08 |

### Contas e aprovação de voluntários

| ID | Requisito | Critério de aceite | Regras |
|---|---|---|---|
| RF09 | Permitir cadastro de usuárias, login e logout. | A usuária consegue criar conta, entrar e sair. A sessão encerrada perde acesso às solicitações privadas. O cadastro público fica limitado aos perfis permitidos e a equipe atribui o perfil de ADMIN. | RN01, RN02 |
| RF13 | Cadastrar voluntários de Psicologia ou Jurídico. | O voluntário informa a área e os dados profissionais solicitados. O cadastro começa **Pendente**. | RN02, RN03 |
| RF14 | Permitir que o voluntário consulte a situação do próprio cadastro. | Ao entrar, o voluntário vê se está **Pendente**, **Aprovado** ou **Rejeitado**. A fila fica disponível somente para quem está aprovado. | RN03, RN04 |
| RF15 | Permitir que o ADMIN analise cadastros de voluntários. | O ADMIN consegue listar cadastros pendentes, consultar os dados enviados e aprovar ou rejeitar. Os demais perfis ficam sem acesso a essas operações. A aprovação libera somente a fila da área aprovada. | RN03, RN04, RN19 |

### Solicitações, filas e aceite

| ID | Requisito | Critério de aceite | Regras |
|---|---|---|---|
| RF16 | Enviar uma solicitação de atendimento. | A usuária autenticada preenche e envia o formulário. A solicitação fica vinculada a ela e à área escolhida, com status **Aguardando aceite**. | RN01, RN08, RN18 |
| RF17 | Acompanhar solicitações em **Minhas solicitações**. | A usuária consulta o status das próprias demandas. O acesso à solicitação de outra pessoa é negado, inclusive por link direto ou chamada à API. | RN18, RN21, RN22 |
| RF18 | Exibir a fila correspondente à área do voluntário. | O voluntário aprovado vê solicitações disponíveis da sua área. Perfis pendentes, rejeitados ou aprovados na outra área ficam sem acesso àquela fila. Antes do aceite, a tela e a API mostram apenas os dados necessários para avaliar a demanda. | RN03, RN19, RN22 |
| RF19 | Permitir o aceite de uma solicitação disponível. | Um voluntário aprovado da área pode assumir a solicitação. Mesmo em tentativas simultâneas, somente um aceite é registrado. O status muda para **Aceita** e a demanda sai da fila de disponíveis. | RN19, RN20 |
| RF20 | Exibir à titular quem aceitou a solicitação. | Antes do aceite, a usuária acompanha o status. Depois do aceite, somente a titular consegue identificar o voluntário responsável na área autenticada. Os dados da solicitação e do voluntário responsável ficam fora das respostas públicas. | RN21, RN22 |

O **RF07**, relativo ao detalhe público de serviços de profissionais e ONGs, foi descontinuado.

### Vagas de emprego — aplicação condicionada ao escopo

Estes requisitos se aplicam somente se o time mantiver vagas no MVP. A publicação de vagas segue um fluxo próprio.

| ID | Requisito | Critério de aceite | Regras |
|---|---|---|---|
| RF06 | Listar vagas públicas e filtrar por categoria e cidade. | A visitante consulta vagas aprovadas e visíveis, aplica ou limpa filtros e consegue abrir os resultados. | RN11, RN13, RN17 |
| RF08 | Exibir detalhes da vaga e seu canal de candidatura. | O detalhe mostra cargo, empresa, descrição, localização ou indicação de trabalho remoto, requisitos e link ou e-mail de candidatura. | RN10, RN12 |
| RF10 | Permitir que empresas enviem vagas para revisão. | A empresa autenticada envia os dados obrigatórios. A vaga começa **Pendente** e fica indisponível publicamente até a aprovação. | RN10, RN13, RN23 |
| RF11 | Permitir que empresas acompanhem, editem e inativem as próprias vagas. | A titular consulta o status, edita ou inativa a vaga. Ao editar, escolhe manter a versão aprovada pública ou suspender a exibição durante a revisão. A inativação afeta a listagem e o link direto. | RN14, RN17, RN23 |
| RF12 | Permitir que o ADMIN revise vagas novas e edições. | O ADMIN aprova ou devolve para correção com motivo consultável pela titular. Após aprovação de uma edição, a nova versão substitui a anterior. Uma vaga devolvida retorna como **Pendente** quando reenviada. | RN13, RN15, RN16, RN23 |
| RF21 | Permitir o cadastro e login de empresas. | A empresa cria sua conta e se autentica para acessar a área de envio e acompanhamento de vagas. | RN02, RN10, RN23 |

## Requisitos não funcionais

| ID | Requisito | Como verificar |
|---|---|---|
| RNF01 | **Segurança da autenticação.** Usar HTTPS no ambiente publicado, armazenar senhas com hash e invalidar a sessão após o logout. | Conferir o HTTPS, verificar que as senhas são armazenadas como hash e repetir uma chamada privada após o logout. |
| RNF02 | **Controle de acesso.** A API deve verificar perfil, titularidade, aprovação e área de atuação conforme a operação. | Tentar consultar a solicitação de outra usuária, acessar uma fila com voluntário pendente ou aprovado em outra área e aprovar um cadastro sem perfil ADMIN. As chamadas devem ser negadas. |
| RNF03 | **Privacidade.** As respostas públicas devem se limitar aos dados institucionais e contatos destinados à divulgação. Respostas privadas devem expor apenas os dados necessários ao perfil e à etapa do atendimento. | Conferir que a API pública não retorna contas, solicitações ou dados de voluntários. Em **Minhas solicitações**, verificar que a titular só recebe a identificação do voluntário depois do aceite. |
| RNF04 | **Usabilidade e acessibilidade.** As jornadas principais devem funcionar em celular e computador, com controles rotulados e foco visível no teclado. | Percorrer consulta de Apoio gratuito, cadastro, solicitação, acompanhamento, fila e análise administrativa em telas móvel e desktop. Verificar rótulos e navegação por teclado. |
| RNF05 | **Consistência de visibilidade e aceite.** A lista e o detalhe devem aplicar os mesmos critérios de visibilidade. O aceite deve manter a solicitação vinculada a um único voluntário. | Confirmar que um apoio inativo desaparece da lista e do detalhe. Tentar dois aceites simultâneos e verificar que somente um é registrado. Se vagas estiverem no escopo, testar também a visibilidade de vagas pendentes e inativas. |
| RNF06 | **Execução reproduzível.** Os repositórios devem documentar instalação, Docker e variáveis de ambiente. Credenciais devem ficar fora do Git. | Subir a aplicação a partir de clones limpos seguindo a documentação e verificar que os arquivos de exemplo usam apenas valores fictícios. |

**Condição da entrega inicial:** a demonstração usa dados fictícios. Confirmação de e-mail e recuperação de senha ficam para depois do MVP.

## Pontos a definir pelo time

- Campos do formulário de solicitação e dados profissionais necessários no cadastro do voluntário.
- Dados do voluntário exibidos à titular após o aceite.
- Exibição do motivo de rejeição do cadastro ao voluntário.
- Comportamento em caso de cancelamento ou demora no aceite.
- Permanência de vagas no MVP e ponto de entrada para essa jornada.
