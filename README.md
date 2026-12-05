# Reverde

Sistema web para o gerenciamento do descarte e da reciclagem de resíduos eletrônicos: cadastro de clientes, resíduos e pontos de coleta, solicitações de descarte, controle de estoque e baixas com aprovação.

Projeto Integrador 2026-2 · Engenharia de Software · Faculdade SENAI FATESG
Grupo: Andrades's Corporation — Arthur de Souza, Lucas Vicente, Gabriel Andrade, Ruan Carlos e Paulo Augusto.

## Objetivo

Facilitar o descarte correto de materiais eletrônicos. O cliente consulta os pontos de coleta e solicita o descarte; a equipe agenda, conclui e cancela as coletas; ao concluir, o material entra no estoque por tipo de resíduo. Retiradas do estoque (baixas) são solicitadas pela equipe e aprovadas pelo administrador.

## Funcionalidades

- Cadastro e autenticação de clientes (pessoa física e jurídica) e de usuários internos (funcionário e administrador), com perfis de acesso.
- Cadastro de resíduos (por categoria) e de pontos de coleta, com inativação em vez de exclusão.
- Solicitação de descarte pelo cliente e acompanhamento do status: Pendente → Agendado → Concluído (ou Cancelado).
- Conclusão da coleta com vínculo dos itens aos resíduos e atualização do estoque.
- Baixa de estoque com aprovação do administrador, edição pelo solicitante enquanto pendente e devolução do estoque se uma baixa aprovada for cancelada.
- Anonimização de cadastros (LGPD).

## Tecnologias

Java 21, Spring Boot 3.3.4, Spring Data JPA/Hibernate, PostgreSQL, JWT, BCrypt e front-end estático em HTML, CSS e JavaScript puro (servido pela própria aplicação).

## Requisitos para executar

- JDK 21
- PostgreSQL, com um banco vazio criado (por exemplo `reverde`)
- Navegador atual (Chrome, Edge ou Firefox)
- Maven não precisa ser instalado: o projeto inclui o wrapper (`mvnw`).

## Como executar

1. Defina as variáveis de ambiente:

| Variável | Descrição |
|---|---|
| `DB_URL` | URL JDBC do banco, por exemplo `jdbc:postgresql://localhost:5432/reverde` |
| `DB_USERNAME` | usuário do banco |
| `DB_PASSWORD` | senha do banco |
| `ADMIN_CPF` | CPF do administrador inicial (criado no primeiro início) |
| `ADMIN_NOME` | nome do administrador inicial |
| `ADMIN_SENHA` | senha do administrador inicial |
| `JWT_SECRET` | segredo longo e aleatório para assinar os tokens |

2. Na pasta do projeto, inicie a aplicação:

```bash
./mvnw spring-boot:run          # Linux/macOS/Git Bash
.\mvnw.cmd spring-boot:run      # Windows (PowerShell)
```

(Também é possível executar a classe `PdcLixoEletronicoApplication` pelo IntelliJ, com as variáveis configuradas na execução.)

3. Abra `http://localhost:8080` e entre com o administrador configurado.

As tabelas são criadas automaticamente na primeira execução.

## Testes

```bash
./mvnw test
```

Os cenários de sucesso e de rejeição por regra de negócio do fluxo principal estão registrados em [docs/testes.md](docs/testes.md).

## Documentação

| Documento | Conteúdo |
|---|---|
| [docs/requisitos.md](docs/requisitos.md) | Requisitos, histórias de usuário com critérios de aceitação e regras de negócio |
| [docs/design.md](docs/design.md) | Arquitetura, decisões de design, fluxo funcional e proteção de dados (LGPD) |
| [docs/testes.md](docs/testes.md) | Cenários de sucesso e de rejeição, critérios e resultados obtidos |
| [docs/implantacao.md](docs/implantacao.md) | Ambiente de execução, instruções de configuração, execução e demonstração |

### Diagramas UML (`docs/uml/`)

- [Casos de uso](docs/uml/diagrama_casos_de_uso.drawio.png)
- [Atividades — fluxo de solicitação de descarte](docs/uml/diagrama_atividade.drawio.png)
- Sequência: [solicitação de descarte pelo cliente](docs/uml/diagrama_sequencia2.drawio.png) e [conclusão e efeito no estoque](docs/uml/diagrama_sequencia1.drawio.png)
- [Implantação](docs/uml/Diagrama%20UML%20Reverde.png)
- Classes: [domínio](docs/uml/diagramas_classes/1-dominio.png), [cadastros](docs/uml/diagramas_classes/2-camadas-cadastros.png), [operações](docs/uml/diagramas_classes/3-camadas-operacoes.png), [apoio](docs/uml/diagramas_classes/4-apoio.png) e [DTOs](docs/uml/diagramas_classes/5-dtos.png)

### Documentos em PDF (`docs/pdf/`)

- [Componentes e responsabilidades](docs/pdf/Relacao_ComponentesxResponsabilidade.pdf)
- [Testes: sucesso e rejeição](docs/pdf/tabela_SucessoRejeicao.pdf)
- [Proteção de dados](docs/pdf/Tabela_ProtecaoDados.pdf)

## Estrutura do repositório

```
README.md
docs/
  requisitos.md
  design.md
  testes.md
  implantacao.md
  uml/          diagramas
  pdf/          documentos em PDF
src/main/java/com/andrades/corp/   controller, service, entities, repository, dto, security, utils
src/main/resources/static/         interface web
src/test/                          testes automatizados
```