# Foco nos Estudos — Back-end

API REST do **Foco nos Estudos**, uma plataforma de organização acadêmica para gerenciamento de matérias, tarefas, prazos e acompanhamento do progresso. Desenvolvida com **Java 21 e Spring Boot**, a API centraliza as regras de negócio, a autenticação e a persistência dos dados.

Este repositório trabalha em conjunto com o front-end em React e TypeScript.

## Funcionalidades

### Autenticação e segurança
- Cadastro de usuários e login por e-mail e senha.
- Hash de senhas utilizando BCrypt.
- Geração e validação de tokens JWT.
- API stateless com Spring Security.
- Proteção dos endpoints que exigem autenticação.
- Associação das matérias e tarefas ao usuário autenticado, impedindo acesso aos dados de outras contas.

### Matérias
- Cadastro, listagem, consulta, atualização e exclusão.
- Validação de nomes duplicados para o mesmo usuário.
- Limite de até 100 matérias por usuário.
- Impedimento de exclusão de matérias que ainda possuem tarefas vinculadas.
- Retorno de indicadores de tarefas totais e pendentes por matéria.

### Tarefas
- Criação, listagem, consulta, atualização e exclusão.
- Associação obrigatória a uma matéria pertencente ao usuário autenticado.
- Definição de título, descrição, prazo, prioridade e status.
- Atualização específica do status por endpoint <code>PATCH</code>.
- Filtros opcionais por matéria, status, prioridade, intervalo de datas e tarefas atrasadas.
- Consultas específicas para tarefas do dia e próximos prazos.

### Resumos
- Quantidade total de tarefas.
- Contagem por status: pendentes, em andamento e concluídas.
- Identificação de tarefas atrasadas.
- Resumo semanal das atividades, considerando a semana de segunda-feira a domingo.

## Regras de negócio

As validações são aplicadas na API, independentemente da interface utilizada.

- Uma matéria não pode ter nome duplicado para o mesmo usuário; a comparação normaliza diferenças de maiúsculas, acentos e espaços.
- Cada usuário pode cadastrar até 100 matérias.
- Uma matéria não pode ser excluída enquanto possuir tarefas associadas.
- Uma tarefa precisa estar vinculada a uma matéria do próprio usuário.
- Não é permitido criar tarefas duplicadas com o mesmo título e prazo dentro da mesma matéria.
- Uma nova tarefa não pode ser criada com status <code>CONCLUIDA</code>.
- Tarefas concluídas precisam ser reabertas para que seus demais dados sejam editados.
- Prazos novos não podem estar no passado e são limitados a até 10 anos a partir da data atual.
- Os filtros de período validam se a data inicial não é posterior à data final.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 21 | Linguagem da aplicação |
| Spring Boot 3.3.5 | Base da aplicação |
| Spring Web | Endpoints REST |
| Spring Security | Autenticação e autorização |
| Spring Data JPA | Persistência e consultas |
| Hibernate | Mapeamento objeto-relacional |
| MySQL | Banco de dados principal |
| H2 | Banco em memória para testes |
| JJWT 0.12.6 | Criação e validação de JWT |
| BCrypt | Hash de senhas |
| Bean Validation | Validação dos dados de entrada |
| Lombok | Redução de código repetitivo |
| Maven | Dependências, testes e build |
| JUnit e Mockito | Testes automatizados |

## Arquitetura

A API segue uma arquitetura em camadas para separar as responsabilidades:

~~~text
Cliente (Front-end)
       |
       v
    Controllers       Recebem as requisições HTTP
       |
       v
     Services         Aplicam as regras de negócio
       |
       v
   Repositories       Consultam e persistem os dados
       |
       v
  Spring Data JPA
       |
       v
      MySQL
~~~

Outros componentes dão suporte à aplicação:

~~~text
config/       Configurações de CORS, segurança e relógio
database/     Entidades e repositórios
dto/          Objetos de entrada e saída da API
enums/        Status e prioridades
exception/    Exceções de domínio
handler/      Tratamento global de erros
security/     Filtro e serviço JWT
service/      Serviços e regras de negócio
util/         Regras e utilitários compartilhados
~~~

