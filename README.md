# Segunda Chance

Marketplace acadÃªmico de economia circular desenvolvido para a comunidade da Universidade de Fortaleza (Unifor).

O **Segunda Chance** permite que estudantes, professores e colaboradores publiquem itens para **venda ou doaÃ§Ã£o**, encontrem materiais usados dentro da comunidade acadÃªmica e deem uma nova utilidade a objetos que ainda podem ser reaproveitados.

**Autor:** JoÃ£o Victor Martins Cid

---

## AplicaÃ§Ã£o em ProduÃ§Ã£o

| Camada | ServiÃ§o | URL |
|---|---|---|
| Vitrine (compradores) | Vercel | https://segunda-chance-flax.vercel.app |
| Painel Seller (vendedores) | Vercel | https://segunda-chance-43o7.vercel.app |
| Backend | Render | https://segunda-chance-api.onrender.com |
| Banco de dados | TiDB Cloud | InstÃ¢ncia `segunda-chance-db` / database `segundachance` |

RepositÃ³rio:

```text
https://github.com/jvcid/Segunda-Chance
```

> A instÃ¢ncia gratuita do Render pode entrar em modo de inatividade. A primeira requisiÃ§Ã£o apÃ³s um perÃ­odo sem uso pode levar alguns segundos enquanto o serviÃ§o Ã© inicializado novamente.

---

## SumÃ¡rio

