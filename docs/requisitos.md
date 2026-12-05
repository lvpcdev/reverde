# Design de Software — Requisitos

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
   Quem precisa descartar resíduos eletrônicos. A pessoa física se cadastra sozinha; a pessoa jurídica é cadastrada por um usuário interno e recebe uma senha provisória. Depois do cadastro, autentica-se, consulta os pontos de coleta ativos, registra solicitações de coleta, consulta o histórico das próprias solicitações, altera os próprios dados e troca a própria senha.
2. **Funcionário**
   Usuário interno que opera o sistema no dia a dia: mantém resíduos, pontos de coleta e pedidos de coleta (inclusive registrando pedidos em nome do cliente), cadastra pessoas jurídicas, atualiza o status e conclui os pedidos, solicita baixas de estoque e inativa e reativa cadastros de pessoas, resíduos e pontos de coleta. Todo usuário interno é criado com este perfil.
3. **Administrador**
   Possui as mesmas capacidades do funcionário e, adicionalmente, é o único que cria e gerencia usuários internos (alterar perfis, inativar, reativar e anonimizar), anonimiza cadastros de pessoas físicas, redefine a senha de pessoas jurídicas e aprova, cancela e remove baixas de estoque. Existe uma conta padrão do sistema, criada na inicialização, que não pode ser inativada, anonimizada nem ter o perfil alterado.

### Escopo
O projeto tem como foco o gerenciamento de resíduos eletrônicos e das operações relacionadas à coleta desses materiais.

**Dentro do escopo**
- Cadastro e gerenciamento de resíduos eletrônicos, com nome, categoria e quantidade em estoque (esta última alterada apenas por pedidos de coleta concluídos e por baixas de estoque aprovadas).
- Cadastro e gerenciamento de pontos de coleta.
- Cadastro de clientes: pessoa física (autocadastro) e pessoa jurídica (cadastrada por um usuário interno).
- Gerenciamento de usuários internos e de seus perfis de acesso.
- Registro e gerenciamento de pedidos de coleta, com acompanhamento de status, vínculo dos itens aos resíduos na conclusão e reflexo no estoque.
- Baixa de estoque dos resíduos, com solicitação e aprovação pelo administrador.
- Inativação e anonimização de cadastros de pessoas físicas e usuários internos.
- Interface web para operação das funcionalidades pelo funcionário, pelo administrador e pelo cliente.

**Fora do escopo**
- Aplicativo móvel nativo.
- Mapa ou geolocalização dos pontos de coleta.
- Notificações ao cliente.
- Integração com empresas de reciclagem ou órgãos ambientais.
- Rastreio logístico do transporte.


---

## 2. Histórias de usuário, critérios de aceitação e regras de negócio
### HU01 — Cadastro de cliente

Como pessoa física, quero me cadastrar para poder solicitar descartes. Como funcionário ou administrador, quero cadastrar uma pessoa jurídica para que ela possa solicitar descartes.
**Critérios de aceitação**
- Pessoa física: nome, telefone, CPF e senha válidos (data de nascimento é opcional) criam o cadastro com situação ATIVO, sem necessidade de login.
- Pessoa jurídica: nome, telefone, CNPJ e razão social válidos criam o cadastro com situação ATIVO; não há senha no formulário, pois ela é gerada pelo sistema.
- O cadastro de pessoa jurídica só é aceito com credenciais de um usuário interno ativo; sem elas (ou com credenciais de cliente), é rejeitado.
- Ao cadastrar uma pessoa jurídica, o sistema gera uma senha provisória e a devolve uma única vez na resposta.
- Documento já cadastrado é rejeitado com conflito. Se o cadastro existente estiver inativo, a mensagem orienta a reativá-lo.
- CPF/CNPJ inválido, campo obrigatório em branco ou senha fora do tamanho (6 a 50 caracteres, na pessoa física) é rejeitado com mensagem de validação.

**Regras de negócio**
- RN01: CPF e CNPJ devem ser válidos (o CNPJ aceita formato alfanumérico) e únicos.
- RN02: a senha é armazenada com hash (BCrypt).
- RN03: nome e telefone são obrigatórios; para pessoa jurídica, a razão social também é obrigatória.

---

### HU02 — Autenticação do cliente

Como cliente, quero entrar com meu documento e senha para acessar e acompanhar meus pedidos.

