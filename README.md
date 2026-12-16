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
+ **Dropdown Menu** - select the culinary tradition / influence the final dish should be influenced by (East Asian, Mediterranean, Western, etc.);


## Flow Diagram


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
+ PostgreSQL running locally
+ [Ollama](https://ollama.com/download) installed and running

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

## API Documentation