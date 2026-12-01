# Segunda Chance Seller

Aplicativo Angular independente para gestÃ£o de vendedores. Utiliza a identidade visual original do Segunda Chance e Ã© uma aplicaÃ§Ã£o separada da vitrine Angular.

## Executar

```powershell
cd seller
npm ci
npm test
npm run build
npm start
```

Acesse `http://localhost:4201`. A aplicaÃ§Ã£o disponibiliza **Entrar no Seller** com autenticaÃ§Ã£o no backend e **Iniciar demonstraÃ§Ã£o do Seller** sem backend, para uma apresentaÃ§Ã£o reproduzÃ­vel.

## Funcionalidades

- Dashboard com receita bruta e lÃ­quida estimada, ticket mÃ©dio, pedidos e grÃ¡ficos filtrados por perÃ­odo.
- Cadastro e ediÃ§Ã£o de produtos fÃ­sicos e digitais, SKU exclusivo, preÃ§o e estoque vÃ¡lidos.
- PublicaÃ§Ã£o local, pausa e gestÃ£o de produtos.
- Pedidos **simulados** com Buyer ID no formato `B-000001`, reserva de estoque e transiÃ§Ãµes vÃ¡lidas.
- VisÃ£o financeira com taxas ilustrativas de 5%, sem qualquer processamento real de pagamento.
- ConfiguraÃ§Ãµes e identificaÃ§Ã£o do perfil de vendedor.
- Dados de demonstraÃ§Ã£o preenchidos automaticamente quando se entra no modo demonstrativo pela primeira vez.

## Identidade centralizada

O usuÃ¡rio cria a conta no frontend pÃºblico (`http://localhost:4200/register`) e usa as mesmas credenciais na tela de login do Seller. O aplicativo chama `POST /api/auth/login` e `GET /api/account/me` no backend. Se o usuÃ¡rio ainda nÃ£o tem perfil de vendedor, solicita um nome de loja e chama `POST /api/account/seller`. O Seller ID Ã© emitido pelo backend, nÃ£o pelo frontend.

## LimitaÃ§Ãµes

**O cadastro, login e Seller ID reais exigem backend e banco configurados.** Produtos, estoque, mÃ©tricas e pedidos exibidos no Seller sÃ£o dados **locais demonstrativos**, inclusive apÃ³s login real, e ainda nÃ£o sÃ£o sincronizados com a vitrine. O estado comercial Ã© guardado em `localStorage`, por identificador de vendedor, e nÃ£o constitui persistÃªncia de produÃ§Ã£o. O modo de demonstraÃ§Ã£o nÃ£o autentica usuÃ¡rios reais. NÃ£o hÃ¡ pagamento real, entrega de licenÃ§a digital, integraÃ§Ã£o com Oracle ou integraÃ§Ã£o externa implementada.

O endereÃ§o da API Ã© definido em `src/app/core/auth.service.ts` (`http://localhost:8080`). Configure uma URL de ambiente apropriada antes de qualquer deploy. As validaÃ§Ãµes do frontend deverÃ£o ser repetidas no futuro serviÃ§o de comÃ©rcio, em transaÃ§Ãµes no servidor.

## Acesso público

**Painel Seller:** https://segunda-chance-43o7.vercel.app

**Vitrine dos compradores:** https://segunda-chance-flax.vercel.app

O painel pode ser acessado em modo de demonstração, sem autenticação real ou conexão com o banco de dados.

