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
- Com login real, a tela **Produtos** lista os anúncios do vendedor e permite publicar e editar usando as categorias da API.
- No modo demonstrativo, o catálogo usa armazenamento local e oferece SKU, tipo físico ou digital, estoque, rascunho e pausa.
- Pedidos **simulados** com Buyer ID no formato `B-000001`, reserva de estoque e transições válidas.
- Visão financeira com taxas ilustrativas de 5%, sem qualquer processamento real de pagamento.
- Configurações e identificação do perfil de vendedor.
- Dados de demonstração preenchidos automaticamente quando se entra no modo demonstrativo pela primeira vez.

## Identidade centralizada

O usuário cria a conta no frontend público (`http://localhost:4200/register`) e usa as mesmas credenciais na tela de login do Seller. O aplicativo chama `POST /api/auth/login` e `GET /api/account/me` no backend. Se o usuário ainda não tem perfil de vendedor, solicita um nome de loja e chama `POST /api/account/seller`. O Seller ID é emitido pelo backend, não pelo frontend.

## Limitações

**O cadastro, login, Seller ID e catálogo reais exigem backend e banco configurados.** A publicação também exige uma categoria cadastrada no backend. Os produtos publicados ficam vinculados à conta do vendedor e voltam a aparecer em **Produtos** após um novo login. Os dados do modo demonstrativo são guardados em `localStorage`. Pedidos e indicadores financeiros ainda dependem da integração de vendas.

O endereço da API é definido em `src/environments/` (`http://localhost:8080`). Configure uma URL de ambiente apropriada antes de qualquer deploy.
