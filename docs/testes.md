# TESTES

## 3. Teste do fluxo principal: um cenário de sucesso e um de rejeição por regra de negócio

Os cenários abaixo foram executados contra a aplicação em execução (ver `docs/implantacao.md`), usando a API REST. A tabela resumida está em `docs/pdf/tabela_SucessoRejeicao.pdf`.

### Cenário de sucesso: concluir um pedido e aumentar o estoque

| Item | Descrição |
|---|---|
| Regras | RN09, RN16, RN17, RN18, RN26 |
| Preparação | Administrador autenticado; resíduo "Notebook" criado (estoque 0); ponto de coleta ativo; cliente cadastrado e autenticado. |
| Ação | 1. O cliente cria o pedido (2 itens). 2. A equipe muda para AGENDADO. 3. A equipe conclui informando o resíduo de cada item. |
| Critério de aceitação | O pedido nasce PENDENTE (201); passa a AGENDADO e depois a CONCLUIDO; o estoque do resíduo sobe exatamente a soma das quantidades dos itens vinculados. |
| Resultado obtido | **Aprovado** (executado em 05/12/2026, 11:49). Resíduo "TESTE-Notebook" (id 1) com estoque **antes = 0**. 1. Cliente criou o pedido id 1 com 2 itens (quantidades 2 e 1): **201**, status PENDENTE. 2. PUT para AGENDADO: **200**, status AGENDADO. 3. POST `/concluir` vinculando os itens 1 e 2 ao resíduo 1: **200**, status CONCLUIDO. Estoque **depois = 3** (subiu exatamente 2 + 1). |

### Cenário de rejeição: alterar um pedido cancelado

| Item | Descrição |
|---|---|
| Regras | RN17 (CANCELADO é final), RN10 |
| Preparação | Pedido PENDENTE cancelado pela equipe. |
| Ação | Tentar mudar o pedido cancelado para AGENDADO. |
| Critério de aceitação | A API rejeita com **409 Conflict** e mensagem "Não é possível mudar o status de CANCELADO para AGENDADO."; o pedido permanece CANCELADO e o estoque não muda. |
| Resultado obtido | **Aprovado** (executado em 05/12/2026, 11:49). Pedido id 2 criado (**201**, PENDENTE) e cancelado (**200**, CANCELADO). Tentativa de mudar para AGENDADO: **409 Conflict**, mensagem "Não é possível mudar o status de CANCELADO para AGENDADO.". Consulta posterior: pedido continua CANCELADO; estoque do resíduo id 1 continua 3 (antes 3, depois 3). |

### Cenário adicional (baixa de estoque)

| Item | Descrição |
|---|---|
| Regras | RN10, RN25 |
| Ação | Solicitar baixa maior que o estoque disponível. |
| Critério | A API rejeita (409 "Estoque insuficiente...") e o estoque não muda. |
| Resultado obtido | **Aprovado** (executado em 05/12/2026, 11:49). Baixa de 999 unidades no resíduo id 1 (estoque 3): **409 Conflict**, mensagem "Estoque insuficiente.". Estoque antes = 3, depois = 3; nenhuma baixa registrada para o resíduo. |

### Roteiro de execução (curl)

Substitua `$TOKEN_ADMIN` e `$TOKEN_CLIENTE` pelos tokens retornados nos logins. Base: `http://localhost:8080`.

```bash
# Login do administrador (retorna "token")
curl -s -X POST localhost:8080/usuarios/login -H "Content-Type: application/json" \
  -d '{"cpf":"<ADMIN_CPF>","senha":"<ADMIN_SENHA>"}'

# Cadastros de apoio (administrador)
curl -s -X POST localhost:8080/residuos -H "Authorization: Bearer $TOKEN_ADMIN" -H "Content-Type: application/json" \
  -d '{"nome":"Notebook","categoria":"COMPUTADORES_NOTEBOOKS"}'
curl -s -X POST localhost:8080/pontos-coleta -H "Authorization: Bearer $TOKEN_ADMIN" -H "Content-Type: application/json" \
  -d '{"nome":"Ponto Centro","endereco":"Rua 1, 100"}'

# Cliente: cadastro e login (retorna "token")
curl -s -X POST localhost:8080/pessoas/fisica -H "Content-Type: application/json" \
  -d '{"nome":"Maria Teste","telefone":"62999999999","cpf":"<CPF_VALIDO>","dataNascimento":"1990-01-01","senha":"senha123"}'
curl -s -X POST localhost:8080/clientes/login -H "Content-Type: application/json" \
  -d '{"documento":"<CPF_VALIDO>","senha":"senha123"}'

# SUCESSO 1: cliente cria o pedido (status PENDENTE)
curl -s -X POST localhost:8080/pedidos-coleta/cliente -H "Authorization: Bearer $TOKEN_CLIENTE" -H "Content-Type: application/json" \
  -d '{"dataDesejada":"2026-12-20","pontoColetaId":1,"itens":[{"descricao":"Notebook antigo","quantidade":2},{"descricao":"Notebook quebrado","quantidade":1}]}'

# SUCESSO 2: agendar
curl -s -X PUT localhost:8080/pedidos-coleta/1 -H "Authorization: Bearer $TOKEN_ADMIN" -H "Content-Type: application/json" \
  -d '{"dataDesejada":"2026-12-20","status":"AGENDADO","pontoColetaId":1}'

# SUCESSO 3: concluir (usar os ids dos itens retornados na criação)
curl -s -X POST localhost:8080/pedidos-coleta/1/concluir -H "Authorization: Bearer $TOKEN_ADMIN" -H "Content-Type: application/json" \
  -d '{"vinculos":[{"itemId":1,"residuoId":1},{"itemId":2,"residuoId":1}]}'
curl -s localhost:8080/residuos/1 -H "Authorization: Bearer $TOKEN_ADMIN"   # estoque deve ser 3

# REJEIÇÃO: criar outro pedido (id 2), cancelar e tentar reagendar
curl -s -X PUT localhost:8080/pedidos-coleta/2 -H "Authorization: Bearer $TOKEN_ADMIN" -H "Content-Type: application/json" \
  -d '{"dataDesejada":"2026-12-20","status":"CANCELADO","pontoColetaId":1}'
curl -s -i -X PUT localhost:8080/pedidos-coleta/2 -H "Authorization: Bearer $TOKEN_ADMIN" -H "Content-Type: application/json" \
  -d '{"dataDesejada":"2026-12-20","status":"AGENDADO","pontoColetaId":1}'   # esperado: 409

# BAIXA acima do estoque (esperado 409)
curl -s -i -X POST localhost:8080/residuos/1/baixas-estoque -H "Authorization: Bearer $TOKEN_ADMIN" -H "Content-Type: application/json" \
  -d '{"quantidade":999,"observacao":"teste"}'
```

### Testes automatizados

Hoje existe `ArvoreAVLTest` (estrutura de dados). Execução: `./mvnw test`.