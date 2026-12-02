# Demonstração do MVP — Segunda Chance

## Preparar o ambiente

- Use a vitrine, o Seller e a API da mesma homologação. A dupla deve confirmar que a API usa Oracle, que os endpoints de pedidos estão disponíveis e que o Checkout Pro e o Webhook estão configurados para teste.
- Separe duas sessões de navegador. Na vitrine, use **Criar conta** para cadastrar duas contas de teste do Segunda Chance, ou reutilize contas de teste já cadastradas no mesmo ambiente. Na sessão do vendedor, entre pelo botão **Entrar no Seller** e ative a loja se solicitado. Na outra sessão, use a conta de comprador.
- Escolha uma categoria já disponível no Seller, como **Livros**, e use o mesmo filtro na vitrine. Cadastre o produto durante a demonstração. Use o título `Livro de teste MVP - <data e hora>`, a descrição `Livro em bom estado para validar o fluxo integrado.` e o preço de `R$ 19,90`.

Se as interfaces forem executadas localmente, abra dois terminais na raiz do projeto. Rode `npm ci` uma vez em cada aplicação e mantenha `npm start` ativo durante o roteiro.

| Aplicação | Pasta | Endereço de desenvolvimento |
|---|---|---|
| Vitrine | `frontend` | `http://localhost:4200` |
| Seller | `seller` | `http://localhost:4201` |

As duas configurações de desenvolvimento apontam para `http://localhost:8080`. Use a API preparada pela dupla para a homologação e confirme no navegador que catálogo, checkout e pedidos consultam a mesma API. Na execução publicada, use os endereços da homologação informados pela dupla.

## Demonstrar uma compra de teste

| Passo | Ação | Resultado e evidência |
|---|---|---|
| 1. Publicar e recarregar | No Seller, abra **Produtos**, clique em **Cadastrar produto**, preencha os dados e clique em **Publicar produto**. Saia e entre novamente. | O produto continua listado após novo login. Capture a linha com título e preço. |
| 2. Encontrar na vitrine | Em **Explorar produtos**, escolha a categoria usada e abra o anúncio. | Mostre o mesmo produto e preço. Registre o ID na URL `/ads/:id`. |
| 3. Comprar | Na sessão do comprador, clique em **Comprar**. Se estiver desconectado, entre com a conta de comprador e confira o retorno ao anúncio. Abra o Checkout Pro e faça um pagamento aprovado com os dados de teste do Mercado Pago. | O checkout apresenta o produto e o valor. Após o pagamento, o retorno abre `/pedidos/:id`. Registre o ID do pedido. [Documentação de testes do Checkout Pro](https://www.mercadopago.com.br/developers/pt/docs/checkout-pro-preferences/integration-test/test-purchases) |
| 4. Conferir a compra | Abra o detalhe pelo menu **Meus pedidos**. Se o estado ainda estiver pendente, use **Atualizar status** após o processamento da notificação. | Capture o ID, o produto, o total e o estado **Pago**. |
| 5. Conferir a venda | No Seller, abra **Vendas** com o login do vendedor. Se a tela já estava aberta, reabra a rota para consultar a API. | Capture o mesmo ID, produto e total, com estado **Pago**. |
| 6. Confirmar persistência e reentrega | Com a dupla, consulte no Oracle o anúncio e o pedido. Reprocesse a mesma notificação de teste de um pagamento já processado pelo procedimento da integração. Consulte o registro outra vez. | Registre o ID e estado antes e depois. Deve haver um único pedido com o mesmo ID e o mesmo estado final. |

Identifique as evidências com a data, o ambiente e os IDs do anúncio e do pedido. Nas capturas, mantenha visíveis apenas os dados necessários para relacionar o produto e o pedido entre as telas.

## Verificar falhas e recuperar

| Cenário | Resultado esperado |
|---|---|
| Cadastro com confirmação de senha diferente ou produto com preço inválido | O formulário indica o erro e permite corrigir e reenviar. |
| Comprador desconectado abre um pedido | A vitrine pede login e retoma a rota após autenticação. |
| Uma conta de teste tenta abrir um pedido de outra conta | O detalhe fica indisponível. No Seller, a listagem exibe apenas os pedidos dos anúncios da loja autenticada. |
| Falha temporária da API ao consultar pedidos | A tela informa o erro e permite tentar novamente. |
| Pagamento ainda pendente | Atualizar o detalhe consulta o estado na API. O mesmo pedido só aparece como **Pago** quando esse estado é retornado. |

## Verificações do repositório

Na pasta `frontend`, rode `npm run build`. Na pasta `seller`, rode `npm test` e `npm run check`. Na pasta `backend`, rode `.\mvnw.cmd test` no Windows. A vitrine não tem alvo de teste configurado no Angular. Use os cenários acima para cobrir a navegação e os formulários no navegador.
