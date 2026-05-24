# Gestão de Escala de Plantões — MVP

## Tecnologias utilizadas

- **Backend:** Java 21 + Spring Boot 3.5 + Maven
- **Banco de dados:** PostgreSQL 16 (via Docker Compose)
- **Frontend:** Flutter 3.44 (Web)
- **Testes:** JUnit 5 + Mockito

## Como executar

### Pré-requisitos
- Java 21+
- Maven 3.9+
- Docker Desktop
- Flutter 3.44+

### 1. Subir o banco de dados
```bash
docker-compose up -d
```

### 2. Subir o backend
```bash
mvn spring-boot:run
```
A API ficará disponível em `http://localhost:8080`

### 3. Subir o frontend
```bash
cd C:\projetos-flutter\plantoes_app
flutter run -d chrome
```

## Endpoints da API

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | http://localhost:8080/api/profissionais | Lista profissionais (filtro por categoria, ordem alfabética) |
| POST | http://localhost:8080/api/profissionais | Cadastra profissional |
| PUT | http://localhost:8080/api/profissionais/{id} | Atualiza profissional |
| DELETE | http://localhost:8080/api/profissionais/{id} | Remove profissional |
| POST | http://localhost:8080/api/plantoes | Cria plantão |
| DELETE | http://localhost:8080/api/plantoes/{id} | Remove plantão por ID |
| DELETE | http://localhost:8080/api/plantoes/por-data?profissionalId=&data= | Remove plantão por profissional e data |
| GET | http://localhost:8080/api/plantoes/escala?dataInicio= | Grade semanal |

## Regras de negócio

1. **Conflito de dia:** Um profissional não pode ter dois plantões no mesmo dia e turno
2. **Limite semanal:** A soma das horas alocadas na semana não pode ultrapassar a carga horária contratada (Manhã/Tarde = 6h, Noite = 12h)

## Decisões técnicas

### Por que enum para Categoria e Turno?
O desafio define valores fixos. Em produção, evoluiria para uma tabela de domínio no banco, permitindo que o administrador gerencie categorias sem novo deploy.

### Por que os turnos têm horas fixas no enum?
Centraliza a regra de negócio — evita cálculos espalhados pelo código. Se um turno mudar de duração, só muda um lugar.

### Por que DTOs separados das entidades?
Separa a camada de persistência da camada de API. A resposta pode ter campos calculados (horasAlocadas, limiteAtingido) sem poluir a entidade.

### Por que a lógica está no Service e não no Controller?
Controllers devem apenas receber e devolver dados. Regras de negócio no Service facilitam testes unitários e reuso.

### Banco de dados
PostgreSQL via Docker Compose. A escolha permite reproduzir o ambiente facilmente em qualquer máquina com um único comando.

### Ordenação alfabética
Profissionais são listados em ordem alfabética por nome em todas as telas, facilitando a localização visual na grade semanal.

### Exclusão de plantão
Plantões podem ser excluídos por ID ou por profissional + data, oferecendo flexibilidade tanto para integrações quanto para uso direto via interface.

### Limitação conhecida
Profissionais com carga de 40h/semana não conseguem atingir exatamente esse limite com os turnos disponíveis (6h e 12h não geram múltiplos de 40). Em produção, adicionaria um turno de 8h ou revisaria as cargas horárias com o cliente.

## Testes

```bash
mvn test
```

6 testes unitários cobrindo as duas regras de negócio obrigatórias:
- Rejeitar plantão duplicado no mesmo dia
- Permitir plantão sem conflito
- Rejeitar plantão que ultrapassa carga horária
- Permitir plantão dentro da carga horária
- Permitir plantão exatamente no limite
- Rejeitar qualquer plantão quando carga está no limite