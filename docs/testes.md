# DESIGN DE SOFTWARE
## 4. Representação do ambiente de execução em um diagrama UML de implantação e registro das instruções para configurar, executar e demonstrar o projeto. 

## fluxo : 

Entre com a conta administrativa configurada, cadastre um resíduo e um ponto de coleta. Depois, acesse como cliente, registre uma solicitação selecionando o ponto e informando os itens. Na área de pedidos, demonstre o status inicial Pendente e acompanhe a atualização pela equipe até o agendamento ou a conclusão. A conclusão exige associar os itens aos resíduos cadastrados e atualiza o estoque.

Para consultar o Diagrama UML de representação do ambiente de execução, acesse o documento armazenado no diretório de UML do projeto.

## 5. Proteção de dados e privacidade. Identificação dos dados pessoais tratados pelo projeto, quando houver, com indicação da finalidade, do local de armazenamento, de quem pode acessá-los e das medidas de proteção adotadas. Justificativa da aplicabilidade da LGPD (Lei nº 13.709/2018) conforme o tratamento de dado. 

O projeto trata dados pessoais para cadastrar usuários e clientes, autenticar o acesso, registrar solicitações e manter o histórico das operações. Por esse motivo, a LGPD (Lei nº 13.709/2018) é aplicável: o sistema coleta, armazena, consulta e utiliza informações que identificam ou podem identificar pessoas naturais.

As medidas de proteção identificadas no código incluem validação de credenciais com BCrypt, autenticação por JWT, controle de acesso por perfil, validação de dados de entrada e uso de DTOs para separar os contratos da API das entidades persistidas. O sistema também prevê inativação lógica e anonimização: há rotinas de anonimização implementadas para pessoas físicas e usuários, preservando registros relacionados ao histórico em vez de excluí-los fisicamente.

## Limites observados:

A aplicação armazena o JWT e dados básicos da sessão em sessionStorage; portanto, a proteção depende também da segurança do navegador e da prevenção contra execução de scripts maliciosos. Esses controles devem ser definidos e aplicados no ambiente de implantação; não devem ser considerados garantidos apenas pela aplicação.

Para consultar uma Tabela de Proteção de dados e privacidade , acesse o documento de especificações armazenado no diretório de PDFs do projeto.