## Endpoints

A URL-base local é:

~~~text
http://localhost:8080/api
~~~

Os endpoints abaixo, exceto cadastro e login, exigem autenticação JWT.

### Autenticação

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| <code>POST</code> | <code>/auth/cadastro</code> | Cadastra um usuário | Público |
| <code>POST</code> | <code>/auth/login</code> | Autentica e retorna o token | Público |

Exemplo de cadastro:

~~~json
{
  "nome": "Maria da Silva",
  "email": "maria@exemplo.com",
  "senha": "Senha123"
}
~~~

A resposta de autenticação inclui <code>token</code>, <code>tipo</code>, <code>usuarioId</code> e <code>nome</code>.

### Matérias

| Método | Endpoint | Descrição |
|---|---|---|
| <code>POST</code> | <code>/materias</code> | Cadastra uma matéria |
| <code>GET</code> | <code>/materias</code> | Lista as matérias do usuário |
| <code>GET</code> | <code>/materias/{id}</code> | Consulta uma matéria |
| <code>PUT</code> | <code>/materias/{id}</code> | Atualiza uma matéria |
| <code>DELETE</code> | <code>/materias/{id}</code> | Exclui uma matéria, se não possuir tarefas |

### Tarefas

| Método | Endpoint | Descrição |
|---|---|---|
| <code>POST</code> | <code>/tarefas</code> | Cria uma tarefa |
| <code>GET</code> | <code>/tarefas</code> | Lista tarefas, com filtros opcionais |
| <code>GET</code> | <code>/tarefas/hoje</code> | Consulta tarefas com prazo para hoje e tarefas atrasadas ainda abertas |
| <code>GET</code> | <code>/tarefas/proximos-prazos</code> | Consulta tarefas abertas com prazos futuros |
| <code>GET</code> | <code>/tarefas/{id}</code> | Consulta uma tarefa |
| <code>PUT</code> | <code>/tarefas/{id}</code> | Atualiza uma tarefa |
| <code>PATCH</code> | <code>/tarefas/{id}/status</code> | Atualiza somente o status |
| <code>DELETE</code> | <code>/tarefas/{id}</code> | Exclui uma tarefa |

O endpoint <code>GET /tarefas</code> aceita os seguintes parâmetros opcionais:

| Parâmetro | Descrição |
|---|---|
| <code>materiaId</code> | Filtra por matéria |
| <code>status</code> | <code>PENDENTE</code>, <code>EM_ANDAMENTO</code> ou <code>CONCLUIDA</code> |
| <code>prioridade</code> | <code>BAIXA</code>, <code>MEDIA</code> ou <code>ALTA</code> |
| <code>de</code> | Data/hora inicial no formato ISO <code>yyyy-MM-dd'T'HH:mm:ss</code> |
| <code>ate</code> | Data/hora final no formato ISO <code>yyyy-MM-dd'T'HH:mm:ss</code> |
| <code>atrasadas</code> | Quando <code>true</code>, retorna somente tarefas atrasadas |

Exemplo:

~~~http
GET /api/tarefas?status=PENDENTE&prioridade=ALTA&atrasadas=true
~~~

O endpoint de próximos prazos aceita <code>dias</code> (padrão <code>7</code>, máximo <code>90</code>):

~~~http
GET /api/tarefas/proximos-prazos?dias=7
~~~

Exemplo de criação de tarefa:

~~~json
{
  "titulo": "Entregar lista de exercícios",
  "descricao": "Resolver os exercícios da unidade 2",
  "dataPrazo": "2026-12-20",
  "status": "PENDENTE",
  "prioridade": "ALTA",
  "materiaId": 1
}
~~~

### Resumos

