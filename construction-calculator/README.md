# 🏗️ Calculadora de Materiais para Construção Residencial

**Projeto de Grafos — UNICEUB**  
Modelagem de plantas baixas como um grafo G=(V, A) para estimativa de materiais.

---

## 📐 Conceito Matemático

Este sistema modela a planta baixa de uma residência como um **grafo G=(V, A)**:

| Elemento | Conceito de Grafos | Descrição |
|---|---|---|
| **Pilar** | **Vértice (V)** | Ponto estrutural no plano (canto ou interseção) |
| **Parede** | **Aresta (A)** | Conexão entre dois pilares, carrega atributos físicos |

Essa abstração permite percorrer todas as paredes (arestas) para calcular totais de material de forma algorítmica.

---

## ✅ Funcionalidades

- **Canvas interativo** com grade no estilo blueprint
- Colocar pilares com clique do mouse
- Desenhar paredes arrastando de pilar a pilar
- Desfazer com `Ctrl+Z`
- Parâmetros configuráveis: altura/espessura das paredes, viga baldrame, tijolo, escala
- Envio dos dados para API Spring Boot
- Página de resultados com KPIs e detalhamento por parede

---

## 🧮 Fórmulas Utilizadas

### Volume de Concreto — Viga Baldrame
```
Volume_total = Σ (Largura_viga × Altura_viga × Comprimento_parede)
```

### Quantidade de Tijolos
```
Área_face_tijolo = Comprimento_tijolo × Altura_tijolo
Área_total_paredes = Σ (Comprimento_parede × Altura_parede)
Total_tijolos = ⌈ Área_total_paredes / Área_face_tijolo ⌉
```

### Comprimento Real da Parede
```
Comprimento = √((x₂−x₁)² + (y₂−y₁)²) × escala (m/px)
```

> **Simplificação:** portas e janelas são ignoradas — toda a superfície lateral é considerada como alvenaria sólida.

---

## 🛠️ Tecnologias

### Backend
| Tecnologia | Versão | Função |
|---|---|---|
| Java | 17 | Linguagem |
| Spring Boot | 3.2.5 | Framework Web/REST |
| Spring Data JPA | — | ORM / Persistência |
| H2 Database | — | Banco em memória |
| Lombok | — | Redução de boilerplate |
| Bean Validation | — | Validação de DTOs |

### Frontend
| Tecnologia | Função |
|---|---|
| HTML5 Canvas | Desenho interativo da planta |
| Vanilla JavaScript | Lógica do canvas e chamada à API |
| CSS3 | Layout e tema blueprint |
| Google Fonts | Share Tech Mono + Barlow |

---

## 📁 Estrutura do Projeto

```
construction-calculator/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/com/uniceub/construction/
        │   ├── ConstructionCalculatorApplication.java   ← Entry point
        │   ├── config/
        │   │   └── GlobalExceptionHandler.java          ← Tratamento de erros
        │   ├── controller/
        │   │   └── CalculationController.java           ← REST Controller
        │   ├── dto/
        │   │   └── CalculationDTOs.java                 ← Request / Response DTOs
        │   ├── entity/
        │   │   ├── Pillar.java                          ← Entidade Vértice
        │   │   └── Wall.java                            ← Entidade Aresta
        │   ├── repository/
        │   │   ├── PillarRepository.java
        │   │   └── WallRepository.java
        │   └── service/
        │       ├── BrickService.java                    ← Cálculo de tijolos
        │       ├── CalculationService.java              ← Orquestração
        │       └── FoundationService.java               ← Cálculo de concreto
        └── resources/
            ├── application.properties
            └── static/
                ├── index.html                           ← Canvas interativo
                ├── results.html                         ← Página de resultados
                ├── css/style.css
                └── js/
                    ├── app.js                           ← Lógica do canvas
                    └── results.js                       ← Renderização dos resultados
```

---

## 🚀 Como Executar

### Pré-requisitos
- Java 17 ou superior
- Maven 3.8+

### Passos

**1. Clone / extraia o projeto:**
```bash
unzip construction-calculator.zip
cd construction-calculator
```

**2. Compile e execute:**
```bash
mvn spring-boot:run
```

**3. Acesse no navegador:**
```
http://localhost:8080
```

**4. (Opcional) Console H2 para ver o banco de dados:**
```
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:constructiondb
User: sa  |  Password: (vazio)
```

---

## 📖 Como Usar a Interface

### Etapa 1 — Configurar Parâmetros (barra lateral esquerda)

| Campo | Descrição | Exemplo |
|---|---|---|
| **Metros por pixel** | Escala do desenho | `0.05` = 1 px = 5 cm |
| **Altura da Parede** | Pé-direito em metros | `2.80` m |
| **Espessura da Parede** | Largura da parede em metros | `0.15` m |
| **Altura da Viga** | Altura da viga baldrame | `0.30` m |
| **Largura da Viga** | Largura da viga baldrame | `0.15` m |
| **Comprimento do Tijolo** | Dimensão do tijolo | `0.19` m |
| **Altura do Tijolo** | Dimensão do tijolo | `0.09` m |

### Etapa 2 — Desenhar a Planta Baixa

1. **Clique** em qualquer ponto do canvas → adiciona um **pilar (vértice)**
2. **Clique e arraste** de um pilar para outro → cria uma **parede (aresta)**
3. Use `Ctrl+Z` para desfazer o último pilar ou parede
4. O comprimento real de cada parede é exibido no canvas em tempo real

### Etapa 3 — Calcular

1. Clique em **"⚙️ Calcular Materiais"**
2. O sistema envia os dados para a API e redireciona para a página de resultados

### Etapa 4 — Interpretar os Resultados

A página de resultados exibe:
- 🏗️ **Volume total de concreto** (m³) para a viga baldrame
- 🧱 **Total de tijolos** necessários
- 📐 **Área total das paredes** (m²)
- 📏 **Comprimento total** das paredes (m)
- Tabela detalhada por parede (aresta)

---

## 🌐 API REST

### `POST /api/v1/calculations/calculate`

**Request body:**
```json
{
  "pillars": [
    { "tempId": 1, "x": 100.0, "y": 100.0, "label": "P1" },
    { "tempId": 2, "x": 300.0, "y": 100.0, "label": "P2" }
  ],
  "walls": [
    { "startPillarTempId": 1, "endPillarTempId": 2, "height": 2.80, "thickness": 0.15 }
  ],
  "vigaHeight": 0.30,
  "vigaWidth":  0.15,
  "brickLength": 0.19,
  "brickHeight": 0.09,
  "scaleMetresPerPixel": 0.05
}
```

**Response body:**
```json
{
  "totalPillars": 2,
  "totalWalls": 1,
  "totalWallLength": 10.0,
  "totalWallArea": 28.0,
  "totalConcreteVolume": 0.45,
  "totalBricks": 1645,
  "vigaHeight": 0.30,
  "vigaWidth":  0.15,
  "brickLength": 0.19,
  "brickHeight": 0.09,
  "brickSurfaceArea": 0.0171,
  "wallDetails": [...]
}
```

---

## 👥 Autores

Projeto desenvolvido para a disciplina de Desenvolvimento de Sistemas — UNICEUB.
Esse projeto foi criado usando Inteligência Artificial

---

## 📄 Licença

Este projeto é de uso acadêmico.
