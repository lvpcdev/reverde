# Design de Software

## 1. Caracterização do problema, identificação dos usuários e delimitação do escopo

### Problema
O aumento no consumo e na troca de equipamentos eletrônicos tem gerado um volume crescente de resíduos eletroeletrônicos. O descarte inadequado desses materiais representa risco ambiental, principalmente pela presença de componentes que exigem tratamento específico. Na prática, as pessoas e empresas encontram dificuldade para:

- localizar pontos de coleta adequados;
- saber quais tipos de material são aceitos;
- registrar e acompanhar solicitações de descarte.

Sem uma ferramenta digital organizada, o processo fica muito complicado, dificultando tanto o usuário final quanto quem recebe e processa o material.


### Usuários do sistema
A partir do que o projeto implementa, identificamos três perfis:

1. **Cliente (pessoa física ou jurídica)**
   Quem precisa descartar resíduos eletrônicos. Pode se cadastrar, autenticar, registrar solicitações de coleta e consultar o histórico das próprias solicitações.

2. **Funcionário**
   Usuário interno que opera o sistema no dia a dia: mantém resíduos, pontos de coleta, pedidos (coleta e venda), atualiza o status das solicitações, cadastra pessoa jurídica, lista, inativa e reativa.. Todo usuário interno é criado com este perfil.

3. **Administrador**
   Possui as mesmas capacidades do funcionário e, adicionalmente, é o único que cria usuários internos, altera perfis e anonimiza cadastros. Existe uma conta padrão do sistema, criada na inicialização, que não pode ser inativada, anonimizada nem ter o perfil alterado.

Observação: "Cliente" e "usuário interno" são cadastros distintos, com autenticação separada (o cliente entra com CPF ou CNPJ; o usuário interno, com CPF).

### Escopo
O projeto tem como foco o gerenciamento de resíduos eletrônicos e das operações relacionadas à coleta desses materiais.

**Dentro do escopo**
- Cadastro e gerenciamento de resíduos eletrônicos, com nome, categoria e quantidade em estoque (esta última alterada apenas por pedidos).
- Cadastro e gerenciamento de pontos de coleta.
- Cadastro de clientes, pessoas físicas e jurídicas.
- Gerenciamento de usuários internos e de seus perfis de acesso.
- Registro e gerenciamento de pedidos de coleta, com acompanhamento de status e reflexo no estoque.
- Gerenciamento de pedidos de venda, como funcionalidade administrativa complementar ao Projeto Integrador.
- Inativação e anonimização de cadastros.
- Interface web para operação das funcionalidades pelo funcionário, pelo administrador e pelo cliente.

**Fora do escopo**
- Aplicativo móvel nativo.
- Mapa ou geolocalização dos pontos de coleta.
- Notificações ao cliente.
- Integração com empresas de reciclagem ou órgãos ambientais.
- Rastreio logístico do transporte.


---

## 2. Histórias de usuário, critérios de aceitação e regras de negócio

Cada história segue o formato "Como [perfil], quero [ação] para [benefício]". Os critérios de aceitação indicam o resultado esperado, inclusive nos casos de rejeição. As regras de negócio (RN) são numeradas para serem referenciadas nos diagramas e nos testes.

### HU01 — Cadastro de cliente

Como cliente, quero me cadastrar como pessoa física ou jurídica para poder solicitar descartes.

**Critérios de aceitação**
- Dados válidos (nome, telefone, endereço, CPF ou CNPJ e senha; para pessoa jurídica, também a razão social) criam o cadastro com situação ATIVO.
- Documento já cadastrado é rejeitado com conflito. Se o cadastro existente estiver inativo, a mensagem orienta a reativá-lo.
- CPF/CNPJ inválido, campo obrigatório em branco ou senha fora do tamanho é rejeitado  com mensagem de validação.

