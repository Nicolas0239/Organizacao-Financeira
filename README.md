# organizacaofinanceira — Spring Boot + Spring Data JPA

![CI/CD](https://github.com/Nicolas0239/Organiza-o-Financeira/actions/workflows/ci-cd.yml/badge.svg)

API REST com usuários, transações (CRUD), dívidas (CRUD + cálculos) e banco relacional.

## Como rodar (JDK 17+ e Maven)
    mvn spring-boot:run                                       # H2 em arquivo (./data), sem instalar nada
    mvn spring-boot:run -Dspring-boot.run.profiles=postgres   # PostgreSQL (veja application-postgres.properties)
    mvn test                                                  # testes dos cálculos e das Strings

A API sobe em http://localhost:8080 . Autenticação: **HTTP Basic** (e-mail:senha); só o cadastro é público.

## Estrutura
- `model/`      entidades JPA: Usuario, Transacao (abstrata) -> Receita/Despesa, Divida
- `repository/` interfaces Spring Data (o Spring gera a implementação)
- `service/`    regras de negócio (@Transactional) e CalculadoraDivida
- `controller/` endpoints REST
- `dto/`        records de entrada/saída com Bean Validation
- `security/`   Spring Security + BCrypt
- `exception/`  exceções e GlobalExceptionHandler (respostas de erro em JSON)
- `util/`       TextoUtil (validação/formatação de Strings)

## Endpoints
| Método | Rota | Descrição |
|---|---|---|
| POST | /api/usuarios | cadastro (público) |
| GET / PUT | /api/usuarios/me | perfil / alterar nome |
| GET / POST | /api/transacoes | lista paginada (?de=&ate=&pagina=&tamanho=) / cria |
| GET / PUT / DELETE | /api/transacoes/{id} | lê / edita / exclui |
| GET / POST | /api/dividas | lista / cria |
| GET / PUT / DELETE | /api/dividas/{id} | lê / edita / exclui |
| GET | /api/dividas/{id}/amortizacao | tabela Price ou SAC |
| POST | /api/dividas/{id}/pagar | paga a próxima parcela e lança a despesa |
| GET | /api/dividas/{id}/atraso | parcela com multa 2% + mora 1% a.m. |
| GET | /api/dividas/{id}/quitacao | custo de quitar hoje e juros economizados |
| GET | /api/resumo | ganhos, gastos, saldo e situação das dívidas |

## Exemplos
    curl -X POST localhost:8080/api/usuarios -H "Content-Type: application/json" \
      -d '{"nome":"maria silva","email":"maria@email.com","cpf":"52998224725","senha":"abc123"}'

    curl -u maria@email.com:abc123 -X POST localhost:8080/api/transacoes -H "Content-Type: application/json" \
      -d '{"tipo":"RECEITA","descricao":"Salário","valor":3500.00,"data":"2026-11-05"}'

    curl -u maria@email.com:abc123 -X POST localhost:8080/api/dividas -H "Content-Type: application/json" \
      -d '{"descricao":"Notebook","credor":"Banco X","valorPrincipal":10000,
           "taxaMensalPercentual":2,"numeroParcelas":12,"dataInicio":"2026-10-10","sistema":"PRICE"}'

    curl -u maria@email.com:abc123 localhost:8080/api/dividas/1/amortizacao
    curl -u maria@email.com:abc123 -X POST localhost:8080/api/dividas/1/pagar
    curl -u maria@email.com:abc123 "localhost:8080/api/transacoes?de=2026-11-01&ate=2026-11-30"

## Banco de dados com Docker (PostgreSQL)
Requer apenas o Docker Desktop (ou Docker Engine + Compose).

**Opção A - banco no Docker, app na sua máquina (melhor para desenvolver):**

    docker compose up -d db
    mvn spring-boot:run -Dspring-boot.run.profiles=postgres

**Opção B - tudo em containers:**

    docker compose --profile app up --build

Comandos úteis:

    docker compose ps                  # ver se o banco está "healthy"
    docker compose logs -f db          # logs do banco
    docker compose down                # para os containers (os dados ficam no volume)
    docker compose down -v             # para e APAGA os dados
    docker exec -it organizacaofinanceira-db psql -U postgres -d financeiro   # abrir o SQL

Para ver os dados com uma ferramenta gráfica (DBeaver, pgAdmin, DataGrip), conecte em:
host `localhost`, porta `5432`, banco `financeiro`, usuário `postgres`, senha `postgres`.
Para mudar usuário/senha, copie `.env.example` para `.env` e edite.

## CI/CD (GitHub Actions)
O arquivo `.github/workflows/ci-cd.yml` faz, automaticamente:
1. **CI** (todo push e pull request): compila e roda `mvn verify` com Java 17.
2. **CD** (push na `main` ou tag `v*`, só se os testes passarem): constrói a imagem Docker e publica em
   `ghcr.io/<usuario>/<repositorio>`.

Rodar a imagem publicada (o nome é sempre em minúsculas):

    docker pull ghcr.io/nicolas0239/organiza-o-financeira:latest

Lançar uma versão: `git tag v1.0.0 && git push origin v1.0.0`
