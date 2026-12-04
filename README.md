# Dupla: Vinícius Henrique e Samuel Pereira

## New Life

Aplicação web para organizar documentos de startups, desenvolvida com Spring Boot, Thymeleaf e PostgreSQL.

## Funcionalidades

- Cadastro, listagem, pesquisa, edição e exclusão de documentos.
- Cadastro de startups, usuários, categorias e tags.
- Vínculo de usuários com startups.
- Associação de múltiplas tags aos documentos.
- Validação de formulários e mensagens de sucesso ou erro.
- Persistência dos dados no PostgreSQL.

## Tecnologias

- Java 17 ou superior
- Spring Boot
- Spring Data JPA / Hibernate
- Thymeleaf
- Bean Validation
- Lombok
- PostgreSQL
- Flyway
- Maven

## Organização do projeto

| Pasta | Responsabilidade |
|---|---|
| `controller` | Requisições e navegação entre páginas |
| `service` | Regras de negócio e transações |
| `repository` | Acesso aos dados |
| `entity` | Entidades mapeadas para o banco |
| `model` | Objetos de formulário e filtro |
| `templates` | Páginas HTML |
| `static` | Estilos, imagens e JavaScript |
| `db/migration` | Migrações do banco de dados |

## Requisitos

- JDK 17 ou superior.
- PostgreSQL com um banco vazio chamado `new_life`.
- Maven Wrapper incluído no projeto.

## Configuração no IntelliJ

1. Recarregue o projeto Maven após abrir o `pom.xml`.
2. Em Run > Edit Configurations, selecione a execução de `NewLifeApplication`.
3. Em Modify options > Environment variables, adicione `DB_PASSWORD` com a senha
   do PostgreSQL. Salve somente na configuração local, sem compartilhar credenciais.
4. Os padrões são host `localhost`, porta `5432`, banco `new_life` e usuário `postgres`.
   Para alterar, configure `DB_URL` e `DB_USER` no mesmo local.
5. Execute a aplicação e abra `http://localhost:8081`.

Também é possível executar `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`)
com as mesmas variáveis de ambiente. O arquivo `.env` não é carregado automaticamente.

## Estrutura e dados

Flyway executa `src/main/resources/db/migration/V1__estrutura_inicial.sql` na primeira
inicialização. A migration cria as oito tabelas do domínio, sem inserts. O Hibernate
usa `ddl-auto=validate` para conferir os mapeamentos, sem criar ou alterar tabelas.
Não execute o DDL manualmente antes da primeira inicialização. Migrations aplicadas
não devem ser editadas: mudanças posteriores precisam de uma nova versão.

A migration foi baseada no DDL já integrado à branch `main`. Usa
`TIMESTAMP WITH TIME ZONE`, equivalente a `TIMESTAMPTZ` no PostgreSQL. A transação
é controlada pelo Flyway, por isso o arquivo não contém `BEGIN`/`COMMIT` explícitos.

## Primeiro uso

A página pública `/` apresenta a plataforma e oferece **Entrar** e **Criar conta**. Ao concluir o cadastro, a pessoa entra automaticamente no painel `/inicio`. Uma conta nova pode usar o painel imediatamente e aguarda o vínculo do administrador para acessar documentos de uma startup.

Configure `NEWLIFE_ADMIN_EMAIL` com o e-mail de uma conta administrativa sob seu controle. Se essa conta ainda não existir, configure também `NEWLIFE_ADMIN_PASSWORD` ao iniciar para criá-la e remova a senha inicial do ambiente depois. O cadastro público reserva o endereço administrativo configurado.

Apenas o administrador gerencia usuários e vínculos. Para acessar documentos, inclusive como administrador, a conta precisa estar vinculada à startup. Cada documento permanece na startup de origem. Autores de registros antigos sem identificação aparecem como “Autoria não registrada”.

1. Abra `/cadastros` e crie uma startup, um usuário e uma categoria.
2. Na mesma página, vincule o usuário à startup.
3. Abra `/documentos/novo` e selecione os cadastros existentes.
4. Cadastre, edite ou exclua documentos em `/documentos`.
5. Reinicie a aplicação e confira que os registros continuam disponíveis.

As senhas cadastradas são armazenadas como hashes BCrypt. O cadastro de usuários
não implementa login ou controle de acesso. A aplicação ainda não possui autenticação.

## Persistência

O pacote `entity` contém os mapeamentos JPA com Lombok. `StartupUsuarioId` representa
a chave composta. `Documento.responsavel` aponta para o vínculo entre usuário e startup.
O pacote `repository` contém interfaces Spring Data JPA para as oito entidades.
Os controllers chamam `DocumentoService` e `CadastrosService`. Os serviços coordenam
os repositories, verificam vínculos e duplicidades e normalizam os dados. As gravações
usam `@Transactional`; falhas de integridade são convertidas em `RegraNegocioException`
e a transação é revertida antes de o controller apresentar o erro.
Os serviços não recebem `Model` ou `BindingResult`, nem retornam nomes de templates.
Não existe mais lista de documentos em memória.