**Regras de negócio**
- RN01: CPF e CNPJ devem ser válidos (o CNPJ aceita formato alfanumérico) e únicos.
- RN02: a senha tem de 6 a 50 caracteres e é armazenada apenas com hash (BCrypt).
- RN03: nome, telefone e endereço são obrigatórios.

---

### HU02 — Autenticação do cliente

Como cliente, quero entrar com meu documento e senha para acessar e acompanhar meus pedidos.

**Critérios de aceitação**
- Credenciais corretas de cadastro ativo retornam os dados do cliente (id, nome, documento e tipo).
- Credenciais incorretas retornam o erro "Documento ou senha inválidos".
- Cadastro inativo retorna o erro "Cadastro inativo".
- O cliente só altera os próprios dados.

**Regras de negócio**
- RN04: um cliente só pode alterar o próprio cadastro.

---

### HU03 — Gestão de usuários internos e perfis

Como administrador, quero criar usuários internos e definir seus perfis para controlar quem opera o sistema.

**Critérios de aceitação**
- Com credenciais de administrador, a criação de usuário (CPF, nome, telefone e senha) tem sucesso e o usuário nasce com perfil FUNCIONARIO.
- Com credenciais de funcionário ou incorretas, criar usuário, alterar perfil ou anonimizar é rejeitado.
- O administrador pode alterar o perfil de outro usuário ativo para FUNCIONARIO ou ADMINISTRADOR.
- O login do usuário interno usa CPF e senha.
- É possível listar, atualizar, inativar e reativar usuários.

**Regras de negócio**
- RN05: somente o administrador cria usuários, altera perfis e anonimiza cadastros.
- RN06: a conta padrão do sistema não pode ser inativada, anonimizada nem ter o perfil alterado.
- RN07: o administrador não pode alterar o perfil nem anonimizar a própria conta.
- RN08: CPF de usuário deve ser único.

---

### HU04 — Cadastro e classificação de resíduos

Como funcionário ou administrador, quero cadastrar resíduos e classificá-los por categoria para organizar o material recebido.

**Critérios de aceitação**
- Nome e categoria válidos criam o resíduo com quantidade 0 e situação ATIVO.
- Nome em branco ou categoria ausente é rejeitado.
- As categorias disponíveis são: Computadores e notebooks, Celulares e tablets, Cabos e periféricos, Baterias e pilhas, Outros eletrônicos.
- A listagem mostra os resíduos ativos ou inativos, com filtro opcional por categoria.
- Resíduo ativo pode ser atualizado e inativado; resíduo inativo pode ser reativado, mas não pode ser alterado.

**Regras de negócio**
- RN09: a quantidade em estoque inicia em 0 e só varia por pedidos (aumenta ao concluir um pedido de coleta; diminui ao entregar um pedido de venda).
- RN10: toda movimentação de estoque exige quantidade maior que zero e não pode remover mais do que o disponível.
- RN11: resíduo inativo não pode entrar em novos pedidos.

---

### HU05 — Pontos de coleta

Como funcionário ou administrador, quero cadastrar e manter pontos de coleta; como cliente, quero consultá-los para saber onde o material pode ser entregue.

**Critérios de aceitação**
- Nome e endereço válidos criam o ponto com situação ATIVO.
- Nome já existente (ignorando maiúsculas e minúsculas) é rejeitado com conflito.
- A listagem retorna os pontos ativos em ordem alfabética.
- A busca por nome retorna o ponto correspondente;
- É possível atualizar, inativar e reativar.

**Regras de negócio**
- RN12: o nome do ponto de coleta é único.
- RN13: ponto inativo não pode ser usado em novos pedidos de coleta.

---

### HU06 — Solicitação de descarte

Como cliente, quero registrar um pedido de coleta informando resíduos, quantidades, ponto de coleta e data desejada para solicitar o descarte de forma organizada. O funcionário também pode registrar o pedido em nome do cliente.

