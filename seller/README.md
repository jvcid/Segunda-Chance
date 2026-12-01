# Segunda Chance Seller

Aplicativo Angular independente para gestão de vendedores. Utiliza a identidade visual original do Segunda Chance e funciona como uma aplicação separada da vitrine destinada aos compradores.

## Acesso público

**Painel do vendedor (Seller):** https://segunda-chance-43o7.vercel.app

**Vitrine dos compradores:** https://segunda-chance-flax.vercel.app

### Ambiente de demonstração

O painel Seller está publicado na Vercel e pode ser acessado em modo de demonstração, sem autenticação real ou conexão com o banco de dados.

Nesse modo, produtos, pedidos e indicadores utilizam dados demonstrativos armazenados localmente no navegador.

A integração com o catálogo real exige a disponibilidade do backend e do banco de dados.

## Executar localmente

```powershell
cd seller
npm ci
npm test
npm run build
npm start
```

Acesse `http://localhost:4201`.

A aplicação disponibiliza duas formas de acesso:

- **Entrar no Seller:** autenticação integrada ao backend Spring Boot.
- **Iniciar demonstração do Seller:** acesso demonstrativo independente do backend, permitindo apresentar a interface e suas funcionalidades sem conexão com o banco de dados.

## Funcionalidades

- Dashboard com receita bruta e líquida estimada, ticket médio, pedidos e gráficos filtrados por período.
- Com login real, a tela **Produtos** lista os anúncios do vendedor e permite publicar e editar utilizando as categorias fornecidas pela API.
- No modo demonstrativo, o catálogo utiliza armazenamento local e disponibiliza SKU, produtos físicos ou digitais, controle de estoque, rascunhos e pausa de anúncios.
- Pedidos **simulados** com Buyer ID no formato `B-000001`, reserva de estoque e transições válidas.
- Visão financeira com taxas ilustrativas de 5%, sem qualquer processamento real de pagamento.
- Configurações e identificação do perfil de vendedor.
- Dados de demonstração preenchidos automaticamente no primeiro acesso ao modo demonstrativo.

## Identidade centralizada

O usuário cria sua conta no frontend público, disponível localmente em `http://localhost:4200/register`, e utiliza as mesmas credenciais para acessar o Seller.

O aplicativo realiza as seguintes chamadas ao backend:

- `POST /api/auth/login` para autenticação.
- `GET /api/account/me` para consulta do perfil.
- `POST /api/account/seller` para criação do perfil de vendedor, quando necessário.

Caso o usuário ainda não tenha um perfil de vendedor, a aplicação solicita o nome da loja e realiza o cadastro por meio da API.

O identificador Seller ID é emitido pelo backend, e não pelo frontend.

## Arquitetura

O Segunda Chance possui aplicações independentes para compradores e vendedores, compartilhando os serviços do backend.

```text
Segunda Chance
│
├── frontend/
│   └── Vitrine dos compradores (Angular)
│
├── seller/
│   └── Painel dos vendedores (Angular)
│
└── backend/
    └── API REST (Java Spring Boot)
        ├── Autenticação JWT
        ├── Perfis de compradores
        ├── Perfis de vendedores
        ├── Catálogo de anúncios
        └── Persistência de dados
```

A separação permite publicar e desenvolver as interfaces de maneira independente, mantendo a centralização das regras de negócio e dos dados na API.

## Persistência e integração

No modo de demonstração, os dados comerciais são armazenados no `localStorage` do navegador.

Esse armazenamento permite apresentar funcionalidades como gerenciamento de produtos, controle de estoque, pedidos simulados e indicadores financeiros sem depender da disponibilidade do backend.

No modo autenticado, as operações de consulta, publicação e edição de anúncios utilizam os endpoints da API.

A persistência definitiva e a comunicação entre os sistemas dependem da configuração do backend e do banco de dados.

## Limitações

**O cadastro, login, Seller ID e catálogo reais exigem backend e banco de dados configurados.**

A publicação de anúncios também exige uma categoria previamente cadastrada na API.

Os produtos publicados pelo backend ficam vinculados à conta do vendedor e podem voltar a aparecer na tela **Produtos** após um novo login, desde que a API e a persistência estejam disponíveis.

O modo demonstrativo utiliza dados locais, sem sincronização com a vitrine dos compradores.

Pedidos, indicadores financeiros e confirmações de pagamento ainda dependem da integração definitiva do fluxo comercial.

O painel demonstrativo não realiza cobranças reais.

A configuração da URL da API está centralizada em `src/environments/`. O endereço local padrão é `http://localhost:8080`, que deverá ser substituído por um endpoint público apropriado para utilização do modo autenticado em produção.

## Próximas etapas

- Finalizar a disponibilização e configuração do Oracle Autonomous Database.
- Validar a persistência dos dados no banco Oracle.
- Concluir a integração entre Seller, backend e vitrine.
- Implementar e validar o fluxo de pedidos.
- Integrar o Mercado Pago Checkout Pro.
- Processar e validar notificações de pagamento por Webhooks.
- Executar testes de integração e testes de ponta a ponta.

## Repositório

**GitHub:** https://github.com/jvcid/Segunda-Chance

O projeto é desenvolvido no contexto acadêmico da Universidade de Fortaleza (UNIFOR), com arquitetura preparada para evolução e implantação independente de seus componentes.