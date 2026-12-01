# Segunda Chance Seller

Aplicativo Angular independente para gestão de vendedores. Utiliza a identidade visual original do Segunda Chance e é uma aplicação separada da vitrine Angular.

## Executar

```powershell
cd seller
npm ci
npm test
npm run build
npm start
```

Acesse `http://localhost:4201`. A aplicação disponibiliza **Entrar no Seller** com autenticação no backend e **Iniciar demonstração do Seller** sem backend, para uma apresentação reproduzível.

## Funcionalidades

- Dashboard com receita bruta e líquida estimada, ticket médio, pedidos e gráficos filtrados por período.
- Cadastro e edição de produtos físicos e digitais, SKU exclusivo, preço e estoque válidos.
- Publicação local, pausa e gestão de produtos.
- Pedidos **simulados** com Buyer ID no formato `B-000001`, reserva de estoque e transições válidas.
- Visão financeira com taxas ilustrativas de 5%, sem qualquer processamento real de pagamento.
- Configurações e identificação do perfil de vendedor.
- Dados de demonstração preenchidos automaticamente quando se entra no modo demonstrativo pela primeira vez.

## Identidade centralizada

O usuário cria a conta no frontend público (`http://localhost:4200/register`) e usa as mesmas credenciais na tela de login do Seller. O aplicativo chama `POST /api/auth/login` e `GET /api/account/me` no backend. Se o usuário ainda não tem perfil de vendedor, solicita um nome de loja e chama `POST /api/account/seller`. O Seller ID é emitido pelo backend, não pelo frontend.

## Limitações

**O cadastro, login e Seller ID reais exigem backend e banco configurados.** Produtos, estoque, métricas e pedidos exibidos no Seller são dados **locais demonstrativos**, inclusive após login real, e ainda não são sincronizados com a vitrine. O estado comercial é guardado em `localStorage`, por identificador de vendedor, e não constitui persistência de produção. O modo de demonstração não autentica usuários reais. Não há pagamento real, entrega de licença digital, integração com Oracle ou integração externa implementada.

O endereço da API é definido em `src/app/core/auth.service.ts` (`http://localhost:8080`). Configure uma URL de ambiente apropriada antes de qualquer deploy. As validações do frontend deverão ser repetidas no futuro serviço de comércio, em transações no servidor.
