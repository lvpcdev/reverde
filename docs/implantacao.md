# IMPLANTAÇÃO

## 4. Ambiente de execução e instruções para configurar, executar e demonstrar

### Diagrama UML de implantação

`docs/uml/Diagrama UML Reverde.png`: o navegador do usuário acessa o servidor da aplicação (Java 21 / Spring Boot 3.3.4) por HTTP para as páginas estáticas e por HTTP/REST (JSON, JWT) para a API; a aplicação se conecta por JDBC ao servidor PostgreSQL.

### Requisitos

- JDK 21
- PostgreSQL (banco vazio criado previamente, por exemplo `reverde`)
- Navegador atual (Chrome, Edge ou Firefox)
- Não é preciso instalar Maven: o projeto traz o wrapper (`mvnw`).

### Configuração

A aplicação lê as configurações de variáveis de ambiente (`src/main/resources/application.properties`):

| Variável | Uso | Exemplo |
|---|---|---|
| `DB_URL` | URL JDBC do banco | `jdbc:postgresql://localhost:5432/reverde` |
| `DB_USERNAME` | usuário do banco | `postgres` |
| `DB_PASSWORD` | senha do banco | `********` |
| `ADMIN_CPF` | CPF do administrador inicial | `<CPF válido>` |
| `ADMIN_NOME` | nome do administrador inicial | `Administrador` |
| `ADMIN_SENHA` | senha do administrador inicial | `********` |
| `JWT_SECRET` | segredo de assinatura do JWT (longo e aleatório) | `********` |

As tabelas são criadas automaticamente na primeira execução (`ddl-auto=update`), e o administrador inicial é criado no primeiro início.

### Execução

Linux/macOS (bash):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/reverde
export DB_USERNAME=postgres
export DB_PASSWORD=sua_senha
export ADMIN_CPF=<cpf> ADMIN_NOME=Administrador ADMIN_SENHA=<senha>
export JWT_SECRET=<segredo_longo>
./mvnw spring-boot:run
```

Windows (PowerShell): usar `$env:DB_URL="..."` para cada variável e `.\mvnw.cmd spring-boot:run`.

Com a aplicação no ar, abra `http://localhost:8080`.

### Demonstração

1. Entre com o administrador (CPF e senha configurados) e cadastre um **resíduo** e um **ponto de coleta**.
2. Saia e cadastre-se como **cliente**; entre e registre uma **solicitação**, escolhendo o ponto e informando os itens. O status inicial é **Pendente** (Meus pedidos).
3. Como administrador, **agende** o pedido e depois **conclua**, vinculando cada item a um resíduo. Confira que o **estoque** do resíduo aumentou.
4. Registre uma **baixa de estoque** com observação, **aprove** e verifique a redução; **cancele** a baixa aprovada e verifique que o estoque voltou.
5. Tente mudar o status de um pedido cancelado: o sistema recusa (rejeição da RN17).

### Observações

- Os testes automatizados rodam com `./mvnw test`.
- Para recomeçar do zero, apague e recrie o banco.