- [1. Sobre o Projeto](#1-sobre-o-projeto)
- [2. Arquitetura](#2-arquitetura)
- [3. Tecnologias](#3-tecnologias)
- [4. Funcionalidades](#4-funcionalidades)
- [5. Backend](#5-backend)
- [6. Frontend](#6-frontend)
- [7. Banco de Dados](#7-banco-de-dados)
- [8. AutenticaÃ§Ã£o e SeguranÃ§a](#8-autenticaÃ§Ã£o-e-seguranÃ§a)
- [9. API REST](#9-api-rest)
- [10. ExecuÃ§Ã£o Local](#10-execuÃ§Ã£o-local)
- [11. Docker](#11-docker)
- [12. Deploy](#12-deploy)
- [13. Testes](#13-testes)
- [14. PWA e Responsividade](#14-pwa-e-responsividade)
- [15. Atendimento ao Edital](#15-atendimento-ao-edital)
- [16. DiÃ¡rio de Bordo da IA](#16-diÃ¡rio-de-bordo-da-ia)
- [17. Estrutura do RepositÃ³rio](#17-estrutura-do-repositÃ³rio)
- [18. ConsideraÃ§Ãµes Finais](#18-consideraÃ§Ãµes-finais)

---

# 1. Sobre o Projeto

O **Segunda Chance** foi desenvolvido como desafio tÃ©cnico para o processo seletivo do LaboratÃ³rio Vortex (Unifor).

A proposta Ã© oferecer um marketplace de economia circular dentro do ambiente universitÃ¡rio, permitindo que a comunidade acadÃªmica disponibilize itens usados para:

- venda;
- doaÃ§Ã£o;
- reutilizaÃ§Ã£o;
- circulaÃ§Ã£o dentro do campus.

Entre os itens que podem ser anunciados estÃ£o livros, materiais acadÃªmicos, eletrÃ´nicos, acessÃ³rios, mÃ³veis, roupas, instrumentos musicais e outros objetos Ãºteis.

O sistema foi concebido como uma aplicaÃ§Ã£o completa, composta por:

```text
Frontend
+
API REST
+
AutenticaÃ§Ã£o
+
PersistÃªncia
+
Banco em nuvem
+
Deploy
```

---

# 2. Arquitetura

A soluÃ§Ã£o final utiliza serviÃ§os independentes para cada camada.

```text
â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”
â”‚           USUÃRIO            â”‚
â”‚          Navegador           â”‚
â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”¬â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜
               |
               | HTTPS
               v
â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”
â”‚           VERCEL             â”‚
â”‚      Frontend Angular        â”‚
â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”¬â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜
               |
               | REST / JSON / JWT
               v
â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”
â”‚           RENDER             â”‚
â”‚   API Java + Spring Boot     â”‚
â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”¬â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜
               |
               | JDBC + TLS
               v
â”Œâ”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”
â”‚        TiDB CLOUD            â”‚
â”‚   Banco compatÃ­vel MySQL     â”‚
â””â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”˜
```

O frontend nÃ£o acessa diretamente o banco de dados.

Toda comunicaÃ§Ã£o Ã© realizada atravÃ©s da API:

```text
Angular -> Spring Boot -> TiDB
```

Essa separaÃ§Ã£o permite desenvolver, testar e publicar cada camada de forma independente.

---

# 3. Tecnologias

## Backend

- Java 21
- Spring Boot 4.1
- Spring Web MVC
- Spring Security
- Spring Data JPA
- Hibernate
- Bean Validation
- JWT
- Maven
- MySQL Connector/J
- HikariCP
- Docker

## Frontend

- Angular
- TypeScript
- HTML
- SCSS
- Angular Router
- Angular HttpClient
- Angular Signals
- formulÃ¡rios e validaÃ§Ãµes
- arquitetura baseada em componentes e serviÃ§os

## Banco de Dados

- MySQL no ambiente local
- TiDB Cloud em produÃ§Ã£o
- MySQL Workbench para inspeÃ§Ã£o e validaÃ§Ã£o

## Infraestrutura

- Git / GitHub
- Docker / Docker Compose
- Render
- Vercel
- TiDB Cloud
- Postman

---

# 4. Funcionalidades

O sistema oferece suporte Ã s principais operaÃ§Ãµes esperadas para o marketplace.

## UsuÃ¡rios

- cadastro;
- login;
- autenticaÃ§Ã£o JWT;
- sessÃ£o autenticada;
- perfil;
- logout.

## AnÃºncios

- criaÃ§Ã£o;
- listagem;
- pesquisa;
- filtro por categoria;
- filtro por tipo;
- filtro por estado;
- paginaÃ§Ã£o;
- detalhes;
- gerenciamento dos prÃ³prios anÃºncios;
- atualizaÃ§Ã£o;
- exclusÃ£o;
- publicaÃ§Ã£o para venda;
- publicaÃ§Ã£o para doaÃ§Ã£o;
- preÃ§o para anÃºncios de venda;
- imagem principal.

## Categorias

As categorias sÃ£o obtidas dinamicamente atravÃ©s da API e persistidas no banco.

Entre as categorias utilizadas estÃ£o:

1. AcessÃ³rios
2. ComputaÃ§Ã£o
3. EletrÃ´nicos
4. Esportes
5. Instrumentos musicais
6. Livros
7. Materiais acadÃªmicos
8. MÃ³veis
9. Roupas
10. Outros

## SolicitaÃ§Ãµes

O sistema possui fluxo de solicitaÃ§Ãµes relacionado ao interesse dos usuÃ¡rios nos itens anunciados.

## Progressive Web App (PWA)

O frontend tambÃ©m funciona como uma **Progressive Web App**, com suporte a:

- manifesto web (`manifest.webmanifest`);
- Service Worker do Angular;
- execuÃ§Ã£o em modo `standalone`;
- instalaÃ§Ã£o da aplicaÃ§Ã£o em dispositivos compatÃ­veis;
- Ã­cones PWA em mÃºltiplas resoluÃ§Ãµes;
- Ã­cones com suporte `maskable`;
- cache do shell principal da aplicaÃ§Ã£o;
- cache de imagens e assets estÃ¡ticos;
- cache de anÃºncios pÃºblicos previamente carregados;
- cache das categorias pÃºblicas;
- estratÃ©gia `freshness`, priorizando dados atualizados da API;
- fallback para dados pÃºblicos armazenados em cache quando a rede estiver indisponÃ­vel ou lenta;
- atualizaÃ§Ã£o automÃ¡tica dos arquivos versionados pelo Service Worker;
- navegaÃ§Ã£o SPA compatÃ­vel com o deploy na Vercel.

## ExperiÃªncia Mobile

A interface possui comportamento especÃ­fico para dispositivos mÃ³veis e tablets, incluindo:

- layout responsivo;
- reorganizaÃ§Ã£o de grids para uma coluna em telas menores;
- formulÃ¡rios adaptÃ¡veis;
- cards responsivos;
- filtros adaptÃ¡veis;
- paginaÃ§Ã£o responsiva;
- menu de navegaÃ§Ã£o mobile;
- botÃ£o de menu com abertura e fechamento controlados por Angular Signals;
- navegaÃ§Ã£o mobile diferente para usuÃ¡rios autenticados e nÃ£o autenticados;
- acesso mobile a InÃ­cio, Explorar, Meus anÃºncios, SolicitaÃ§Ãµes, Perfil e publicaÃ§Ã£o de anÃºncios;
- acesso mobile a Login, Cadastro e Sobre para usuÃ¡rios nÃ£o autenticados;
- fechamento automÃ¡tico do menu apÃ³s a navegaÃ§Ã£o;
- botÃ£o de menu com Ã¡rea de toque adequada;
- adaptaÃ§Ã£o dos botÃµes do cabeÃ§alho em telas pequenas;
- preservaÃ§Ã£o das funcionalidades de cadastro, login, exploraÃ§Ã£o e publicaÃ§Ã£o em dispositivos mÃ³veis.

---

# 5. Backend

O backend Ã© uma API REST desenvolvida com Java e Spring Boot.

Sua arquitetura segue a separaÃ§Ã£o:

```text
Controller
   |
   v
Service
   |
   v
Repository
   |
   v
JPA / Hibernate
   |
   v
Banco de Dados
```

TambÃ©m sÃ£o utilizados DTOs para separar os contratos HTTP das entidades persistidas:

```text
Request DTO
   |
   v
Controller
   |
   v
Service
   |
   v
Entity / Repository
   |
   v
Response DTO
```

Essa organizaÃ§Ã£o melhora:

- separaÃ§Ã£o de responsabilidades;
- manutenÃ§Ã£o;
- legibilidade;
- validaÃ§Ã£o;
- seguranÃ§a;
- evoluÃ§Ã£o futura da API.

## ConfiguraÃ§Ã£o de produÃ§Ã£o

O backend recebe as configuraÃ§Ãµes sensÃ­veis atravÃ©s de variÃ¡veis de ambiente.

Exemplo de `application.yml`:

```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: ${SPRING_JPA_HIBERNATE_DDL_AUTO:update}
    show-sql: false
    properties:
      hibernate:
        format_sql: true

server:
  port: ${PORT:8080}

jwt:
  secret: ${JWT_SECRET}
  expiration: 86400000
```

VariÃ¡veis utilizadas:

```text
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
SPRING_JPA_HIBERNATE_DDL_AUTO
JWT_SECRET
```

Credenciais reais e segredos nÃ£o devem ser versionados no repositÃ³rio.

---

# 6. Frontend

O frontend foi desenvolvido em Angular e Ã© responsÃ¡vel pela interface, navegaÃ§Ã£o e comunicaÃ§Ã£o com a API.

Entre os recursos utilizados estÃ£o:

- componentes standalone;
- templates HTML;
- SCSS;
- services;
- Angular Router;
- HttpClient;
- Signals;
- formulÃ¡rios;
- validaÃ§Ãµes;
- estados de carregamento;
- estados de erro;
- respostas vazias;
- paginaÃ§Ã£o;
- filtros;
- Angular Service Worker;
- manifesto PWA;
- cache de aplicaÃ§Ã£o e dados pÃºblicos;
- layout responsivo;
- navegaÃ§Ã£o mobile;
- deploy SPA com fallback de rotas na Vercel.

OrganizaÃ§Ã£o conceitual:

```text
src/app/
â”œâ”€â”€ core/
â”œâ”€â”€ features/
â”‚   â”œâ”€â”€ auth/
â”‚   â”œâ”€â”€ ads/
â”‚   â”œâ”€â”€ requests/
â”‚   â””â”€â”€ profile/
â””â”€â”€ shared/
    â””â”€â”€ components/
```

A comunicaÃ§Ã£o segue:

```text
Component
   |
   v
Service
   |
   v
HttpClient
   |
   v
API REST
```

A URL da API deve ser centralizada na configuraÃ§Ã£o de ambiente, evitando dependÃªncia de `localhost` na versÃ£o publicada.

ProduÃ§Ã£o:

```text
https://segunda-chance-api.onrender.com
```

---

# 7. Banco de Dados

## Desenvolvimento

Durante o desenvolvimento foi utilizado MySQL local.

## ProduÃ§Ã£o

A persistÃªncia de produÃ§Ã£o utiliza **TiDB Cloud**, compatÃ­vel com o protocolo MySQL.

InstÃ¢ncia:

```text
segunda-chance-db
```

Database:

```text
segundachance
```

A conexÃ£o pÃºblica utiliza TLS.

Durante o deploy, o banco foi criado e validado diretamente pelo cliente MySQL:

```sql
CREATE DATABASE IF NOT EXISTS segundachance;

SHOW DATABASES;

USE segundachance;

SELECT DATABASE();
```

O resultado confirmou que o backend estava utilizando o database correto.

A persistÃªncia tambÃ©m foi validada atravÃ©s do MySQL Workbench.

Exemplo:

```sql
SELECT user_id, name, email, role_id
FROM users
ORDER BY user_id DESC;
```

---

# 8. AutenticaÃ§Ã£o e SeguranÃ§a

A autenticaÃ§Ã£o utiliza Spring Security e JSON Web Token.

Fluxo:

```text
UsuÃ¡rio
   |
   v
Login
   |
   v
POST /api/auth/login
   |
   v
Spring Security
   |
   v
JWT
   |
   v
Frontend
```

RequisiÃ§Ãµes protegidas enviam:

```http
Authorization: Bearer <token>
```

O backend possui componentes responsÃ¡veis por:

```text
SecurityConfig
JwtService
JwtAuthenticationFilter
CustomUserDetailsService
```

A aplicaÃ§Ã£o utiliza:

- JWT;
- autenticaÃ§Ã£o stateless;
- rotas pÃºblicas e protegidas;
- Bean Validation;
- DTOs;
- variÃ¡veis de ambiente;
- TLS na conexÃ£o com o banco;
- controle de propriedade nas operaÃ§Ãµes protegidas.

---

# 9. API REST

A API envia e recebe dados no formato JSON.

Entre os recursos utilizados estÃ£o:

```text
/api/auth
/api/anuncios
/api/categories
/api/imagens-anuncio
```

Outros recursos da aplicaÃ§Ã£o incluem usuÃ¡rios e solicitaÃ§Ãµes.

## AnÃºncios

A API permite operaÃ§Ãµes de criaÃ§Ã£o, listagem, atualizaÃ§Ã£o e remoÃ§Ã£o.

A consulta suporta filtros como:

```text
titulo
categoryId
tipo
status
page
size
```

Exemplo de resposta de anÃºncio:

```json
{
  "id": 3,
  "titulo": "Notebook",
  "descricao": "Notebook usado",
  "tipo": "VENDA",
  "preco": 2300.00,
  "status": "DISPONIVEL",
  "categoryId": 1,
  "categoryName": "EletrÃ´nicos",
  "userId": 3,
  "userName": "UsuÃ¡rio",
  "imagemPrincipalUrl": null
}
```

---

# 10. ExecuÃ§Ã£o Local

## PrÃ©-requisitos

### Backend

- Java 21
- Maven
- MySQL ou banco compatÃ­vel

### Frontend

- Node.js
- npm
- Angular CLI

## Clonar o projeto

```bash
git clone https://github.com/jvcid/Segunda-Chance.git
cd Segunda-Chance
```

## Backend

Entre na pasta:

```bash
cd backend
```

Configure as variÃ¡veis de ambiente necessÃ¡rias:

```text
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
SPRING_JPA_HIBERNATE_DDL_AUTO
JWT_SECRET
```

Execute:

```bash
mvn spring-boot:run
```

A API utilizarÃ¡, por padrÃ£o:

```text
http://localhost:8080
```

## Frontend

Entre na pasta do frontend:

```bash
cd frontend
```

Instale as dependÃªncias:

```bash
npm install
```

Execute:

```bash
ng serve
```

ou:

```bash
npm start
```

A aplicaÃ§Ã£o normalmente estarÃ¡ disponÃ­vel em:

```text
http://localhost:4200
```

## Build do backend

```bash
mvn clean package
```

ou:

```bash
mvn clean package -DskipTests
```

## Build do frontend

```bash
ng build
```

---

# 11. Docker

O backend e a infraestrutura local tambÃ©m foram preparados para utilizaÃ§Ã£o com Docker.

Com Docker Desktop ativo:

```bash
docker compose up -d
```

Verificar:

```bash
docker compose ps
```

Parar:

```bash
docker compose down
```

Durante o desenvolvimento, tambÃ©m foi possÃ­vel iniciar apenas banco e Adminer:

```bash
docker compose up -d db adminer
```

O Docker foi utilizado para tornar o ambiente mais reproduzÃ­vel e aproximar a execuÃ§Ã£o local do processo de deploy.

---

# 12. Deploy

## Frontend

O frontend foi publicado na Vercel:

```text
https://segunda-chance-flax.vercel.app
```

## Backend

A API foi publicada no Render:

```text
https://segunda-chance-api.onrender.com
```

O backend utiliza Docker e Maven durante o build.

Fluxo:

```text
Commit
  |
  v
GitHub
  |
  v
Render
  |
  v
Docker Build
  |
  v
Maven
  |
  v
Spring Boot
```

O processo final foi confirmado pela plataforma com:

```text
Your service is live
```

## Banco

O banco remoto utiliza TiDB Cloud.

Arquitetura final:

```text
Vercel
   |
   v
Render
   |
   v
TiDB Cloud
```

---

# 13. Testes

Os testes ocorreram em diferentes nÃ­veis.

## Backend isolado

Foram realizadas requisiÃ§Ãµes atravÃ©s do Postman para validar:

- cadastro;
- login;
- JWT;
- CRUD;
- validaÃ§Ãµes;
- erros;
- permissÃµes.

Exemplos de respostas verificadas:

```text
200 OK
201 Created
204 No Content
400 Bad Request
401 Unauthorized
403 Forbidden
404 Not Found
```

## IntegraÃ§Ã£o com banco

A persistÃªncia foi validada diretamente no banco.

## IntegraÃ§Ã£o completa

Foram testados fluxos utilizando:

```text
Frontend Vercel
   |
   v
Backend Render
   |
   v
TiDB Cloud
```

Entre os fluxos verificados estÃ£o:

- criaÃ§Ã£o de usuÃ¡rio;
- persistÃªncia;
- login;
- autenticaÃ§Ã£o;
- categorias;
- anÃºncios;
- filtros;
- paginaÃ§Ã£o;
- venda;
- doaÃ§Ã£o;
- imagens;
- solicitaÃ§Ãµes.

## DiagnÃ³stico

Durante o desenvolvimento tambÃ©m foram utilizadas:

- aba Network;
- XHR;
- Console;
- logs do Spring Boot;
- logs do Render;
- MySQL Workbench;
- MySQL CLI.

---

# 14. PWA e Responsividade

O frontend possui implementaÃ§Ã£o completa de **Progressive Web App (PWA)** e comportamento responsivo para desktop, tablets e dispositivos mÃ³veis.

A implementaÃ§Ã£o foi verificada tanto nos arquivos-fonte quanto no build de produÃ§Ã£o presente no frontend.

## 14.1 Manifesto da aplicaÃ§Ã£o

O projeto possui:

```text
public/manifest.webmanifest
```

O manifesto define a identidade e o comportamento da aplicaÃ§Ã£o instalada:

```json
{
  "name": "Segunda Chance",
  "short_name": "2Âª Chance",
  "lang": "pt-BR",
  "start_url": "/welcome",
  "scope": "/",
  "display": "standalone",
  "orientation": "any",
  "background_color": "#f4faff",
  "theme_color": "#0f7dbb"
}
```

O manifesto Ã© referenciado diretamente pelo `index.html`:

```html
<link rel="manifest" href="manifest.webmanifest" />
```

TambÃ©m sÃ£o definidos:

```html
<meta name="viewport" content="width=device-width, initial-scale=1" />
<meta name="theme-color" content="#0f7dbb" />
```

Isso permite que a aplicaÃ§Ã£o tenha identidade prÃ³pria quando executada em dispositivos compatÃ­veis e mantenha comportamento adequado em telas mÃ³veis.

## 14.2 Ãcones da PWA

O projeto possui Ã­cones em diferentes resoluÃ§Ãµes:

```text
72x72
96x96
128x128
144x144
152x152
192x192
384x384
512x512
```

Os Ã­cones sÃ£o declarados no manifesto como:

```json
"purpose": "any maskable"
```

Dessa forma, podem ser utilizados tanto como Ã­cones convencionais quanto em interfaces que aplicam mÃ¡scaras especÃ­ficas ao Ã­cone instalado.

Os tamanhos `192x192` e `512x512`, utilizados pelos mecanismos de instalaÃ§Ã£o de PWA, estÃ£o presentes no projeto.

## 14.3 Service Worker

O frontend utiliza:

```text
@angular/service-worker
```

A dependÃªncia estÃ¡ integrada ao Angular e o Service Worker Ã© registrado atravÃ©s da configuraÃ§Ã£o principal da aplicaÃ§Ã£o:

```typescript
provideServiceWorker('ngsw-worker.js', {
  enabled: !isDevMode(),
  registrationStrategy: 'registerWhenStable:30000'
})
```

Com isso:

```text
Desenvolvimento
    |
    v
Service Worker desabilitado

ProduÃ§Ã£o
    |
    v
Service Worker habilitado
```

O registro Ã© realizado apenas fora do modo de desenvolvimento, evitando interferÃªncia do cache durante o desenvolvimento local.

## 14.4 ConfiguraÃ§Ã£o do build PWA

O `angular.json` contÃ©m a configuraÃ§Ã£o de Service Worker no build de produÃ§Ã£o:

```json
"production": {
  "serviceWorker": "ngsw-config.json"
}
```

O diretÃ³rio `public` tambÃ©m Ã© incluÃ­do entre os assets da aplicaÃ§Ã£o.

O build de produÃ§Ã£o presente no projeto confirma a geraÃ§Ã£o de arquivos como:

```text
ngsw-worker.js
ngsw.json
safety-worker.js
worker-basic.min.js
manifest.webmanifest
```

Portanto, a configuraÃ§Ã£o PWA nÃ£o estÃ¡ presente apenas no cÃ³digo-fonte: ela jÃ¡ Ã© processada pelo build do Angular.

## 14.5 Cache do shell da aplicaÃ§Ã£o

O arquivo:

```text
ngsw-config.json
```

define dois grupos principais de assets.

### Arquivos essenciais

O grupo `app` utiliza:

```json
"installMode": "prefetch",
"updateMode": "prefetch"
```

Ele inclui arquivos essenciais como:

```text
index.html
manifest.webmanifest
favicon.ico
CSS
JavaScript
```

Esses recursos sÃ£o carregados antecipadamente pelo Service Worker.

### Imagens e assets

O grupo `assets` utiliza:

```json
"installMode": "lazy",
"updateMode": "prefetch"
```

Ele gerencia recursos como:

```text
PNG
JPG
SVG
WebP
fontes
Ã­cones
imagens da identidade visual
```

Assim, recursos mais pesados podem ser armazenados conforme sÃ£o utilizados, enquanto novas versÃµes podem ser atualizadas pelo Service Worker.

## 14.6 Cache dos dados pÃºblicos

A PWA tambÃ©m possui uma estratÃ©gia especÃ­fica para dados pÃºblicos da API de produÃ§Ã£o.

As rotas configuradas sÃ£o:

```text
https://segunda-chance-api.onrender.com/api/anuncios**
https://segunda-chance-api.onrender.com/api/categories**
```

A configuraÃ§Ã£o utilizada Ã©:

```json
{
  "strategy": "freshness",
  "maxSize": 50,
  "maxAge": "1h",
  "timeout": "3s"
}
```

O comportamento esperado pode ser representado por:

```text
UsuÃ¡rio solicita os dados
        |
        v
Service Worker consulta a API
        |
        +-------------------------------+
        |                               |
        v                               v
API responde                      API indisponÃ­vel
normalmente                       ou lenta
        |                               |
        v                               v
Dados atualizados                 Cache disponÃ­vel
        |                               |
        +---------------+---------------+
                        |
                        v
                  Interface Angular
```

A estratÃ©gia prioriza informaÃ§Ãµes novas da API, mas permite o reaproveitamento dos dados pÃºblicos previamente carregados quando necessÃ¡rio.

O build atual tambÃ©m confirma que as URLs de produÃ§Ã£o foram incorporadas ao `ngsw.json`, sem dependÃªncia de `localhost:8080` para o cache da versÃ£o publicada.

## 14.7 InstalaÃ§Ã£o

O conjunto:

```text
manifest.webmanifest
+
Service Worker
+
HTTPS da Vercel
+
Ã­cones PWA
+
display: standalone
```

fornece a estrutura necessÃ¡ria para que o navegador apresente a aplicaÃ§Ã£o como PWA instalÃ¡vel em dispositivos compatÃ­veis.

Quando instalada, a aplicaÃ§Ã£o utiliza:

```json
"display": "standalone"
```

fazendo com que seja aberta em uma janela com aparÃªncia de aplicativo, sem depender da interface convencional de uma aba do navegador.

A rota inicial definida Ã©:

```text
/welcome
```

que corresponde a uma rota existente da aplicaÃ§Ã£o.

## 14.8 NavegaÃ§Ã£o SPA na Vercel

Como o Angular utiliza roteamento do lado do cliente, o frontend possui:

```text
vercel.json
```

com:

```json
{
  "rewrites": [
    {
      "source": "/(.*)",
      "destination": "/index.html"
    }
  ]
}
```

Essa configuraÃ§Ã£o faz com que acessos diretos a rotas como:

```text
/welcome
/ads
/login
/register
/profile
/requests
/my-ads
```

sejam direcionados ao Angular, que entÃ£o resolve a rota correspondente.

Isso tambÃ©m Ã© importante para a PWA, jÃ¡ que sua rota inicial Ã© `/welcome`.

## 14.9 Sistema Mobile

A versÃ£o mobile nÃ£o consiste apenas na reduÃ§Ã£o visual da interface desktop.

O frontend possui regras de layout especÃ­ficas para telas menores em diferentes componentes e pÃ¡ginas.

Entre os breakpoints utilizados estÃ£o valores como:

```text
1100px
900px
850px
800px
750px
620px
600px
560px
520px
500px
```

Em telas menores, diferentes partes da aplicaÃ§Ã£o passam a utilizar:

```scss
grid-template-columns: 1fr;
```

permitindo que conteÃºdos que aparecem lado a lado no desktop sejam apresentados verticalmente no celular.

## 14.10 Menu mobile

Em telas de atÃ© `900px`, a navegaÃ§Ã£o desktop Ã© substituÃ­da por um botÃ£o prÃ³prio de menu.

O estado do menu Ã© controlado por Angular Signals:

```typescript
readonly isMobileMenuOpen = signal(false);

toggleMobileMenu(): void {
  this.isMobileMenuOpen.update((value) => !value);
}

closeMobileMenu(): void {
  this.isMobileMenuOpen.set(false);
}
```

O cabeÃ§alho disponibiliza um botÃ£o:

```text
â˜°
```

e, quando aberto:

```text
âœ•
```

O botÃ£o utiliza tambÃ©m o estado:

```html
aria-expanded
```

para indicar programaticamente se a navegaÃ§Ã£o estÃ¡ aberta.

## 14.11 NavegaÃ§Ã£o mobile autenticada

Para usuÃ¡rios autenticados, o menu mobile disponibiliza:

```text
InÃ­cio
Explorar
Meus anÃºncios
SolicitaÃ§Ãµes
Perfil
Anunciar item
Sair
```

Assim, as funcionalidades principais continuam acessÃ­veis mesmo quando a navegaÃ§Ã£o horizontal do desktop Ã© removida.

## 14.12 NavegaÃ§Ã£o mobile pÃºblica

Para usuÃ¡rios nÃ£o autenticados, o menu disponibiliza:

```text
InÃ­cio
Explorar
Sobre
Entrar
Criar conta
```

O menu tambÃ©m Ã© fechado automaticamente quando uma rota Ã© escolhida.

## 14.13 Ajustes para telas pequenas

Em telas menores, o cabeÃ§alho reduz:

- largura do logotipo;
- espaÃ§amento interno;
- quantidade de aÃ§Ãµes visÃ­veis diretamente no header.

Em dispositivos pequenos, os botÃµes desktop do cabeÃ§alho sÃ£o ocultados e as aÃ§Ãµes passam a ser concentradas no menu mobile.

O botÃ£o de menu utiliza:

```scss
width: 44px;
height: 44px;
```

e os itens do menu possuem altura mÃ­nima de:

```scss
min-height: 46px;
```

criando Ã¡reas de interaÃ§Ã£o adequadas para toque.

## 14.14 Responsividade das funcionalidades

A adaptaÃ§Ã£o nÃ£o se restringe ao cabeÃ§alho.

Existem regras responsivas nas principais Ã¡reas do frontend, incluindo:

- Landing Page;
- login;
- cadastro;
- exploraÃ§Ã£o de anÃºncios;
- pesquisa;
- filtros;
- cards;
- criaÃ§Ã£o de anÃºncio;
- ediÃ§Ã£o de anÃºncio;
- detalhes do anÃºncio;
- Meus AnÃºncios;
- solicitaÃ§Ãµes;
- perfil;
- ediÃ§Ã£o de perfil;
- pÃ¡gina Sobre;
- pÃ¡gina de erro;
- cabeÃ§alho.

Isso permite que o fluxo principal continue utilizÃ¡vel em telas reduzidas:

```text
Cadastro
   |
   v
Login
   |
   v
Explorar
   |
   +-------------------+
   |                   |
   v                   v
Detalhes          Anunciar item
   |                   |
   v                   v
SolicitaÃ§Ã£o       Meus anÃºncios
```

## 14.15 SituaÃ§Ã£o final da implementaÃ§Ã£o

A versÃ£o atual contÃ©m:

| Recurso | SituaÃ§Ã£o |
|---|---|
| Manifesto PWA | Implementado |
| Service Worker | Implementado |
| Registro do Service Worker | Implementado |
| Build de produÃ§Ã£o com PWA | Implementado |
| Ãcones 192x192 e 512x512 | Implementados |
| Ãcones maskable | Implementados |
| `display: standalone` | Implementado |
| Cache do app shell | Implementado |
| Cache de assets | Implementado |
| Cache de anÃºncios pÃºblicos | Implementado |
| Cache de categorias | Implementado |
| API de produÃ§Ã£o no cache | Configurada |
| SPA fallback da Vercel | Implementado |
| Layout responsivo | Implementado |
| Menu mobile | Implementado |
| NavegaÃ§Ã£o autenticada mobile | Implementada |
| NavegaÃ§Ã£o pÃºblica mobile | Implementada |
| FormulÃ¡rios responsivos | Implementados |
| Cards e grids responsivos | Implementados |

---

# 15. Atendimento ao Edital

## Backend â€” requisitos obrigatÃ³rios

| Requisito | ImplementaÃ§Ã£o |
|---|---|
| API REST estruturada | Spring Boot |
| CRUD de anÃºncios | Implementado |
| Criar anÃºncios | Implementado |
| Listar anÃºncios | Implementado |
| Filtrar anÃºncios | Implementado |
| Deletar anÃºncios | Implementado |
| PersistÃªncia funcional | TiDB Cloud / MySQL |
| ComunicaÃ§Ã£o em JSON | API REST |

## Backend â€” diferenciais

| Diferencial | ImplementaÃ§Ã£o |
|---|---|
| AutenticaÃ§Ã£o | JWT |
| SeparaÃ§Ã£o de usuÃ¡rios | UsuÃ¡rio autenticado e propriedade dos recursos |
| Tratamento de erros | Implementado |
| ValidaÃ§Ã£o de campos | Bean Validation |
| Banco real | TiDB Cloud |
| ContainerizaÃ§Ã£o | Docker |
| Deploy da API | Render |

## Frontend

| Requisito | ImplementaÃ§Ã£o |
|---|---|
| Tecnologia web moderna | Angular |
| TypeScript | Utilizado |
| Interface integrada Ã  API | Implementada |
| Landing Page | Implementada |
| Cadastro e login | Implementados |
| AnÃºncios | Implementados |
| Venda e doaÃ§Ã£o | Implementadas |
| Filtros e pesquisa | Implementados |
| PaginaÃ§Ã£o | Implementada |
| Deploy | Vercel |
| PWA instalÃ¡vel | Implementada com manifesto, Service Worker, Ã­cones e modo standalone |
| Service Worker | Implementado com Angular Service Worker |
| Responsividade | Implementada em desktop, tablet e mobile |
| NavegaÃ§Ã£o mobile | Implementada com menu responsivo |
| Cache offline | Implementado para shell, assets e dados pÃºblicos previamente carregados |
| Deploy SPA | Vercel com fallback de rotas para `index.html` |

## Deploy

AlÃ©m da execuÃ§Ã£o local:

```text
Frontend -> Vercel
Backend -> Render
Banco -> TiDB Cloud
```

O deploy real constitui um diferencial adicional da entrega.

---

# 16. DiÃ¡rio de Bordo da IA

O edital permite o uso de InteligÃªncia Artificial Generativa, desde que seu uso seja consciente, documentado e acompanhado de anÃ¡lise crÃ­tica.

## Ferramentas utilizadas

A principal ferramenta utilizada foi o **ChatGPT**, empregado como apoio em:

- anÃ¡lise de erros;
- revisÃ£o de cÃ³digo;
- estruturaÃ§Ã£o de funcionalidades;
- configuraÃ§Ã£o de autenticaÃ§Ã£o;
- integraÃ§Ã£o com banco;
- Docker;
- deploy;
- testes;
- documentaÃ§Ã£o.

TambÃ©m foi utilizado o **Claude** como ferramenta complementar para acompanhamento geral da aplicaÃ§Ã£o e revisÃ£o do escopo em relaÃ§Ã£o ao edital.

## EstratÃ©gia de Engenharia de Prompts

A estratÃ©gia utilizada consistiu em fornecer Ã s IAs o contexto real da aplicaÃ§Ã£o.

Em vez de utilizar apenas perguntas genÃ©ricas, foram compartilhados:

- classes Java;
- componentes Angular;
- respostas HTTP;
- logs;
- estruturas de banco;
- capturas de tela;
- mensagens de erro;
- texto literal do edital.

As respostas eram comparadas com o comportamento real da aplicaÃ§Ã£o antes de serem aceitas.

### Exemplo 1 â€” associaÃ§Ã£o das roles

Durante a anÃ¡lise dos perfis de acesso, a IA interpretou incorretamente a correspondÃªncia entre os IDs de `USER` e `ADMIN`.

ApÃ³s consultar diretamente a tabela `roles`, foi enviado:

> `a tabela esta o inverso disso, eu estou como 1 e eles como 30001`

A evidÃªncia do banco mostrou que a interpretaÃ§Ã£o anterior estava incorreta. O resultado real da persistÃªncia foi utilizado para corrigir a anÃ¡lise.

### Exemplo 2 â€” auditoria do edital

Em determinado momento, a anÃ¡lise da IA indicava que o projeto estava essencialmente concluÃ­do.

Antes de aceitar essa conclusÃ£o, o edital foi fornecido novamente e foi enviado:

> `primeiro verifique se tudo foi cumprido`

A nova anÃ¡lise, confrontando diretamente o sistema com o texto do edital, revelou requisitos e evidÃªncias que ainda precisavam ser considerados.

A partir disso, a auditoria passou a ser realizada requisito por requisito.

### Exemplo 3 â€” diagnÃ³stico do deploy

Durante o deploy do backend no Render, apareceu inicialmente:

> `No open ports detected, continuing to scan...`

A mensagem poderia sugerir uma falha na configuraÃ§Ã£o da porta.

Em vez de alterar imediatamente a porta, os logs completos foram analisados.

Um dos erros enviados Ã  IA foi:

> `Caused by: org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'entityManagerFactory' [...] Unable to determine Dialect without JDBC metadata`

Depois, um erro mais especÃ­fico apareceu:

> `Failed to initialize JPA EntityManagerFactory [...] Unknown database 'segundachance'`

A anÃ¡lise mostrou que a ausÃªncia de porta era uma consequÃªncia da falha de inicializaÃ§Ã£o da persistÃªncia.

Para validar a hipÃ³tese diretamente no ambiente real, o TiDB foi acessado pelo cliente MySQL:

> `SHOW DATABASES;`

> `USE segundachance;`

> `SELECT DATABASE();`

Somente apÃ³s confirmar o database correto foi realizado um novo deploy.

O processo terminou com:

> `Your service is live`

Esse caso demonstrou a importÃ¢ncia de separar sintomas apresentados pela plataforma da causa raiz registrada nos logs.

## ReflexÃ£o crÃ­tica

A IA acelerou significativamente o desenvolvimento, especialmente na investigaÃ§Ã£o de erros e na organizaÃ§Ã£o das soluÃ§Ãµes.

Entretanto, as respostas nunca foram consideradas automaticamente corretas.

Um exemplo ocorreu na associaÃ§Ã£o das roles, quando a interpretaÃ§Ã£o da IA foi contradita pelos dados reais do banco.

Outro ocorreu durante a auditoria do edital, quando uma conclusÃ£o prematura de que o projeto estava concluÃ­do foi revista apÃ³s comparaÃ§Ã£o direta com os requisitos oficiais.

O deploy forneceu um terceiro exemplo: a mensagem `No open ports detected` poderia ter levado a uma correÃ§Ã£o incorreta na porta, enquanto a causa real estava na inicializaÃ§Ã£o da camada de persistÃªncia.

O processo de uso de IA adotado durante o projeto pode ser resumido por:

```text
HipÃ³tese ou sugestÃ£o da IA
        |
        v
VerificaÃ§Ã£o no ambiente real
        |
        v
ComparaÃ§Ã£o com cÃ³digo, logs, banco ou edital
        |
        v
CorreÃ§Ã£o do contexto
        |
        v
Novo teste
        |
        v
ValidaÃ§Ã£o da soluÃ§Ã£o
```

A IA foi utilizada como **ferramenta de apoio ao raciocÃ­nio e Ã  produtividade**, e nÃ£o como fonte automÃ¡tica de verdade.

CÃ³digo-fonte, banco de dados, logs, documentaÃ§Ã£o oficial, Postman, comportamento do frontend e ambiente de produÃ§Ã£o foram considerados as fontes finais de validaÃ§Ã£o.

Quando uma resposta da IA entrava em conflito com essas evidÃªncias, a decisÃ£o era tomada com base no comportamento real do sistema.

---

# 17. Estrutura do RepositÃ³rio

Estrutura conceitual:

```text
Segunda-Chance/
â”‚
â”œâ”€â”€ README.md
â”œâ”€â”€ compose.yaml
â”‚
â”œâ”€â”€ backend/
â”‚   â”œâ”€â”€ Dockerfile
â”‚   â”œâ”€â”€ pom.xml
â”‚   â”œâ”€â”€ database/
â”‚   â””â”€â”€ src/
â”‚       â””â”€â”€ main/
â”‚           â”œâ”€â”€ java/
â”‚           â””â”€â”€ resources/
â”‚
â””â”€â”€ frontend/
    â”œâ”€â”€ package.json
    â”œâ”€â”€ angular.json
    â””â”€â”€ src/
```

O `README.md` da raiz Ã© o documento principal do repositÃ³rio e contÃ©m as informaÃ§Ãµes tÃ©cnicas e o DiÃ¡rio de Bordo da IA exigidos pelo edital.

---

# 18. ConsideraÃ§Ãµes Finais

O Segunda Chance foi desenvolvido como uma soluÃ§Ã£o full-stack real, evoluindo de um ambiente local para uma arquitetura publicada em serviÃ§os de nuvem.

A aplicaÃ§Ã£o integra:

```text
Angular
+
Angular Service Worker / PWA
+
Interface Mobile Responsiva
+
Spring Boot
+
API REST
+
JWT
+
JPA / Hibernate
+
TiDB Cloud
+
Docker
+
Render
+
Vercel
```

AlÃ©m da implementaÃ§Ã£o funcional, o projeto exigiu diagnÃ³stico de erros, integraÃ§Ã£o entre diferentes ambientes, configuraÃ§Ã£o de seguranÃ§a, persistÃªncia remota, deploy e validaÃ§Ã£o em produÃ§Ã£o.

A aplicaÃ§Ã£o publicada pode ser acessada sem que a mÃ¡quina de desenvolvimento permaneÃ§a ligada.

---

## Autor

**JoÃ£o Victor Martins Cid**

Projeto desenvolvido para o Processo Seletivo Vortex 2026 â€” Universidade de Fortaleza.

