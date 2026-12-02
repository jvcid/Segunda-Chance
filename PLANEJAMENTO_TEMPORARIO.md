# Segunda Chance — planejamento temporário do MVP

Base: tarefas 1 a 5 da seção 7 do PDF `Segunda_Chance_Relatorio_e_Divisao_de_Tarefas.pdf` e revisão do código local em 01/12/2026 (`852f49b`).

O objetivo é demonstrar um vendedor publicando um produto, o comprador encontrando o anúncio e fazendo uma compra de teste, e o pedido exibindo o estado confirmado pela API.

## Como usar o checklist

- Começar a etapa 1 somente com autorização explícita. A partir da etapa 2, começar somente após concluir a etapa anterior e receber nova autorização.
- Marcar os itens conforme forem validados. Ao fechar a etapa, resumir na conversa o que mudou, o que foi testado e qualquer pendência ou limitação. Aguardar autorização antes de seguir.
- Usar as decisões deste checklist como escopo do MVP. Se a API entregue divergir, adaptar o serviço Angular ao contrato real quando ele atender ao mesmo requisito. Levar para decisão apenas divergências que mudem o escopo ou impeçam o aceite.
- A dupla conduz Oracle, SQL/JDBC, regras e persistência de pedidos, Checkout Pro, Webhook e segurança do backend. O ajudante cuida das interfaces Angular. Os dois validam a integração final. As etapas de catálogo podem usar a API e o banco local existentes enquanto o Oracle estiver pendente.
- Os endpoints de pedidos e checkout abaixo definem o contrato de referência para as interfaces. A implementação desses endpoints ainda é uma dependência do backend.

## Etapa 1 — Integrar o Seller à API

**GPT-6.2 Sol · esforço médio**

O login, a consulta da identidade e a ativação do perfil de vendedor já chamam a API. O cadastro e a edição de produtos ainda usam `localStorage`, inclusive após login real. A API já oferece `GET /api/anuncios/me`, `POST /api/anuncios`, `PUT /api/anuncios/{id}` e `GET /api/categories`.

- [x] Reaproveitar o login e a tela de produtos do Seller. No modo com login real, listar os próprios anúncios, cadastrar e editar pela API. O formulário envia título, descrição, preço, ID da categoria escolhida e o tipo fixo `VENDA`. O backend já cria o anúncio como `DISPONIVEL`, então salvar um novo produto já o publica.
- [x] Manter SKU, estoque, tipo físico/software, rascunho e pausa no modo demonstrativo existente. O catálogo do modo com login real vem da API, inclusive ao abrir uma nova sessão.
- [x] Validar que um vendedor cadastra, consulta e edita um produto persistido e que outro vendedor não consegue alterá-lo. Conferir a mensagem de erro em caso de falha da API.

Etapa 1 validada manualmente no navegador com a API local e H2 em memória. A verificação da API confirmou publicação, edição, consulta após novo login e rejeição da edição por outro vendedor. O tratamento de falha no formulário foi verificado com HTTP simulado. Os 16 testes do Seller passaram e o build do Angular concluiu.

## Etapa 2 — Validar o catálogo da vitrine

**GPT-6.2 Sol · esforço baixo**

A vitrine já consome anúncios e categorias da API, filtra produtos `VENDA` com status `DISPONIVEL` e exibe carregamento, erro e lista vazia. Falta comprovar o fluxo com o Seller integrado.

- [x] Usar a mesma API local para Seller e vitrine. Cadastrar e editar pelo Seller e verificar o anúncio na listagem, nos detalhes e no filtro de categoria da vitrine.
- [x] Conferir carregamento, erro e lista vazia no fluxo existente. Corrigir somente divergências que impeçam o aceite, como endereço da API, filtros ou mapeamento.

Etapa 2 validada no navegador com Seller e vitrine usando a mesma API local e H2 em memória. A publicação e a edição apareceram na listagem, no detalhe e nos filtros de categoria. Foram verificados o catálogo vazio, o carregamento e a recuperação após falhas simuladas de anúncios e categorias. O botão de tentar novamente no detalhe passou a consultar o ID da rota.

## Etapa 3 — Preparar a interface de checkout

**GPT-6.2 Sol · esforço médio**

O detalhe do anúncio oferece envio de interesse e compra para produtos disponíveis. A interface de compra usa o contrato de referência enquanto o endpoint de checkout está pendente.

- [x] Adicionar **Comprar** ao detalhe de um anúncio disponível. Reutilizar o login da vitrine e voltar ao produto após autenticar. Cada compra começa com um único anúncio e uma unidade. O backend identifica o comprador pela sessão, consulta o preço e cria o pedido.
- [x] Usar como referência de contrato `POST /api/pedidos/checkout` com `{ anuncioId }` e resposta `{ pedidoId, checkoutUrl }`. Desabilitar o botão enquanto a solicitação estiver em andamento, exibir falhas e redirecionar pela URL devolvida pela API. As credenciais do Checkout Pro ficam no backend.
- [x] Validar login, envio, erro e redirecionamento. Enquanto a API estiver pendente, usar resposta simulada isolada para validar o comportamento da interface e registrar essa condição. Validar o Checkout Pro com pagamento de teste na etapa 5.

