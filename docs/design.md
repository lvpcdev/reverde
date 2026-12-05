# DESIGN DE SOFTWARE

## 1. Arquitetura, responsabilidades dos componentes e decisões de design

A solução é uma aplicação web monolítica em camadas, escrita em Java 21 com Spring Boot 3.3.4. A API REST, as regras de negócio e a interface (HTML, CSS e JavaScript puro, em `src/main/resources/static`) formam um único artefato de implantação: o mesmo servidor entrega as telas e responde às requisições REST. A persistência usa Spring Data JPA/Hibernate sobre PostgreSQL.

A matriz de componentes e responsabilidades está em `docs/pdf/Relacao_ComponentesxResponsabilidade.pdf`. Os diagramas de classes estão em `docs/uml/diagramas_classes/` (domínio, camadas de cadastros, camadas de operações, apoio e DTOs).

| Camada | Pacote | Papel |
|---|---|---|
| Interface | `static/` | Telas, validações, máscaras, navegação por hash e chamadas à API. |
| Controllers | `controller` | Recebem a requisição HTTP, validam o DTO (Bean Validation) e delegam ao service. |
| Services | `service` | Regras de negócio e transações. |
| Entidades | `entities` | Modelo de domínio, estados e regras de estoque. |
| Repositórios | `repository` | Acesso ao banco via Spring Data JPA. |
| Segurança | `security` | BCrypt, JWT e interceptor de permissões por perfil (`@Publico`, `@Papeis`). |
| Apoio | `utils`, `exceptions` | Árvore AVL e tratamento global de erros (respostas HTTP uniformes). |

### Decisões de design

- **Monólito.** Simplifica o desenvolvimento e a implantação: um único `.jar` serve interface e API.
- **Autenticação.** Senhas com hash BCrypt; sessão por token JWT (expira em 480 minutos) enviado no cabeçalho `Authorization: Bearer`. Cada rota declara quem pode acessá-la (`@Publico` ou `@Papeis`).
- **Estados definidos.** Pedido de coleta: PENDENTE → AGENDADO → CONCLUIDO, com CANCELADO possível; CANCELADO é final (RN17). Baixa de estoque: PENDENTE → APROVADO → CANCELADO (RN22).
- **Estoque.** O estoque de um resíduo só varia em dois casos: conclusão de um pedido de coleta (entrada) e aprovação de uma baixa (saída). O cancelamento de um pedido concluído ou de uma baixa aprovada devolve o efeito (RN18 e RN23).
- **Baixa de estoque com aprovação.** Funcionário ou administrador solicita a baixa com uma observação; o funcionário edita apenas as suas, enquanto pendentes; somente o administrador aprova, cancela ou remove (RN24). A resposta da API traz apenas identificadores, e o front resolve os nomes.
- **Sem exclusão física de cadastros.** Pessoas, usuários, resíduos e pontos são inativados ou anonimizados, preservando o histórico dos pedidos.
- **Árvore AVL.** Os pontos de coleta ficam em memória em uma árvore AVL ordenada por nome, o que mantém a listagem ordenada e a busca por nome em tempo O(log n).
- **Filtros no cliente.** Os filtros de situação e a busca nas listas são feitos no navegador; apenas o filtro de resíduo das baixas é feito pela API.
- **Cliente sem endereço residencial.** O sistema não coleta endereço de pessoa: a entrega é feita nos pontos de coleta. Isso segue o princípio da necessidade da LGPD (seção 5).

### Limitações conhecidas

- `spring.jpa.hibernate.ddl-auto=update` atualiza o esquema, mas não remove colunas nem tabelas antigas; mudanças estruturais exigem SQL manual.
- O JWT fica em `sessionStorage`, exposto a scripts maliciosos (XSS). Em produção, usar HTTPS e, idealmente, cookie `HttpOnly`.
- Não há limitação de tentativas de login (proteção contra força bruta).
- A comunicação é HTTP; HTTPS depende do ambiente de implantação.

## 2. Demonstração do fluxo funcional

Do cadastro do resíduo ao acompanhamento da solicitação:

1. A equipe (administrador ou funcionário) cadastra o **resíduo** (nome e categoria) e o **ponto de coleta** (nome e endereço).
2. O **cliente** se cadastra, entra no sistema e consulta os pontos de coleta ativos.
3. O cliente registra a **solicitação de descarte**: descrição e quantidade de cada item, ponto escolhido e data desejada. O pedido nasce **PENDENTE**.
4. O cliente acompanha o pedido em **Meus pedidos**.
5. A equipe **agenda** a coleta (AGENDADO) ou a **cancela** (CANCELADO).
6. Ao receber o material, a equipe **conclui** o pedido vinculando cada item a um resíduo ativo. O pedido passa a **CONCLUIDO** e o **estoque** dos resíduos aumenta.
7. Quando é preciso retirar material do estoque, a equipe solicita uma **baixa** com observação; o administrador **aprova** (o estoque diminui) ou remove a solicitação.

Os UML correspondentes estão em `docs/uml/`: casos de uso, atividades (fluxo de solicitação) e duas sequências (solicitação do cliente; conclusão e efeito no estoque).

## 5. Proteção de dados e privacidade (LGPD)

**Aplicabilidade.** O sistema trata dados que identificam pessoas naturais (nome, CPF, telefone, data de nascimento), por isso a Lei nº 13.709/2018 se aplica. A finalidade é identificar e autenticar usuários, registrar solicitações e manter o histórico das operações. A tabela com dados, finalidade, local de armazenamento e acesso está em `docs/pdf/Tabela_ProtecaoDados.pdf`.

**Minimização.** O sistema não coleta endereço residencial nem e-mail: a coleta ocorre em pontos de coleta, então esses dados não são necessários (art. 6º, III). Para pessoa jurídica, são tratados CNPJ, razão social, nome e telefone.

**Medidas de proteção.**
- Senhas armazenadas com hash BCrypt (com salt); nunca em texto simples.
- Autenticação por JWT e controle de acesso por perfil (administrador, funcionário, cliente); o cliente só acessa o próprio cadastro (RN04).
- Validação dos dados de entrada e uso de DTOs, que impedem expor entidades e relacionamentos diretamente.
- Inativação lógica e **anonimização** de pessoas e usuários, preservando o histórico dos pedidos sem manter dados pessoais (RN19).
- A senha inicial de pessoa jurídica é provisória, gerada pelo sistema (RN21).

**Limites.** O JWT fica em `sessionStorage`; HTTPS, backup e controle de acesso ao servidor e ao banco dependem do ambiente de implantação.