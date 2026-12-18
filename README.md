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
| **Busca** | Procura pessoas e posts pelo texto. O histórico guarda as 10 últimas buscas que tiveram resultado. |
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