# Instruções do projeto Segunda Chance

## Fluxo de trabalho

- Leia `PLANEJAMENTO_TEMPORARIO.md` e os arquivos da área afetada antes de editar. Trabalhe em uma etapa por vez.
- Aguarde autorização explícita para iniciar a primeira etapa. Só inicie a seguinte depois de concluir a anterior e receber outra autorização explícita.
- Depois de cada implementação, explique de forma concisa na conversa o que mudou, como foi verificado e o que ficou pendente. Marque no checklist apenas os itens concluídos.
- Se surgir dúvida de escopo, conflito de contrato ou bloqueio que exija decisão, informe o problema e aguarde orientação antes de seguir na parte afetada.

## Implementação

- Faça a menor alteração que atende ao critério de aceite. Preserve os fluxos existentes e as mudanças da dupla.
- Procure primeiro os padrões do módulo. Reutilize componentes, estilos, serviços, modelos, autenticação e tratamento de erros quando servirem ao caso. Use tipos explícitos nas fronteiras com a API.
- Evite refatorações amplas, dependências novas, abstrações especulativas, reescritas visuais e funcionalidades além do MVP.
- Confirme endpoints, DTOs, permissões e estados antes de integrar. Teste e garanta que o fluxo integrado use a API.
- Mantenha credenciais e configuração de infraestrutura com a dupla. Mudanças em Oracle, SQL/JDBC, segurança, regras de pedidos e integração de pagamentos precisam de alinhamento prévio.

## Validação e Git

- Rode as verificações existentes da área alterada e teste o fluxo do usuário e as falhas relevantes. Acrescente testes apenas quando forem necessários para cobrir um risco específico ou forem solicitados. Informe qualquer verificação que ficou inviável.
- Mantenha as alterações como arquivos locais. Use Git apenas para consulta. Não execute `git add`, commits, criação ou troca de branches, tags, pushes ou abertura de PRs sem autorização.
