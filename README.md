# DailyStudy

A DailyStudy é uma rede social para compartilharmos nossos estudos diários: publicamos o que aprendemos, com imagens se quisermos, comentamos, curtimos e encontramos pessoas e posts pela busca. A intenção do projeto é ajudarmos uns aos outros, contar o que estudamos, o problema que resolvemos ou em que travamos, comentar outra resolução, dicas de estudos.

## O que a DailyStudy faz

| Área | O que a pessoa faz |
|---|---|
| **Conta** | Cria a conta com username, e-mail e senha e entra com e-mail e senha. |
| **Feed** | Vê os posts de todos os usuários, dos mais recentes para os mais antigos. |
| **Posts** | Publica um texto de até 500 caracteres, com opção de imagem, e edita ou exclui os próprios posts. |
| **Imagens** | Envia imagens PNG, JPEG, GIF ou WebP de até 5 MB. |
| **Comentários** | Comenta em um post (até 500 caracteres, com opção de imagem) e edita ou exclui os próprios comentários. |
| **Curtidas** | Curte um post e, ao curtir de novo, desfaz a curtida. |
| **Busca** | Procura pessoas e posts pelo texto. O histórico mostra as 10 últimas buscas que tiveram resultado. |
| **Perfil** | Personaliza foto, banner, cargo e bio, e vê o perfil dos outros usuários pelo username. |

## Tecnologias

As versões abaixo são só as principais. As exatas estão no `pom.xml` e nos arquivos do Docker Compose.

### Backend

- **Java 17** — linguagem do backend.
- **Spring Boot 4** — base da API REST. As bibliotecas do ecossistema Spring abaixo usam a versão definida por ele.
- **Spring Security + JWT (java-jwt 4)** — as rotas exigem login com token, exceto registro e login.
- **Spring Data JPA** — acesso ao Postgres, onde ficam usuários e histórico de busca.
- **Spring Data MongoDB** — acesso ao Mongo, onde ficam posts (comentário também é um post), curtidas e índice de busca.
- **Bean Validation** — valida os dados que chegam, inclusive a URL da imagem, com a anotação `@ImagemSegura`.
- **bucket4j 8** — limita as tentativas de login e de registro por IP.
- **OCI Java SDK 3** — envia as imagens para o Object Storage da Oracle.
- **Actuator** — endpoint de saúde que o Docker usa para saber se o backend subiu.
- **Maven 3.9** — build e dependências, com o wrapper `mvnw` no repositório.
- **JUnit e Mockito** — testes automatizados.

### Frontend

- **HTML, CSS e JavaScript puros** — sem framework e sem etapa de build.

### Dados

- **PostgreSQL 17** — banco relacional, para os usuários e o histórico de busca.
- **MongoDB 7** — banco de documentos, para posts, curtidas e o índice de busca.

### Infraestrutura

- **Docker Compose** — sobe bancos, backend e nginx juntos.
- **nginx 1.27** — serve o frontend, encaminha `/api` para o backend, cuida do HTTPS e limita requisições.
- **certbot** — emite e renova o certificado HTTPS.
- **Oracle Cloud Object Storage** — guarda as imagens enviadas.

## Arquitetura

O navegador sempre fala primeiro com o nginx, que cuida do HTTPS, entrega o frontend estático e encaminha as chamadas de `/api` para o backend. O backend guarda os usuários no PostgreSQL e os posts no MongoDB, e valida cada imagem antes de enviá-la ao Object Storage; depois disso, o navegador exibe a imagem direto pela URL pública do bucket.

```mermaid
%%{init: {"flowchart": {"curve": "step"}}}%%
flowchart LR
    navegador[Navegador]
    nginx[nginx]
    front[Frontend estático]
    backend[Backend]
    pg[(PostgreSQL)]
    mongo[(MongoDB)]
    oci[Object Storage OCI]

    navegador -->|HTTPS| nginx
    nginx --> front
    nginx -->|HTTP| backend
    backend --> pg
    backend --> mongo
    backend -->|valida e envia a imagem| oci
    navegador -.->|exibe a imagem pela URL pública| oci
```

## Estrutura de pastas

```
Backend/                       API em Spring Boot
  Dockerfile                   imagem do backend
  pom.xml                      dependências e versões
  src/
    main/
      java/com/dailystudy/backend/
        config/                segurança, rate limit, logs e cliente do Object Storage
        controller/            rotas da API: usuários, posts, busca e imagens
        dto/                   objetos que entram e saem da API
        exception/             exceções próprias e handler global de erros
        model/                 entidades do Postgres e documentos do Mongo
        repository/            acesso aos bancos
        service/               regras de negócio
        util/                  validação de imagem, cursor, normalização e tokenização
        validation/            anotação @ImagemSegura e seu validador
      resources/               application.properties
    test/                      testes e imagens usadas neles

Frontend/                      HTML, CSS e JS puros, sem build
  html/                        login, registro e home
  css/                         estilos
  js/                          lógica das telas

nginx/
  dev/nginx.conf               configuração de desenvolvimento
  prod/nginx.conf              configuração de produção
  DockerFile                   imagem do nginx

mongo-init/                    cria o usuário da aplicação no Mongo
docker-compose.yml             serviços base
docker-compose.override.yml    ajustes de desenvolvimento
docker-compose.prod.yml        ajustes de produção
.env.example                   modelo das variáveis de ambiente
```