**Critérios de aceitação**
- Credenciais corretas de cadastro ativo retornam os dados do cliente (id, nome, documento e tipo) e um token JWT, usado nas requisições seguintes.
- Credenciais incorretas retornam o erro "Documento ou senha inválidos".
- Cadastro inativo retorna o erro "Cadastro inativo".
- O cliente só consulta e altera os próprios dados.
- O cliente pode trocar a própria senha informando a senha atual correta; a nova senha (6 a 50 caracteres) deve ser diferente da atual.
- Para pessoa jurídica, o administrador pode redefinir a senha de um cadastro ativo, gerando uma nova senha provisória.

**Regras de negócio**
- RN04: um cliente só pode consultar e alterar o próprio cadastro.

---

### HU03 — Gestão de usuários internos e perfis

Como administrador, quero criar usuários internos e definir seus perfis para controlar quem opera o sistema.

**Critérios de aceitação**
- Com credenciais de administrador, a criação de usuário (CPF, nome, senha e, opcionalmente, telefone) tem sucesso e o usuário nasce com perfil FUNCIONARIO.
- Com credenciais de funcionário ou incorretas, criar usuário, alterar perfil ou anonimizar é rejeitado.
- O administrador pode alterar o perfil de outro usuário ativo para FUNCIONARIO ou ADMINISTRADOR; informar o perfil que o usuário já possui é rejeitado.
- O login do usuário interno usa CPF e senha.
- Somente o administrador pode listar, consultar, atualizar, inativar e reativar usuários.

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
- A listagem mostra os resíduos ativos ou inativos, com filtro opcional por categoria. A consulta de resíduos é restrita a funcionário e administrador.
- Resíduo ativo pode ser atualizado e inativado; resíduo inativo pode ser reativado, mas não pode ser alterado.
  **Regras de negócio**
- RN09: a quantidade em estoque inicia em 0 e só varia por pedidos de coleta concluídos e por baixas de estoque aprovadas.
- RN10: toda movimentação de estoque exige quantidade maior que zero e não pode remover mais do que o disponível.
- RN11: resíduo inativo não pode ser vinculado aos itens de um pedido na conclusão, nem receber novas baixas de estoque.

---

### HU05 — Pontos de coleta

Como funcionário ou administrador, quero cadastrar e manter pontos de coleta; como cliente, quero consultá-los para saber onde o material pode ser entregue.

**Critérios de aceitação**
- Nome e endereço válidos criam o ponto com situação ATIVO.
- Nome já existente (ignorando maiúsculas e minúsculas) é rejeitado com conflito.
- A listagem retorna os pontos ativos em ordem alfabética.
- A busca por nome retorna o ponto correspondente.
- Ponto ativo pode ser atualizado e inativado; ponto inativo pode ser reativado, mas não pode ser alterado.
- Cliente, funcionário e administrador consultam os pontos; somente funcionário e administrador criam, atualizam, inativam e reativam.
  **Regras de negócio**
- RN12: o nome do ponto de coleta é único.
- RN13: ponto inativo não pode ser usado em novos pedidos de coleta.

---

### HU06 — Solicitação de descarte

Como cliente, quero registrar um pedido de coleta informando os itens a descartar (descrição e quantidade), o ponto de coleta e a data desejada para solicitar o descarte de forma organizada. O funcionário também pode registrar o pedido em nome do cliente.

**Critérios de aceitação**

- Cliente autenticado e ativo, com ponto de coleta ativo, data desejada e itens com descrição e quantidade positiva: o pedido é criado com status PENDENTE.
- Os itens do pedido não são vinculados a um resíduo cadastrado neste momento; o vínculo ocorre na conclusão (HU07).
- Token ausente, inválido ou de outro perfil retorna erro e nada é gravado.
- Lista de itens vazia, descrição do item em branco, quantidade menor ou igual a zero, data ou ponto de coleta ausentes são rejeitados.
- Cliente ou ponto de coleta inativo é rejeitado.
- Na criação feita pelo funcionário, o cliente é informado no pedido e o usuário responsável é registrado automaticamente.

**Regras de negócio**

- RN14: o pedido exige cliente, ponto de coleta, data desejada e pelo menos um item.
- RN15: cliente e ponto de coleta devem estar ativos no registro do pedido.
- RN16: todo pedido de coleta inicia com status PENDENTE.

---

### HU07 — Acompanhamento, atualização e conclusão do pedido de coleta

