# ApoiaEla — Regras de negócio do MVP

O ApoiaEla oferece acesso público a programas gratuitos e canais oficiais de apoio. O atendimento psicológico e jurídico voluntário ocorre por solicitação autenticada, em filas separadas por área. A identidade do voluntário responsável é exibida à titular após o aceite.

## Acesso, perfis e aprovação de voluntários

| ID | Regra |
|---|---|
| RN01 | A visitante pode consultar programas gratuitos e canais oficiais sem criar conta. Para solicitar atendimento psicológico ou jurídico pelo ApoiaEla, a usuária precisa criar uma conta e estar autenticada. |
| RN02 | A plataforma permite o cadastro de usuárias e de voluntários de Psicologia e Jurídico. No cadastro, o voluntário informa sua área e os dados profissionais necessários para análise. O perfil de administrador é atribuído pela equipe fora do cadastro público. |
| RN03 | O cadastro do voluntário começa **Pendente**. Somente após aprovação pelo administrador o voluntário pode acessar e aceitar solicitações da fila correspondente à sua área aprovada. |
| RN04 | Somente o administrador pode aprovar ou rejeitar o cadastro de um voluntário. O voluntário pode consultar o resultado da sua própria análise. Cadastros pendentes ou rejeitados ficam sem acesso às filas de atendimento. |

## Apoio gratuito

| ID | Regra |
|---|---|
| RN05 | A área pública reúne programas gratuitos institucionais e canais oficiais, com instituição responsável, região atendida, critérios de participação e orientações de acesso. O atendimento voluntário oferecido pelo ApoiaEla é solicitado pelo fluxo **Demonstrar interesse**. |
| RN06 | Somente o administrador pode cadastrar, atualizar ou inativar itens de Apoio gratuito. Itens inativos ficam indisponíveis na área pública. |
| RN07 | A busca usa tipo de apoio e cidade. Um filtro de cidade mantém visíveis os canais oficiais de abrangência nacional. |
| RN08 | Ao clicar em **Demonstrar interesse** em apoio psicológico ou jurídico, a visitante é direcionada ao cadastro ou login, quando necessário. Após entrar, ela segue para o formulário da área que escolheu. |

A **RN09**, que definia a oferta pública de serviços de profissionais e ONGs, foi descontinuada com a adoção das filas de atendimento.

## Solicitações, filas e privacidade

| ID | Regra |
|---|---|
| RN18 | **Envio da solicitação.** Ao enviar o formulário, a usuária cria uma solicitação na área escolhida, **Psicologia** ou **Jurídico**, com status **Aguardando aceite**. Ela pode consultar o status das próprias solicitações. |
| RN19 | **Filas por área.** Solicitações de Psicologia ficam disponíveis para voluntários aprovados em Psicologia. Solicitações de Jurídico ficam disponíveis para voluntários aprovados em Jurídico. |
| RN20 | **Aceite da demanda.** Um voluntário aprovado pode aceitar uma solicitação ainda disponível na sua fila. Cada solicitação pode ser assumida por apenas um voluntário. Após o aceite, ela muda para **Aceita** e sai da fila de demandas disponíveis. |
| RN21 | **Identificação após o aceite.** Enquanto a solicitação estiver aguardando, a usuária acompanha o status. Após o aceite, apenas a usuária titular visualiza quem assumiu a solicitação. |
| RN22 | **Privacidade na fila.** Antes do aceite, o voluntário visualiza apenas as informações necessárias para avaliar a demanda. Os dados da solicitação e do voluntário responsável ficam fora das páginas públicas. |

## Vagas de emprego — aplicação condicionada ao escopo

Estas regras se aplicam somente se o time mantiver vagas de emprego no MVP. As vagas seguem um fluxo próprio de publicação e candidatura.

| ID | Regra |
|---|---|
| RN10 | Somente empresas podem enviar vagas. Cada vaga deve informar cargo, empresa, descrição, cidade e UF ou indicação de trabalho remoto, requisitos e um canal externo de candidatura por link ou e-mail. |
| RN11 | A listagem pública de vagas oferece filtros por categoria e cidade. Os detalhes exibem o canal de candidatura autorizado pela empresa. |
| RN12 | A candidatura à vaga acontece pelo canal externo informado. |
| RN13 | Toda nova vaga vai para revisão como **Pendente**. Ela só aparece na listagem de vagas após a aprovação de um administrador. |
| RN14 | Ao enviar a edição de uma vaga publicada, a empresa titular escolhe entre manter a versão aprovada disponível durante a revisão ou suspender a exibição da vaga. A versão editada só fica pública após aprovação. |
| RN15 | Ao aprovar a edição, o administrador libera a versão revisada para substituir a anterior, inclusive se a empresa tiver suspendido a exibição durante a análise. |
| RN16 | Ao devolver uma vaga ou edição para correção, o administrador registra um motivo que o titular pode consultar. A versão devolvida fica indisponível ao público. Depois de corrigir e reenviar, o conteúdo volta para a fila de revisão como **Pendente**. |
| RN17 | Quando o titular inativa uma vaga, ela sai da listagem de vagas e o detalhe público fica indisponível. A listagem e o acesso por link direto seguem as mesmas regras de visibilidade. |
| RN23 | A empresa autenticada só pode acompanhar, editar ou inativar as próprias vagas. Somente o administrador pode aprovar ou devolver novas vagas e edições para correção. |

## Cenários para homologação

| Cenário | Resultado esperado |
|---|---|
| Visitante filtra Apoio gratuito por cidade. | Programas compatíveis e canais oficiais nacionais aparecem na busca. |
| Visitante demonstra interesse em apoio jurídico. | Após cadastro ou login, ela segue para o formulário de apoio jurídico. |
| Usuária envia uma solicitação psicológica. | A solicitação fica **Aguardando aceite** na fila de Psicologia. A titular acompanha o status. |
| Um voluntário pendente, rejeitado ou aprovado para outra área tenta acessar a solicitação. | O acesso à fila ou à solicitação daquela área é negado. |
| Dois voluntários aprovados tentam assumir a mesma solicitação. | Apenas um aceite é registrado. A solicitação passa para **Aceita** e sai da fila. |
| A titular consulta a solicitação após o aceite. | Ela visualiza quem assumiu a demanda. Outras usuárias ficam sem acesso à solicitação. |
| Administrador inativa um programa gratuito. | O programa sai da listagem e o detalhe fica indisponível. |

## Pontos a definir pelo time

- Quais dados profissionais ficam visíveis à usuária após o aceite.
- Se o motivo da rejeição do cadastro será exibido ao voluntário.
- Como tratar cancelamento e demora no aceite.
- Se as vagas de emprego permanecem no MVP e, em caso positivo, onde serão apresentadas.
