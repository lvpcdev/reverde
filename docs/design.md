# DESIGN DE SOFTWARE
## 1. Descrição da arquitetura do projeto, das responsabilidades de seus componentes e das principais decisões de design.

A arquitetura do projeto consiste em uma aplicação web monolítica estruturada em camadas , implementada em Java 21 com o framework Spring Boot 3.3.4. A solução consolida a API REST, as regras de negócio e a camada de apresentação estática composta por HTML5, CSS e JavaScript puro em um único artefato de implantação.  Dessa forma, o próprio servidor realiza a entrega dos recursos estáticos da interface e o processamento das requisições REST, dispensando a infraestrutura de um servidor frontend dedicado.

Para consultar a matriz que relaciona cada componente às suas responsabilidades, acesse o documento de especificações armazenado no diretório de PDFs do projeto.

A camada de persistência é gerenciada por meio do Spring Data JPA e Hibernate, utilizando o PostgreSQL como sistema gerenciador de banco de dados relacional. A configuração ddl-auto=update é empregada para assegurar que o Hibernate atualize o esquema relacional em conformidade com o mapeamento das entidades. Adicionalmente, os valores monetários são tipados exclusivamente com BigDecimal, mitigando erros de arredondamento e imprecisões inerentes aos tipos de ponto flutuante.

### Decisão de Design:

O projeto foi desenvolvido como um monólito para facilitar o desenvolvimento e a implantação: a mesma aplicação Spring Boot fornece a API e a interface web. O PostgreSQL armazena os dados, e o Spring Data JPA simplifica o acesso ao banco.
A autenticação combina senhas protegidas com BCrypt e tokens JWT para controlar o acesso. Os pedidos seguem estados definidos, e o estoque só muda quando uma coleta é concluída . Alterações posteriores ajustam apenas a diferença no saldo.
Registros relacionados a pedidos são inativados ou anonimizados em vez de excluídos, preservando o histórico. A estrutura AVL mantém os pontos de coleta ordenados e facilita a busca por nome.
