# Projeto de Secretaria de Cursinho

Projeto desenvolvido para a disciplina de Programação Orientada a Objetos (2025.1).

## Estrutura do Sistema

O sistema foi desenvolvido em Java com a interface gráfica utilizando JavaFX e segue uma arquitetura próxima ao padrão MVC, separada nos seguintes pacotes:

- **`model`**: Contém as classes que representam as entidades do sistema, como `Aluno`, `Professor`, `Pagamento`, etc.
- **`view`**: Contém os arquivos FXML que definem a estrutura das telas da aplicação.
- **`controller`**: Responsável pela lógica da interface gráfica, manipulando os eventos e a interação do usuário com as telas.
- **`service`**: Contém a lógica de negócio e o gerenciamento da persistência de dados. As classes de serviço (ex: `AlunoService`) são responsáveis por ler e salvar os dados em arquivos JSON, utilizando a biblioteca GSON.

### Principais Padrões e Conceitos Aplicados

- **Herança e Polimorfismo**: As classes `Aluno` e `Professor` herdam da classe abstrata `Pessoa`, que por sua vez implementa a interface `Detalhavel`. Isso permite tratar diferentes tipos de pessoas de forma uniforme, como visto no relatório de pessoas.
- **Composição**: O sistema modela relacionamentos complexos através da composição. Por exemplo, um `Aluno` possui uma lista de `Avaliacao`, e cada `Avaliacao` possui uma lista de `Nota`.
- **Singleton Pattern (Padrão de Projeto)**: Todas as classes de serviço (`AlunoService`, `UsuarioService`, etc.) implementam o padrão Singleton para garantir que exista apenas uma instância de cada serviço gerenciando os dados em toda a aplicação.
- **Persistência em Arquivos JSON**: Os dados são salvos em formato JSON, o que oferece legibilidade e facilidade de manutenção.

## Como Configurar e Executar o Projeto

**Pré-requisitos:**
- Java Development Kit (JDK) 17 ou superior.

**Execução:**
1.  O projeto já contém os arquivos de dados (`.json`) populados na raiz para demonstração.
2.  Para gerar o pacote de distribuição, utilize o terminal na raiz do projeto e execute o comando:
    - No Windows: `gradlew.bat jlinkZip`
    - No Linux/Mac: `./gradlew jlinkZip`
3.  O comando acima criará um arquivo `.zip` dentro da pasta `build/distributions/`. Descompacte este arquivo e execute a aplicação através do script `bin/app`.
4.  Alternativamente, o projeto pode ser executado diretamente pelo Gradle com o comando:
    - No Windows: `gradlew.bat run`
    - No Linux/Mac: `./gradlew run`

## Dados para Demonstração

Para testar a aplicação, utilize os seguintes dados de login que já vêm pré-configurados no arquivo `usuarios.json`:

- **Usuário Diretor:**
    - **Login:** `diretor`
    - **Senha:** `123`
- **Usuário Secretaria:**
    - **Login:** `secretaria`
    - **Senha:** `123`
- **Usuário Professor Padrão:**
    - **Login:** `professor`
    - **Senha:** `123`

*Existem outros logins para alunos e professores nos arquivos `.json` da raiz do projeto que podem ser utilizados para testes mais aprofundados.*

## Funcionalidades Principais

O sistema gerencia alunos, professores e as finanças de um cursinho. As funcionalidades são divididas por tipo de usuário:

- **Diretor**:
    - Acesso total ao sistema.
    - Gerenciar Alunos (CRUD - Criar, Ler, Atualizar, Excluir).
    - Gerenciar Professores (CRUD).
    - Lançar e editar notas de todas as matérias.
    - Acessar o painel financeiro completo (registrar gastos, pagamentos de alunos e funcionários).
    - Gerar relatório financeiro em Excel.
    - Gerar relatório de pessoas no console.

- **Secretaria**:
    - Gerenciar Alunos.
    - Gerenciar Professores.
    - Acessar o painel financeiro.

- **Professor**:
    - Lançar e editar notas apenas da sua matéria de especialidade.
    - Visualizar o histórico de alterações de notas.

- **Aluno**:
    - Visualizar um dashboard com seu desempenho geral e por matéria.
    - Acompanhar seu saldo devedor e histórico de pagamentos.
    - Realizar "pagamentos" (simulação).
    - Ver detalhes de todas as suas notas.