# Backend chat AI
Backend REST in Spring Boot per una chat React con un modello AI locale tramite Ollama.

## Requisiti
- Java 21 o superiore
- Ollama installato e avviato

## Preparare Ollama

Scarica un modello locale:

```bash
ollama pull llama3.2:3b
```

```
/bye -> Per uscire dalla chat del modello.
```

Ollama deve restare attivo sul PC e ascoltare su `http://localhost:11434`. Backend e modello non richiedono una chiave API OpenAI.

## Avviare il backend

Esegui il comando dalla cartella principale del backend.

PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Git Bash:

```bash
./mvnw spring-boot:run
```

Il server parte su `http://localhost:8080`.

## Endpoint chat
`POST /api/chat`

Invia l'intera cronologia della conversazione; il backend non la salva.
```json
{
  "messages": [
    { "role": "user", "content": "Ciao!" }
  ]
}
```

I ruoli supportati sono `user` e `assistant`; l'ultimo messaggio deve essere `user`. La risposta ha questa forma:
```json
{
  "reply": "Ciao! Come posso aiutarti?"
}
```

Le richieste dal frontend React su `http://localhost:5173` sono abilitate via CORS.


Find files matching `**/*.java`

Read 
Completed with input: {
  "path": "C:\\Users\\lucai\\Desktop\\Java_A.i\\src\\main\\java\\it\\lucai\\chatbackend\\ChatBackendApplication.java"
}

Read 
Completed with input: {
  "path": "C:\\Users\\lucai\\Desktop\\Java_A.i\\src\\main\\java\\it\\lucai\\chatbackend\\ChatController.java"
}

Read 
Completed with input: {
  "path": "C:\\Users\\lucai\\Desktop\\Java_A.i\\src\\main\\java\\it\\lucai\\chatbackend\\ChatRequest.java"
}

Read 
Completed with input: {
  "path": "C:\\Users\\lucai\\Desktop\\Java_A.i\\src\\main\\java\\it\\lucai\\chatbackend\\ChatResponse.java"
}

Read 
Completed with input: {
  "path": "C:\\Users\\lucai\\Desktop\\Java_A.i\\src\\main\\java\\it\\lucai\\chatbackend\\ChatService.java"
}

Read 
Completed with input: {
  "path": "C:\\Users\\lucai\\Desktop\\Java_A.i\\src\\main\\java\\it\\lucai\\chatbackend\\OpenAiChatCompletionRequest.java"
}

Read 
Completed with input: {
  "path": "C:\\Users\\lucai\\Desktop\\Java_A.i\\src\\main\\java\\it\\lucai\\chatbackend\\OpenAiChatCompletionResponse.java"
}

Read 
Completed with input: {
  "path": "C:\\Users\\lucai\\Desktop\\Java_A.i\\src\\test\\java\\it\\lucai\\chatbackend\\ChatBackendApplicationTests.java"
}

Read 
Completed with input: {
  "path": "C:\\Users\\lucai\\Desktop\\Java_A.i\\src\\test\\java\\it\\lucai\\chatbackend\\ChatControllerTests.java"
}

Certo. Nel backend ci sono **7 file Java applicativi** e **2 file di test**. Il percorso di una richiesta è: `ChatRequest` → `ChatController` → `ChatService` → OpenAI → `ChatResponse`.

### Codice dell’applicazione

- `ChatBackendApplication.java`  
  È il punto di avvio dell’applicazione. `main` avvia Spring Boot; `@SpringBootApplication` permette a Spring di configurare il progetto e trovare i componenti, come controller e servizi.

- `ChatRequest.java`  
  Rappresenta i dati che il frontend invia al backend. Contiene la lista dei messaggi della conversazione, ognuno con `role` (`user` o `assistant`) e `content` (il testo). Le annotazioni controllano che la lista non sia vuota e non superi 40 messaggi, che il ruolo sia valido e che il testo non sia vuoto né più lungo di 8.000 caratteri. `record` è una forma compatta di classe per contenere dati.

- `ChatController.java`  
  Espone l’endpoint `POST /api/chat`. Riceve e valida il `ChatRequest`, controlla che l’ultimo messaggio sia dell’utente e passa la richiesta al servizio. `@CrossOrigin` consente al frontend in sviluppo su `http://localhost:5173` di chiamarlo.

- `ChatService.java`  
  Contiene la logica per contattare OpenAI: prepara la richiesta, invia la cronologia e restituisce il testo generato. Legge la chiave API dalla configurazione `OPENAI_API_KEY`; se manca, risponde con un errore `503`. Se OpenAI non risponde o restituisce un errore, segnala il problema invece di inventare una risposta.

- `OpenAiChatCompletionRequest.java`  
  Definisce il formato della richiesta inviata a OpenAI: il modello da usare e i messaggi della conversazione.

- `OpenAiChatCompletionResponse.java`  
  Descrive la risposta ricevuta da OpenAI. Il codice legge la prima scelta (`choices`) e il testo del messaggio generato.

- `ChatResponse.java`  
  Definisce la risposta restituita al frontend, con un campo `reply`, per esempio: `{"reply":"Ciao!"}`.

### Test

- `ChatBackendApplicationTests.java`  
  Verifica che il contesto Spring Boot si avvii correttamente.

- `ChatControllerTests.java`  
  Verifica che l’endpoint accetti una richiesta valida e restituisca la risposta prevista, e che rifiuti una conversazione il cui ultimo messaggio sia dell’assistente. In questi test il servizio AI è simulato: non viene contattato OpenAI.