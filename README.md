# Portaria · Gestão de encomendas

Sistema de encomendas condominiais com React, Vite, Java 21 LTS, Spring Boot e PostgreSQL. O backend emite os JWTs e aplica as permissões de portaria, morador e administração.

## Configuração do banco

O Spring Boot lê as variáveis de ambiente ou o arquivo `backend/.env.local`. Use `.env.example` como referência. A URL JDBC da aplicação usa o endpoint pooled do Neon. Configure a conexão direta separadamente para o Flyway. Os usuários e senhas do banco ficam somente no backend.

O segredo `PORTARIA_JWT_SECRET` deve ser uma chave aleatória de pelo menos 32 bytes codificada em Base64. Mantenha o arquivo local e o segredo fora do controle de versão e use HTTPS ao publicar a aplicação.

As tabelas de domínio são `unidade`, `usuario`, `vinculo`, `encomenda`, `evento` e `notificacao`. Para aplicar a migração em um banco novo, inicie o backend com `PORTARIA_MIGRATE=true` e a conexão direta configurada. O Flyway registra a versão aplicada em `flyway_schema_history`. Para a execução normal, use `PORTARIA_MIGRATE=false`.

## Executar

Pré-requisitos locais: JDK 21 LTS, Maven 3.9, Node.js 22 e npm. Configure o JAVA_HOME do Maven para o JDK 21.

No IntelliJ IDEA, importe o arquivo `backend/pom.xml` como projeto Maven. Em **Project Structure**, selecione o JDK 21 como **Project SDK**. Se o projeto já estiver aberto, use **Reload All Maven Projects**. No ambiente Windows configurado, o JDK está em `C:\Program Files\Java\jdk-21`.

A partir da raiz, inicie o backend:

```sh
cd backend
mvn spring-boot:run
```

Em outro terminal, a partir da raiz, inicie o frontend:

```sh
cd frontend
npm ci
npm run dev
```

Abra [http://localhost:5173](http://localhost:5173). O Vite encaminha `/api` ao Spring Boot em `127.0.0.1:8080`.

O endpoint `POST /api/login` recebe `username` e `password` em JSON. O React envia o JWT no cabeçalho `Authorization: Bearer …` e usa `sessionStorage` para manter o login ao recarregar a aba. O token expira após 30 minutos e a saída remove a cópia salva nessa aba.

## Contas de teste no Neon

As contas estão cadastradas em **sistema-encomenda → production → neondb**. Inicie o backend normalmente com a configuração desse banco em `backend/.env.local`.

| Perfil | Usuário | Senha | Fluxo para testar |
| --- | --- | --- | --- |
| Porteiro (`PORTARIA`) | `porteiro.teste` | `d4nLwvtvmiX4rnTnW96mqWbL49w` | Registrar encomendas, consultar pendências e confirmar retirada, devolução ou cancelamento. |
| Morador (`MORADOR`) | `morador.teste` | `eAdVo_StdXhHLyqxox6hV6aKbmc` | Acompanhar as próprias encomendas na unidade ativa `TESTE-101` e ler notificações. |
| Síndico (`ADMIN`) | `sindico.teste` | `e38g0r4sXQL6bkxkUq7Ue_xLoik` | Consultar encomendas e seu histórico de movimentação. |

1. Entre como **porteiro** e registre uma encomenda para **TESTE-101 / Morador de Teste**.
2. Entre como **morador**, confira a encomenda em **Minhas encomendas** e marque o aviso de recebimento como lido em **Notificações**.
3. Volte ao perfil de **porteiro**, abra o detalhe da encomenda e confirme a retirada com o nome de quem a retirou. Para testar devolução e cancelamento, use outros registros pendentes.
4. Entre como **síndico** e consulte o **Histórico** para conferir a situação, as datas e os responsáveis.

## Dados de demonstração em um banco separado

Para usar as contas fictícias, selecione um banco de desenvolvimento sem usuários e execute o backend com `SPRING_PROFILES_ACTIVE=demo` e `PORTARIA_DEMO_PASSWORD` definida. A inicialização cria as contas `portaria`, `morador`, `paulo` e `admin`, todas com a senha fornecida. O frontend exibe os nomes dessas contas na tela de login quando iniciado com `VITE_DEMO=true`.

1. Entre como **portaria**, registre uma encomenda para **B-203 / Maria Silva** e confira o histórico do recebimento.
2. Entre como **morador**, abra **Notificações** e marque o aviso de recebimento como lido.
3. Volte à **portaria** e confirme a retirada, identificando a pessoa que retirou.
4. Entre como **admin** e consulte os eventos da encomenda no **Histórico**.

## Estrutura

- `frontend/src/pages` contém a tela de login e o painel. Os formulários, a tabela de encomendas e a caixa de notificações ficam em `components`. A comunicação HTTP e o armazenamento do token ficam em `services`.
- `frontend/src/hooks/usePainel.js` concentra estado, filtros e ações do painel. Menu, cabeçalho e indicadores ficam em `components/painel`.
- `backend/src/main/java/br/edu/portaria` contém `controller`, `service`, `repository`, `entity`, `dto`, `security` e `config`. As transações de negócio ficam nos serviços e os repositórios usam Spring JDBC.
- `backend/src/main/resources/db/migration` reúne as migrações versionadas pelo Flyway.
- [Requisitos.md](Requisitos.md) reúne os casos de uso, a matriz GUT, os protótipos e o modelo de domínio.

Para compilar, execute `mvn package` em `backend` e `npm run build` em `frontend`.

Com o JAR compilado, execute `java -jar target/portaria-1.1.0.jar` a partir de `backend` para carregar sua configuração local.