Como cliente, quero acompanhar a situação dos meus pedidos; como funcionário ou administrador, quero atualizar o status e concluir o pedido para refletir o andamento da coleta.

**Critérios de aceitação**
- O cliente autenticado lista somente os próprios pedidos, com status, data, ponto e itens.
- Funcionário e administrador listam todos os pedidos, consultam por id, atualizam data, ponto de coleta e status, concluem e excluem pedidos.
- Transição de status válida é aceita, transição inválida é rejeitada com conflito.
- Alterar o status diretamente para CONCLUIDO pela atualização é rejeitado; a conclusão é feita em uma operação própria, que exige vincular cada item do pedido a um resíduo ativo.
- A conclusão é rejeitada se os vínculos não cobrirem exatamente os itens do pedido, se um item for informado mais de uma vez ou se o pedido já estiver CONCLUIDO ou CANCELADO.
- Ao concluir um pedido, o estoque dos resíduos vinculados aumenta pela quantidade dos itens.
- Ao cancelar ou excluir um pedido concluído, o efeito no estoque é revertido; se o estoque não permitir a reversão, a operação é rejeitada.

**Regras de negócio**
- RN17: transições permitidas no pedido de coleta: PENDENTE → AGENDADO, CONCLUIDO ou CANCELADO; AGENDADO → CONCLUIDO ou CANCELADO; CONCLUIDO → CANCELADO; CANCELADO é final.
- RN18: o estoque só é alterado pelo pedido quando ele está CONCLUIDO; cancelamento e exclusão revertem o efeito.
- RN26: a conclusão exige um vínculo item → resíduo para todos os itens, e os resíduos devem estar ativos (RN11).

---

### HU08 — Situação dos cadastros e proteção de dados

Como administrador, quero controlar a situação dos cadastros e anonimizar dados pessoais para manter a base organizada e proteger a privacidade.

**Critérios de aceitação**
- Cadastros de pessoas, usuários, resíduos e pontos de coleta podem ser inativados e reativados; os inativos saem das listagens padrão.
- A anonimização de pessoas físicas e de usuários exige credenciais de administrador; sem elas, é rejeitada.
- Ao anonimizar, os dados pessoais (nome, documento, telefone, data de nascimento e senha) são substituídos por valores neutros e a operação não pode ser desfeita. Os pedidos relacionados são mantidos.
- Cadastro anonimizado não pode ser reativado nem inativado.

**Regras de negócio**
- RN19: a situação segue ATIVO → INATIVO ou ANONIMIZADO; INATIVO → ATIVO ou ANONIMIZADO; ANONIMIZADO é final.
- RN20: cadastros inativos ou anonimizados não entram em novos pedidos.
- RN21: pessoa jurídica só é cadastrada por usuário interno ativo; a senha inicial é provisória, gerada pelo sistema.

--- 

### HU09 — Baixa de estoque

Como funcionário ou administrador, quero solicitar a baixa de uma quantidade do estoque de um resíduo, com justificativa, para registrar saídas de material; como administrador, quero aprovar ou cancelar essas baixas para controlar o que realmente sai do estoque.

**Critérios de aceitação**

- Resíduo ativo, quantidade positiva não superior ao estoque e observação preenchida (até 255 caracteres): a baixa é criada com status PENDENTE e o estoque ainda não muda.
- Quantidade maior que o estoque disponível é rejeitada com conflito.
- Resíduo inativo, quantidade menor ou igual a zero ou observação em branco é rejeitado.
- Baixa pendente pode ser editada pelo usuário que a criou ou pelo administrador; baixa que não está pendente não pode ser editada.
- Somente o administrador aprova: a aprovação reduz o estoque, registra o saldo anterior e o posterior e o responsável, e é rejeitada se o saldo for insuficiente.
- Somente o administrador cancela uma baixa aprovada: o cancelamento devolve a quantidade ao estoque.
- Somente o administrador remove uma baixa, e apenas se ela estiver pendente.
- Funcionário e administrador listam as baixas, com filtro opcional por resíduo e por status.

**Regras de negócio**

- RN22: transições da baixa: PENDENTE → APROVADO; APROVADO → CANCELADO; CANCELADO é final.
- RN23: o estoque só é reduzido na aprovação da baixa e só é devolvido no cancelamento de uma baixa aprovada.
- RN24: somente o administrador aprova, cancela e remove baixas.
- RN25: a quantidade da baixa não pode superar o estoque disponível, na solicitação, na edição e na aprovação (RN10).