## Modelo de dados

Usamos dois bancos de propósito, para aprender bancos relacionais e não relacionais: o PostgreSQL guarda os usuários e o histórico de busca, e o MongoDB guarda os posts, as curtidas e o índice da busca.

### PostgreSQL

```mermaid
erDiagram
    USUARIOS ||--o{ HISTORICO_BUSCA : "usuario_id"
    USUARIOS {
        bigint id PK
        string username UK
        string email UK
        string senha
        text img_perfil
        text banner_perfil
        string cargo "até 60"
        string bio "até 200"
        string role "ADM ou USER"
    }
    HISTORICO_BUSCA {
        bigint id PK
        bigint usuario_id "único com termo"
        string termo "até 100"
        datetime data_busca
    }
```

### MongoDB

```mermaid
erDiagram
    POSTS ||--o{ CURTIDA : "postId"
    POSTS {
        string id PK
        string content
        string mediaUrl
        long autorId
        string comentPostId "vazio no post, id do post no comentário"
        instant dataCriacao
        instant dataEdicao
    }
    CURTIDA {
        string id PK
        string postId "único com autorId"
        long autorId
        datetime dataCriacao
    }
    INDICE_BUSCA {
        string id PK
        string termo
        string tipo "USUARIO, POST ou COMENTARIO"
        string refId
        string campo "USERNAME, CONTEUDO, CARGO ou BIO"
        datetime atualizadoEm
    }
```

### Índices do MongoDB

| Coleção | Índice | Para quê |
|---|---|---|
| `posts` | `comentPostId`, `dataCriacao` (desc), `_id` (desc) | feed paginado por cursor |
| `posts` | `autorId`, `dataCriacao` (desc) | posts de um autor, do mais recente para o mais antigo |
| `curtida` | `postId`, `autorId` (único) | uma curtida por pessoa em cada post |
| `indice_busca` | `termo`, `campo`, `refId` (único) | o mesmo termo no mesmo campo da mesma pessoa ou post não se repete |
| `indice_busca` | `refId` | apagar as entradas de um post ou usuário ao reindexar |

## Upload de imagens

As imagens não vão direto do navegador para o bucket: elas passam pelo backend, que confere cada arquivo antes de guardá-lo no Object Storage. Assim ninguém sobe um arquivo enorme para encher o bucket, nem um arquivo que não é imagem com o nome trocado.

O tipo é conferido pelos primeiros bytes do arquivo, e não pela extensão nem pelo `Content-Type`, porque os dois vêm do cliente e qualquer pessoa consegue alterá-los. O banco guarda só a URL da imagem, e o backend confere essa URL de novo ao salvar um post, um comentário ou o perfil: ela precisa ser do nosso bucket. Depois disso, o navegador exibe a imagem direto pela URL pública.

```mermaid
flowchart TD
    envia[Navegador envia a imagem]
    confere{Backend confere o arquivo}
    recusa[Arquivo recusado]
    guarda[Object Storage guarda a imagem]
    url[Backend devolve a URL pública]
    post[Post salva só a URL]
    exibe[Navegador exibe pela URL]

    envia --> confere
    confere -->|é imagem válida| guarda
    confere -->|não é| recusa
    guarda --> url
    url --> post
    post --> exibe
```

## Testes

Os testes do backend ficam em `Backend/src/test` e usam JUnit 5 e Mockito. Eles cobrem a validação de imagens, o tratamento de erros, os serviços de posts e de upload e os controllers, que são testados com `@WebMvcTest`, carregando só a camada web.

O `contextLoads` é a exceção: ele sobe a aplicação inteira, então precisa dos bancos, das variáveis de ambiente e da configuração do Object Storage. Sem isso ele falha, e isso não significa que os outros testes estejam quebrados. O build da imagem Docker pula os testes (`-DskipTests`).

## Deploy e rollback

Não temos CI/CD: um merge não faz deploy. O deploy é manual e anda em um só sentido, da nossa máquina para a produção, e nada é editado direto na VM.

```mermaid
flowchart LR
    dev[Máquina de dev] -->|push| develop
    develop -->|PR| release
    release -->|git pull| vm[VM de produção]
    vm -->|docker compose up -d --build| app[Serviços atualizados]
```

O frontend vai dentro da imagem do nginx, então uma mudança em HTML, CSS, JS ou no `nginx.conf` pede rebuild do `nginx`, e uma mudança no backend pede rebuild do `backend`. Antes de mexer em dados de produção, fazemos backup.

Para voltar uma versão, revertemos o commit ou o PR no repositório, fazemos `git pull` na VM e reconstruímos os serviços afetados. A tag `pre-oci-prod` marca a versão de antes da migração das imagens para o Object Storage.

## Licença

Projeto de estudos, ainda sem licença definida. Enquanto isso, todos os direitos são reservados: leia, estude e aprenda à vontade, mas fale com a gente antes de reutilizar o conteúdo ou o código em outro lugar.