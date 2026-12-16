RecipeGenerator
===============

***An full-stack web application designed for your caloric needs.***

Using a customized version of the [Tholos-2B](https://huggingface.co/eschatialabs/Tholos-2B) model, the user can generate easy-to-follow recipes from the ingredients provided and the preferred culinary tradition of the final dish.  
Additionally, by creating an account, your allergies and dietary restrictions will be tracked, providing useful context for future recipes.

The source material for the allergies and restrictions can be found below:

+ EUFIC: [List Of The Most Common 14 Allergens](https://www.eufic.org/en/?ACT=115&path=global%2Fpdf%2Flist-of-the-14-most-common-food-allergens)

+ World Health Organization (Western Pacific Region): [What Should I Know About Dietary Restrictions](https://www.who.int/docs/default-source/wpro---documents/posters/food-safety/dietary-restrictions-infographic---digital---english-wpro.pdf)

+ Yale University (Chaplain's Office): [Religious Eating Guide](https://chaplain.yale.edu/faith-communities-at-yale/religious-eating-guide)


## Features
+ **Authentication** - create and access your account to generate recipes tailored to your specific dietary restrictions and allergies;

+ **Recipe Constraint Validation** - ingredient list is checked <u>post-generation</u>, preventing hallucination of forbidden ingredients in the final recipe;  
+ **Responsive and PWA Frontend** - GUI adjusts to device dimensions for improved user experience;
+ **Prompt Box** - list the required ingredients, specifying the quantity for each ingredient; and include unit of measurement if needed;
+ **Search Bar with Defined Datalist** - select the culinary tradition / influence the final dish should be influenced by (East Asian, Mediterranean, Western, etc.);


## Flow Diagram
```mermaid
flowchart TD
    A[Open the app] --> B{Have an account?}

    B -- NO --> C[Register<br/>choose userName + password]
    C --> D[Set allergies & dietary restrictions<br/>from the curated lists]
    D --> E[Home: prompt box]

    B -- YES --> F[Log in]
    F --> E

    E --> G[Enter ingredients<br/>name + quantity, optional unit]
    G --> H[Pick culinary tradition<br/>from the search input]
    H --> I[Click Generate]

    I --> J[Wait for the recipe model runs\ngenerate -> validate -> repair]
    J --> K[Recipe shown:<br/>title, ingredients, steps]

    K --> L{Generate another?}
    L -- YES --> E
    L -- NO --> M[Done]
```

## Tech Stack

### Backend

+ **Java 21 / Spring Boot 4.1.2**

+ **Spring AI** - `ChatClient`, structured output via `.entity(RecipeDTO.class, spec -> spec.useProviderStructuredOutput().validateSchema())`
+ **Ollama 0.40.22** - local inference runtime; model served via llama.cpp runner
+ **Spring Data JPA / MySQL 8.0.46**
+ **Spring Security** - session auth for register/login
+ **springdoc-openapi** - API documentation

### Frontend

+ **Angular 20** (`@angular/core ^20.1.0`) - standalone components

+ **Angular Service Worker** (`@angular/service-worker ^20.3.35`) - PWA support
+ **RxJS ~7.8** - reactive state
+ **TypeScript ~5.8**
+ **Service Worker / PWA** - offline shell and installable app
+ **Standalone components**, signals/rxjs-based state
+ **Prettier** - HTML formatting via `prettier` override
+ **HTML5 / CSS3** - modern Web standards


## Installation

### Prerequisites

+ JDK 21
+ Node 20+ and npm
+ MySQL running locally
+ [Ollama](https://ollama.com/download) installed and running
+ [MySQL Workbench](https://dev.mysql.com/downloads/workbench) installed

### 1. Pull and customize the model

```bash
ollama pull mertkayacs/tholos-2b:Q4_K_M
```

Then create a Modelfile to bake in context/thread settings:
```text
FROM mertkayacs/tholos-2b:Q4_K_M
PARAMETER num_ctx 4096
PARAMETER num_thread 6
```

```bash
ollama create little-tholos -f ./Modelfile
```

### 2. Warm up the model (recommended)

The model unloads after 5 minutes of idle by default. To keep it resident and handle one request at a time, set these Windows user environment variables (**server-level** - they cannot go in a Modelfile), then restart Ollama:

```text
OLLAMA_KEEP_ALIVE=-1
OLLAMA_NUM_PARALLEL=1
```

Warm the model without an interactive session:

```bash
curl -sf -m 60 http://localhost:11434/api/generate -d "{\"model\": \"little-tholos\", \"prompt\": \"\", \"stream\": false}"
```

> Note: do *not* leave an ollama run session open while using the API. An interactive session holds the runner and contends with API requests, which manifests as hangs.

### 3. Backend

```bash
cd backend
```

In the `src/main/resources` directory, create a file called `application-dev.properties` with the following content:

```properties
spring.datasource.username=root
spring.datasource.password=<your MySQL connection password>
spring.datasource.url=jdbc:mysql://localhost:3306/db_users
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=little-tholos
```

Run the application
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Server should run at http://localhost:[PORT]/api/v1/recipegen .

### 4. Frontend

```bash
cd ../frontend
npm install
ng serve
```


## API Documentation

Once running, OpenAPI docs are available at:
+ **Swagger UI**: http://localhost:[PORT]/swagger-ui.html

+ **OpenAPI JSON**: http://localhost:[PORT]/v3/api-docs

### Endpoints

<table border="1px solid #fff" style="border-collapse: collapse; width: 100%; text-align: center">
  <thead style="background-color: #464545">
    <tr>
      <th style="padding: 8px; border: 1px solid #fff; 
      text-align: center">Method</th>
      <th style="padding: 8px; border: 1px solid #fff;
      text-align: center">Path</th>
      <th style="padding: 8px; border: 1px solid #fff;
      text-align: center">Description</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td style="padding: 8px; border: 1px solid #fff;"><code>POST</code></td>
      <td style="padding: 8px; border: 1px solid #fff;"><code>/auth/register</code></td>
      <td style="padding: 8px; border: 1px solid #fff;">Create an account</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #fff;"><code>POST</code></td>
      <td style="padding: 8px; border: 1px solid #fff;"><code>/auth/login</code></td>
      <td style="padding: 8px; border: 1px solid #fff;">Log in</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #fff;"><code>GET</code></td>
      <td style="padding: 8px; border: 1px solid #fff;"><code>/ping</code></td>
      <td style="padding: 8px; border: 1px solid #fff;">Health check</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #fff;"><code>GET</code></td>
      <td style="padding: 8px; border: 1px solid #fff;"><code>/allergies</code></td>
      <td style="padding: 8px; border: 1px solid #fff;">List all supported allergens</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #fff;"><code>GET</code></td>
      <td style="padding: 8px; border: 1px solid #fff;"><code>/dietary-restrictions</code></td>
      <td style="padding: 8px; border: 1px solid #fff;">List all supported restrictions</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #fff;"><code>GET</code></td>
      <td style="padding: 8px; border: 1px solid #fff;"><code>/users/{userName}/allergies</code></td>
      <td style="padding: 8px; border: 1px solid #fff;">Allergies linked to a user</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #fff;"><code>GET</code></td>
      <td style="padding: 8px; border: 1px solid #fff;"><code>/users/{userName}/restrictions</code></td>
      <td style="padding: 8px; border: 1px solid #fff;">Restrictions linked to a user</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #fff;"><code>POST</code></td>
      <td style="padding: 8px; border: 1px solid #fff;"><code>/generate-recipe</code></td>
      <td style="padding: 8px; border: 1px solid #fff;">Generate a recipe</td>
    </tr>
  </tbody>
</table>

### `POST /generate-recipe`

Request:
```json
{
  "userName": "Joe",
  "culinaryTradition": "Mediterranean",
  "ingredients": [
    { "name": "spaghetti", "quantity": "100 grams" },
    { "name": "tomato sauce", "quantity": "1 cup" }
  ]
}
```

Response:
```json
{
  "recipe": {
    "title": "Simple Mediterranean Spaghetti",
    "ingredients": [
      { "name": "spaghetti", "quantity": "100 grams" },
      { "name": "tomato sauce", "quantity": "1 cup" }
    ],
    "steps": ["..."]
  },
  "timestamp": "2026-12-13T14:00:59.444084700Z"
}
```

## Design Notes & Limitations

The model is treated as unreliable. Constraints are enforced by deterministic code after generation, not by prompt instructions alone. The prompt *steers*; the validator *guarantees*.

At most **one** religious restriction per user - a product assumption (most users follow one religious dietary law). Enforced in the backend; Halal + Kosher overlap, as an example, is deliberately unsupported.

Curated corpus - restrictions and allergens come from the three sources listed above; the system supports exactly this set. Extending the corpus is a *data* change (AllergyRegistry / DietaryRestrictionRegistry), not a *code* change.

Hardware constraint - the model is small (~2.2 GB, Q4_K_M) so it fits on a 4 GB GPU. A larger model causes VRAM oversubscription and thrashing; the model choice is driven by the target hardware.