**Critérios de aceitação**
- Cliente autenticado, com resíduos e ponto ativos, data e itens com quantidade positiva: o pedido é criado com status PENDENTE.
- Credenciais inválidas retornam erro e nada é gravado.
- Lista de itens vazia, quantidade menor ou igual a zero, data ou ponto de coleta ausentes são rejeitados.
- Cliente, resíduo ou ponto inativo é rejeitado.
- Na criação feita pelo funcionário, o usuário responsável é obrigatório.

**Regras de negócio**
- RN14: o pedido exige cliente, ponto de coleta, data desejada e pelo menos um item.
- RN15: cliente, resíduo e ponto de coleta devem estar ativos.
- RN16: todo pedido de coleta inicia com status PENDENTE.

---

### HU07 — Acompanhamento e atualização do pedido de coleta

Como cliente, quero acompanhar a situação dos meus pedidos; como funcionário ou administrador, quero atualizar o status para refletir o andamento da coleta.

**Critérios de aceitação**
- O cliente autenticado lista somente os próprios pedidos, com status, data, ponto e itens.
- Funcionário e administrador listam todos os pedidos, consultam por id, atualizam dados e status e excluem pedidos.
- Transição de status válida é aceita, transição inválida é rejeitada.
- Ao concluir um pedido, o estoque dos resíduos aumenta pela quantidade dos itens.
- Ao cancelar ou excluir um pedido concluído, ou alterar seus itens, o efeito no estoque é revertido; se o estoque não permitir a reversão, a operação é rejeitada.

**Regras de negócio**
- RN17: transições permitidas no pedido de coleta: PENDENTE → AGENDADO, CONCLUIDO ou CANCELADO; AGENDADO → CONCLUIDO ou CANCELADO; CONCLUIDO → CANCELADO; CANCELADO é final.
- RN18: o estoque só é alterado quando o pedido está CONCLUIDO; atualização ou exclusão recalcula o efeito.

---

### HU08 — Pedidos de venda

Como funcionário ou administrador, quero registrar e acompanhar pedidos de venda de resíduos para controlar a saída do estoque.

**Critérios de aceitação**
- Pessoa e usuário ativos, resíduos ativos e itens com quantidade e preço unitário positivos criam o pedido com status PENDENTE e valor total igual à soma dos subtotais (quantidade × preço).
- Lista de itens vazia, quantidade ou preço não positivos, ou usuário ausente são rejeitados.
- Transição inválida é rejeitada.
- Ao entregar o pedido, o estoque diminui; se o estoque for insuficiente, a operação é rejeitada.
- Cancelar ou excluir um pedido entregue devolve os itens ao estoque.

**Regras de negócio**
- RN19: transições permitidas no pedido de venda: PENDENTE → PAGO ou CANCELADO; PAGO → ENVIADO, ENTREGUE ou CANCELADO; ENVIADO → ENTREGUE ou CANCELADO; ENTREGUE → CANCELADO; CANCELADO é final.
- RN20: o estoque só é baixado quando o pedido está ENTREGUE.

---

### HU09 — Situação dos cadastros e proteção de dados

Como administrador, quero controlar a situação dos cadastros e anonimizar dados pessoais para manter a base organizada e proteger a privacidade.

**Critérios de aceitação**
- Cadastros de pessoas, usuários, resíduos e pontos de coleta podem ser inativados e reativados; os inativos saem das listagens padrão.
- A anonimização exige credenciais de administrador; sem elas, é rejeitada.
- Ao anonimizar, os dados pessoais são substituídos por valores neutros e a operação não pode ser desfeita.
- Cadastro anonimizado não pode ser reativado nem inativado.

**Regras de negócio**
- RN21: a situação segue ATIVO → INATIVO ou ANONIMIZADO; INATIVO → ATIVO ou ANONIMIZADO; ANONIMIZADO é final.
- RN22: cadastros inativos ou anonimizados não entram em novos pedidos.