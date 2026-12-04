# Segunda Chance

Marketplace acadêmico de economia circular para a comunidade da Universidade de Fortaleza (Unifor). O projeto conecta compradores e vendedores em duas aplicações web que compartilham o catálogo, a identidade dos usuários e os pedidos por meio de uma API REST. No fluxo de compra, o vendedor publica o produto, o comprador o encontra na vitrine e inicia o pagamento pelo Mercado Pago. Cada parte acompanha o pedido na sua própria interface.

Projeto original de **João Victor Cid**, desenvolvido com **Paulo de Tarso Neto** para a disciplina de **Técnicas de Integração de Sistemas**.

## Acessos

| Recurso | Endereço |
| --- | --- |
| Vitrine do comprador | [segunda-chance-flax.vercel.app](https://segunda-chance-flax.vercel.app) |
| Painel Seller | [segunda-chance-43o7.vercel.app](https://segunda-chance-43o7.vercel.app) |
| API REST | [segunda-chance-api.onrender.com](https://segunda-chance-api.onrender.com) |
| Código-fonte | [jvcid/Segunda-Chance](https://github.com/jvcid/Segunda-Chance) |

## Funcionalidades

| Área | Funcionalidades |
| --- | --- |
| Vitrine | Cadastro, login, perfil, pesquisa e filtro de produtos, detalhe do anúncio, envio de interesse, checkout e histórico em **Meus pedidos**. A interface é responsiva e pode ser instalada como PWA em navegadores compatíveis. |
| Seller | Login com a conta do marketplace, ativação do perfil de vendedor, cadastro e edição dos próprios produtos, publicação na vitrine e consulta dos pedidos em **Vendas**. |
| API | Identidade compartilhada, autorização por perfil e propriedade do recurso, catálogo e categorias, solicitações de interesse, pedidos, checkout e conciliação do pagamento. |

No Seller, **Entrar no Seller** usa o catálogo e as vendas persistidos pela API. O modo demonstrativo usa dados locais próprios e permite explorar as operações simuladas de produtos e vendas.

## Arquitetura

```mermaid
flowchart TB
    vitrine["Vitrine Angular"] --> api["API REST Spring Boot"]
    seller["Seller Angular"] --> api
    api --> banco["Banco relacional"]
    api -->|"Cria preferência e consulta pagamento"| mp["Mercado Pago"]
    mp -->|"Notificação de pagamento"| api
```

- [`frontend/`](frontend/) e [`seller/`](seller/) são aplicações independentes em Angular e TypeScript. Serviços HTTP centralizam as chamadas à API. Na vitrine, o service worker armazena arquivos da aplicação e dados públicos de catálogo previamente consultados.
- [`backend/`](backend/) usa Java 21, Spring Boot 4.1, Spring Security, Spring Data JPA e Maven. Controllers recebem dados em DTOs, services aplicam as regras, e repositories acessam o banco. O login retorna um JWT usado nas operações autenticadas.
- A persistência é configurada por ambiente. O perfil `oracle` usa Oracle via JDBC, o Compose local usa MySQL e o perfil `checkout-local` usa H2 em memória. Os scripts Oracle ficam em [`backend/database/oracle/`](backend/database/oracle/).

## Fluxo de compra

1. O vendedor ativa a loja e publica o anúncio. A API registra a categoria, o preço e a disponibilidade do produto.
2. O comprador seleciona **Comprar** no detalhe do anúncio. A vitrine envia o ID do anúncio e a API obtém o comprador pela sessão, consulta o preço persistido, reserva uma unidade e cria o pedido em `PENDENTE_PAGAMENTO`.
3. A API cria a preferência do Checkout Pro e devolve o ID do pedido e a URL de pagamento. A vitrine abre o checkout do Mercado Pago.
4. Ao receber a notificação, o backend verifica a assinatura e consulta o pagamento no provedor. Confere a referência do pedido, o valor, a moeda e o estado antes de confirmar. Um pagamento aprovado marca o pedido como `PAGO` e finaliza o anúncio. Reentregas do mesmo pagamento confirmado preservam esse resultado.
5. **Meus pedidos** e **Vendas** consultam a API para mostrar o estado persistido. O comprador vê as próprias compras e o vendedor vê os pedidos associados aos seus anúncios.

## API principal

A vitrine e o Seller usam JSON. Envie `Authorization: Bearer <token>` nas rotas autenticadas.

| Método e rota | Finalidade |
| --- | --- |
| `POST /api/auth/register`, `POST /api/auth/login` | Cadastrar conta e obter JWT. |
| `GET /api/account/me`, `POST /api/account/seller` | Consultar a identidade e ativar o perfil vendedor. |
| `GET /api/categories` | Listar as categorias disponíveis. |
| `GET /api/anuncios`, `GET /api/anuncios/{id}` | Consultar o catálogo público e o detalhe. A listagem aceita `titulo`, `categoryId`, `tipo`, `status`, `page` e `size`. |
| `GET /api/anuncios/me`, `POST /api/anuncios`, `PUT /api/anuncios/{id}` | Listar anúncios próprios, publicar e editar com perfil de vendedor. |
| `POST /api/solicitacoes`, `GET /api/solicitacoes/enviadas` | Registrar e consultar interesses enviados. |
| `POST /api/pedidos/checkout` | Receber `{ "anuncioId": 1 }` e retornar `pedidoId` e `checkoutUrl`. |
| `GET /api/pedidos/me`, `GET /api/pedidos/{id}` | Listar compras e consultar o detalhe de um pedido próprio. |
| `GET /api/pedidos/vendas` | Listar os pedidos associados aos anúncios do vendedor autenticado. |
| `POST /api/webhooks/mercadopago` | Receber notificações assinadas do provedor. |

## Execução local

Use **Java 21**, **Node.js 24** e **npm**. O backend inclui o Maven Wrapper. Os comandos abaixo usam PowerShell 7.

### Backend com H2

O comando usa o classpath de teste para incluir o H2. O perfil `checkout-local` cria um banco em memória e carrega as permissões iniciais e a categoria **Livros**. Os dados dessa sessão são descartados quando a API é encerrada.

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE = 'checkout-local'
$env:JWT_SECRET = [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:MERCADOPAGO_ACCESS_TOKEN = ''
.\mvnw.cmd spring-boot:test-run
```

O token vazio permite rodar cadastro, autenticação e catálogo. Para testar pagamento, forneça o `MERCADOPAGO_ACCESS_TOKEN` de teste e configure o `MERCADOPAGO_WEBHOOK_SECRET` e uma URL pública HTTPS para a notificação. A API local usa a porta `8080`.

### Aplicações Angular

A partir da raiz, abra um terminal para cada aplicação.

| Aplicação | Comandos | URL |
| --- | --- | --- |
| Vitrine | `cd frontend`, `npm ci`, `npm start` | [localhost:4200](http://localhost:4200) |
| Seller | `cd seller`, `npm ci`, `npm start` | [localhost:4201](http://localhost:4201) |

Ambas consultam `http://localhost:8080` em desenvolvimento. Cadastre duas contas pela vitrine, ative a loja com uma delas no Seller e use a segunda para testar a compra.

### Banco persistente e implantação

| Ambiente | Configuração |
| --- | --- |
| Oracle | Use `SPRING_PROFILES_ACTIVE=oracle`, `ORACLE_JDBC_URL`, `ORACLE_DB_USER` e `ORACLE_DB_PASSWORD`. Esse perfil valida um esquema já preparado. O entrypoint do Docker extrai o Wallet e define `TNS_ADMIN` quando executado com o perfil Oracle e o arquivo `/etc/secrets/oracle-wallet.b64`. |
| MySQL local | O arquivo [`compose.yaml`](compose.yaml) sobe MySQL, API e Adminer. A API recebe as configurações `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`. Defina `JWT_SECRET` antes de executar `docker compose up --build`. |

Na publicação, a vitrine e o Seller são projetos Vercel separados, cada um com sua pasta de origem. A API usa o [Dockerfile do backend](backend/Dockerfile) no Render. Mantenha as credenciais de banco, o Wallet, o segredo JWT e as credenciais do Mercado Pago nas configurações do ambiente.

## Verificações e demonstração

| Pasta | Comando | Finalidade |
| --- | --- | --- |
| `backend/` | `.\mvnw.cmd test` | Testar contexto Spring, autorização, pedidos, reservas e conciliação. O teste que chama o Mercado Pago depende do token de teste. |
| `frontend/` | `npm run build` | Compilar a vitrine. |
| `seller/` | `npm test` e `npm run check` | Executar os testes de regras e compilar o painel. |

O [roteiro de demonstração](ROTEIRO_DEMONSTRACAO.md) detalha o passo a passo da publicação, da compra de teste e da conferência do mesmo pedido nas duas interfaces.

## Diário de bordo da IA

No desenvolvimento original, ChatGPT e Claude apoiaram a análise de erros, a estruturação de funcionalidades e a revisão do edital. As sugestões foram comparadas com o código, as respostas da API, os dados persistidos e os logs de implantação. A consulta à tabela de perfis corrigiu uma interpretação inicial dos identificadores de papéis. Na implantação original com TiDB, os logs JDBC e a inspeção do banco permitiram identificar a configuração do banco como causa da falha de inicialização no Render.