As associações necessárias às telas são carregadas por `@EntityGraph`. O Open Session
in View está desativado. Datas são preenchidas por `@PrePersist` quando não informadas.
A exclusão de um documento com comentários, versões ou histórico é bloqueada e retorna
uma mensagem de erro, preservando os registros relacionados.

Os formulários usam Bean Validation (`@NotBlank`, `@Size`, `@Email`, `@NotNull`,
`@Positive` e `@Pattern`). Os controllers recebem `@Valid` seguido de `BindingResult`.
Quando há erro, retornam o formulário na mesma requisição, com mensagens junto aos
campos e preservação dos dados e opções. A senha nunca é preenchida na resposta.
Referências inexistentes e duplicidades também são apresentadas no campo correspondente.
O CNPJ opcional tem limite de tamanho; ainda não há validação de dígitos verificadores.
O limite de 72 bytes UTF-8 do BCrypt é verificado além do tamanho em caracteres.

O cadastro aceita um PDF opcional de até 5 MB, salvo no PostgreSQL e disponível para download nos detalhes. Na edição, enviar outro PDF arquiva o anterior para download. Os detalhes exibem as mudanças de status e permitem registrar comentários com autoria atribuída à conta conectada.

A página Minhas startups abre os documentos de cada vínculo. O filtro por startup pode ser combinado com a busca e o status. Nos detalhes, análises concluídas pelo Gemini ficam disponíveis para consulta com data, nome e versão do PDF, inclusive após a substituição do arquivo.

## Testes

Execute `./mvnw test` (Windows: `.\mvnw.cmd test`). O perfil `test` usa um banco H2
em memória, executa a mesma migration e valida os mapeamentos. Não usa a senha nem
os dados do banco de desenvolvimento. Os testes verificam cadastros auxiliares,
relacionamentos, CRUD HTTP, leitura em outra sessão JPA, restrições e feedback.

O mesmo teste pode ser executado contra um PostgreSQL descartável cujo banco se
chame `newlife_test`, sobrescrevendo as propriedades `spring.datasource` via Maven.
Os testes apagam os dados desse banco antes do cenário; nunca aponte testes para
um banco com dados que precisam ser preservados.

### Tags dos documentos

Tags permitem classificar documentos com múltiplos marcadores, como Urgente e Interno.
Cadastre as tags em `/cadastros` e selecione-as no formulário de criação ou edição.
As seleções aparecem nos detalhes e podem ser removidas desmarcando as opções.

`Documento.tags` usa `@ManyToMany` e `@JoinTable` com a tabela `documento_tag`.
A migração `V2__tags_documentos.sql` cria as novas tabelas sem alterar a V1.
Não há cascata de remoção: excluir um documento remove seus vínculos, preservando
as tags usadas por outros documentos. O Service verifica se os IDs enviados existem.

## Preparação para produção (aulas 17 a 20)

1. **Build fora da IDE.** Com o JDK 17 ou superior, execute `.\mvnw.cmd clean package` (Linux: `./mvnw clean package`). Com o PostgreSQL disponível e as variáveis do banco configuradas, execute `java -jar target/new-life-0.0.1-SNAPSHOT.jar`. O padrão local é a porta 8081. Use `SPRING_PROFILES_ACTIVE=dev` para desenvolvimento e `prod` no serviço HTTPS. O perfil de teste usa H2. O Flyway aplica as migrações em ordem e o Hibernate valida o esquema.
2. **Imagem Docker.** Na raiz, execute `docker build -t new-life:local .`. O primeiro estágio executa os testes e gera o JAR. O segundo executa o JAR com Java 17 em um usuário sem privilégios.
3. **Compose e Neon.** No Neon, crie um projeto PostgreSQL para a aplicação. Em *Connect*, obtenha host, banco, usuário e senha. Copie `.env.example` para `.env.dev` e preencha a URL no formato `jdbc:postgresql://HOST/BANCO?sslmode=require`, com usuário e senha nas variáveis separadas. Configure também o administrador e a chave do Gemini para testar o fluxo completo. Suba com `docker compose --env-file .env.dev up --build -d`, confira `docker compose --env-file .env.dev logs app` e abra http://localhost:8081/health. Para encerrar, execute `docker compose --env-file .env.dev down`. O banco permanece no Neon.
4. **Render e deploy automático.** Após enviar a preparação para a branch escolhida, crie um Web Service no Render, conecte o repositório e selecione `develop` para esta avaliação. Escolha Docker, Dockerfile na raiz e health check `/health`. Configure `SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `DB_USER`, `DB_PASSWORD`, `NEWLIFE_ADMIN_EMAIL`, a senha inicial se necessária e `GEMINI_API_KEY` no painel do serviço. O app lê a porta de `PORT`. Revise o plano antes de criar o serviço. Ative o deploy automático após os commits da branch. O build Docker falha se os testes falharem.
5. **Aceite da AV3.** Na URL pública, confira o health check (200 e UP), landing page, cadastro, login, vínculo com startup, CRUD, validações, upload, download e análise de um PDF de teste. Faça novo deploy e confira a persistência dos dados e o histórico no Neon. Registre a URL pública e o commit validado após esse teste.