| Método | Endpoint | Descrição |
|---|---|---|
| <code>GET</code> | <code>/resumo</code> | Retorna indicadores gerais |
| <code>GET</code> | <code>/resumo/semanal</code> | Retorna o resumo da semana atual |
| <code>GET</code> | <code>/resumo/semana</code> | Alias para o resumo semanal |

## Autenticação das requisições

Após o login, envie o token retornado no cabeçalho das requisições protegidas:

~~~http
Authorization: Bearer SEU_TOKEN_JWT
~~~

O token tem validade configurada em **3.600 segundos (1 hora)**. Quando ausente, inválido ou expirado, a API responde com <code>401 Unauthorized</code>.

## Respostas de erro

A API utiliza tratamento global para padronizar erros. Entre os principais códigos:

| Código | Significado |
|---|---|
| <code>400 Bad Request</code> | Dados enviados inválidos ou violação de validação |
| <code>401 Unauthorized</code> | Token ausente, inválido ou expirado |
| <code>404 Not Found</code> | Recurso não encontrado ou que não pertence ao usuário autenticado |
| <code>409 Conflict</code> | Conflito com uma regra de negócio, como duplicidade ou exclusão não permitida |

## Como executar localmente

### Pré-requisitos
- JDK 21.
- MySQL Server.
- Git.

### 1. Clone o repositório

~~~bash
git clone https://github.com/devEduLucas/Foco_Estudos_BackEnd.git
cd Foco_Estudos_BackEnd
~~~

### 2. Crie o banco de dados

No MySQL, execute:

~~~sql
CREATE DATABASE focoestudos;
~~~

A URL JDBC local está configurada em <code>src/main/resources/application.yaml</code> como:

~~~text
jdbc:mysql://localhost:3306/focoestudos
~~~

Se o MySQL estiver em outro host, porta ou utilizar outro nome de banco, ajuste a propriedade <code>spring.datasource.url</code> nesse arquivo. **A configuração atual não lê uma variável <code>DB_URL</code>.**

### 3. Configure as variáveis de ambiente

A aplicação utiliza <code>DB_USER</code>, <code>DB_PASSWORD</code> e <code>JWT_SECRET</code>.

No PowerShell:

~~~powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "SUA_SENHA_MYSQL"
$env:JWT_SECRET = "SUBSTITUA_POR_UMA_CHAVE_ALEATORIA_COM_PELO_MENOS_32_BYTES"
~~~

O segredo JWT deve ter pelo menos 32 bytes. Use um valor aleatório e mantenha-o privado. Não o compartilhe nem o envie ao repositório.

As origens CORS permitidas estão configuradas em <code>app.cors.allowed-origins</code> no <code>application.yaml</code>. Por padrão, o projeto permite <code>http://localhost:3000</code> e <code>http://localhost:5173</code>. Ao utilizar outro endereço de front-end, atualize essa configuração.

### 4. Execute a API

No Windows:

~~~powershell
.\mvnw.cmd spring-boot:run
~~~

No Linux/macOS:

~~~bash
./mvnw spring-boot:run
~~~

A API ficará disponível em:

~~~text
http://localhost:8080/api
~~~

O Hibernate está configurado com <code>ddl-auto: update</code>, portanto atualiza o esquema das entidades ao iniciar a aplicação. Para ambientes de produção, avalie o uso de migrações versionadas e uma estratégia explícita de evolução do banco.

### 5. Execute os testes

No Windows:

~~~powershell
.\mvnw.cmd test
~~~

No Linux/macOS:

~~~bash
./mvnw test
~~~

Os testes utilizam o H2 em memória por meio do perfil de testes, sem exigir que o MySQL esteja em execução.

## Qualidade e automação

O repositório possui workflow do GitHub Actions que executa <code>./mvnw clean verify</code> com Java 21 em pushes e pull requests direcionados à <code>main</code>. O processo executa os testes automatizados e verifica o build.

---

Desenvolvido por **Eduardo Lucas**.

[GitHub](https://github.com/devEduLucas)

**Front-end:** https://github.com/devEduLucas/Foco_Estudos_FrontEnd