Etapa 3 validada no navegador com catálogo e login da API local em H2. As respostas do checkout foram simuladas durante o teste. Foram verificados o retorno ao anúncio após o login, o envio de um único POST autenticado durante o clique duplo, as falhas de checkout, a nova autenticação após HTTP 401 e o redirecionamento pela URL retornada. O build da vitrine passou. A integração com o endpoint real e o pagamento de teste ficam para a etapa 5.

## Etapa 4 — Implementar a área de pedidos do comprador

**GPT-6.2 Sol · esforço médio**

O comprador tem a área de interesses em `/requests/sent` e acompanha as compras em **Meus pedidos**.

- [x] Criar a área autenticada **Meus pedidos** na vitrine. Consultar `GET /api/pedidos/me` para listar os próprios pedidos e `GET /api/pedidos/{id}` para exibir ID, produto, total e estado. Tratar carregamento, lista vazia e erro.
- [x] Preparar `/pedidos/:id` para receber o retorno do checkout. Consultar a API ao abrir a página, exibir o estado retornado e oferecer atualização manual enquanto o pagamento estiver pendente.
- [x] Exibir os pedidos dos anúncios do vendedor na tela **Vendas** do Seller com login real, em uma lista somente leitura com produto, total e estado. Usar como referência `GET /api/pedidos/vendas`. As ações que simulam vendas ficam no modo demonstrativo.
- [x] Confirmar que o backend configura `/pedidos/:id` como destino de retorno do checkout, com o ID do pedido criado.
- [x] Validar com a API de pedidos que comprador e vendedor consultam os registros permitidos e que o status exibido corresponde ao persistido.

As interfaces foram verificadas no navegador com respostas HTTP simuladas. O contrato provisório usa `{ id, anuncioTitulo, total, status }`, com total em reais e os estados `PENDENTE`, `PAGO`, `RECUSADO` e `CANCELADO`. Foram conferidos o login com retorno ao pedido, carregamento, lista vazia, falhas, tentativa novamente, atualização manual e separação entre a lista do Seller com login real e a simulação demonstrativa. Os dois builds e os 16 testes do Seller passaram. A vitrine não tem alvo de teste configurado no Angular.

Etapa 4 concluída. O usuário confirmou a validação com a API real de pedidos, incluindo o retorno do checkout ao pedido criado, as permissões de comprador e vendedor e a exibição do status persistido.

## Etapa 5 — Validar o fluxo e preparar a demonstração

**GPT-6.2 Sol · esforço baixo**

O [roteiro da demonstração](ROTEIRO_DEMONSTRACAO.md) reúne a preparação do ambiente, a compra de teste e as evidências esperadas.

- [x] Preparar um roteiro reproduzível com a execução das aplicações, uma conta de vendedor, uma conta de comprador, uma categoria existente e um produto de teste cadastrado durante o roteiro.
- [ ] Rodar as verificações existentes e testar formulários, navegação e falhas relevantes. No ambiente final, demonstrar com Oracle, API de pedidos e Mercado Pago em modo de teste a publicação do produto, a consulta na vitrine, o checkout e o status final em **Meus pedidos** e **Vendas**.
- [ ] Registrar evidências da publicação persistida e do pagamento refletido nas duas interfaces. Na validação conjunta do backend, verificar que uma notificação repetida mantém o mesmo pedido e o estado correto.

Ensaio local registrado em 01/12/2026. O anúncio de teste `#1`, **Livro de teste MVP**, permaneceu disponível por R$ 19,90 na API com H2, no Seller após novo login e no detalhe da vitrine. O teste de navegador conferiu o cadastro com confirmação de senha inválida, preço inválido, filtro de categoria, retorno do login e erro de checkout no backend local. Os cenários de pedidos e vendas foram reexecutados com respostas HTTP simuladas, incluindo falha, nova tentativa e atualização do status.

Os dois builds Angular e os 16 testes do Seller passaram. A vitrine não possui alvo de testes Angular. A suíte Maven ficou bloqueada pela dependência incompleta do Surefire no cache e pela indisponibilidade do Maven Central nesta sessão. Para concluir, falta executar o roteiro na homologação com Oracle e Mercado Pago, capturar a publicação e o pagamento nas duas interfaces e conferir a reentrega da notificação com a dupla.

## Limite da revisão inicial

Sete testes existentes de regras do Seller passaram. A revisão das integrações foi feita pelo código, sem executar as duas aplicações e a API juntas. A configuração local do backend usa MySQL e o README documenta TiDB no deploy. A entrega do Oracle continua com a dupla.
