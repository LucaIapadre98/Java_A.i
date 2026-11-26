# Backend chat AI

Backend REST sviluppato con Spring Boot che permette a un frontend React di
conversare con un modello AI locale tramite Ollama.

Il progetto non usa una chiave API OpenAI e non invia i messaggi a servizi
esterni: Ollama gira sul tuo computer e riceve le richieste dal backend.

## Leggenda dei punti trattati

- [Tecnologie utilizzate](#tecnologie-utilizzate): tecnologie e strumenti usati dal progetto.
- [Come funziona il progetto](#come-funziona-il-progetto): percorso di una richiesta dalla chat fino ad Ollama.
- [Struttura del codice](#struttura-del-codice): ruolo delle principali classi Java.
- [Requisiti](#requisiti): software necessario per avviare il progetto.
- [Configurazione](#configurazione): indirizzo di Ollama, porta e modello configurato.
- [Avvio del backend](#avvio-del-backend): comando per avviare Spring Boot.
- [Avvio del frontend React](#avvio-del-frontend-react): comando per avviare l'interfaccia.
- [Verifica che Ollama funzioni](#verifica-che-ollama-funzioni): controlli e test diretto del modello.
- [Testare l'endpoint del backend](#testare-lendpoint-del-backend): richiesta di esempio da PowerShell.
- [Risposte ed errori](#risposte-ed-errori): codici HTTP restituiti dal backend.
- [Eseguire i test automatici](#eseguire-i-test-automatici): comando Maven per i test.
- [Problemi comuni](#problemi-comuni): soluzioni agli errori più frequenti.

## Tecnologie utilizzate

- Java 21
- Spring Boot 4
- Maven Wrapper
- Ollama
- REST API JSON

## Come funziona il progetto

Il percorso completo di una richiesta è:

```text
Frontend React
    -> POST /api/chat
    -> ChatController
    -> controlli di validazione
    -> ChatService
    -> Ollama locale /v1/chat/completions
    -> risposta JSON al frontend
```

1. Il frontend invia l'intera cronologia della chat.
2. `ChatController` riceve e valida la richiesta.
3. `ChatService` trasforma la cronologia nel formato richiesto da Ollama.
4. Ollama genera la risposta usando il modello configurato.
5. Il backend restituisce soltanto il testo generato al frontend.

Il backend non salva la cronologia sul database e non la conserva in memoria:
ogni richiesta contiene tutti i messaggi necessari.

## Struttura del codice

```text
src/main/java/it/lucai/chatbackend/
├── ChatBackendApplication.java
├── ChatController.java
├── ChatRequest.java
├── ChatResponse.java
├── ChatService.java
├── ChatCompletionRequest.java
└── ChatCompletionResponse.java
```

### ChatBackendApplication

È la classe principale dell'applicazione. Il metodo `main` avvia Spring Boot.

### ChatController

Espone l'endpoint `POST /api/chat`.

Permette inoltre le richieste dal frontend React che normalmente gira su
`http://localhost:5173` tramite `@CrossOrigin`.

Il controller verifica che l'ultimo messaggio abbia ruolo `user`: una nuova
richiesta deve sempre terminare con un messaggio dell'utente.

### ChatRequest

Rappresenta il corpo JSON inviato dal frontend.

Ogni messaggio contiene:

- `role`: `user` oppure `assistant`
- `content`: testo del messaggio

Le validazioni impediscono:

- una lista di messaggi vuota;
- più di 40 messaggi;
- ruoli diversi da `user` e `assistant`;
- contenuti vuoti;
- contenuti superiori a 8.000 caratteri.

### ChatService

Contatta Ollama usando `RestClient`.

Legge dalla configurazione:

- `ai.base-url`: indirizzo del server Ollama;
- `ai.model`: nome del modello da usare.

Il servizio invia una richiesta POST compatibile con l'API OpenAI a:

```text
http://localhost:11434/v1/chat/completions
```

Se Ollama non risponde, restituisce un errore HTTP `502 Bad Gateway`.
Se Ollama restituisce una risposta vuota o non valida, restituisce
`502 Bad Gateway`.

### ChatCompletionRequest

Definisce il JSON inviato a Ollama:

```json
{
  "model": "llama3.2:3b",
  "messages": [
    {
      "role": "user",
      "content": "Ciao"
    }
  ]
}
```

### ChatCompletionResponse

Descrive la risposta compatibile restituita da Ollama.
Il backend legge la prima scelta contenuta in `choices` e ne prende il
contenuto del messaggio.

### ChatResponse

Definisce la risposta JSON restituita al frontend:

```json
{
  "reply": "Ciao! Come posso aiutarti?"
}
```

## Requisiti

### 1. Java 21 o superiore

Controlla la versione installata:

```powershell
java -version
```

Il progetto usa Java 21, configurato nel file `pom.xml`.

### 2. Ollama

Installa Ollama in Windows con:

```powershell
irm https://ollama.com/install.ps1 | iex
```

Chiudi e riapri PowerShell, poi verifica l'installazione:

```powershell
ollama --version
```

Scarica il modello configurato dal progetto:

```powershell
ollama pull llama3.2:3b
```

Puoi avviare una prova della chat da terminale:

```powershell
ollama run llama3.2:3b
```

Per uscire dalla chat di Ollama:

```text
/bye
```

Ollama locale non richiede abbonamenti, chiavi API o crediti.
L'abbonamento è necessario soltanto per usare eventuali modelli remoti Cloud.

## Configurazione

I valori principali si trovano in
`src/main/resources/application.properties`:

```properties
spring.application.name=chat-backend
server.port=8080
ai.base-url=http://localhost:11434/v1
ai.model=llama3.2:3b
```

- `server.port=8080` rende disponibile il backend su porta 8080.
- `ai.base-url` indica l'indirizzo locale di Ollama.
- `ai.model` indica il modello scaricato e da usare.

Per cambiare modello, scaricalo prima:

```powershell
ollama pull <nome-modello>
```

Poi modifica `ai.model` con lo stesso nome.

## Avvio del backend

Apri PowerShell nella cartella principale del progetto e avvia:

```powershell
cd C:\Users\lucai\Desktop\Java_A.i
.\mvnw.cmd spring-boot:run
```

Su Git Bash puoi usare:

```bash
./mvnw spring-boot:run
```

I servizi devono restare aperti nello stesso momento:

1. Ollama;
2. Spring Boot;
3. il frontend React.

Quando parte correttamente, Spring Boot rimane in ascolto su:

```text
http://localhost:8080
```

## Avvio del frontend React

Apri un'altra finestra PowerShell nella cartella del frontend:

```powershell
npm install
npm run dev
```

Di solito il frontend sarà disponibile su:

```text
http://localhost:5173
```

Le richieste tra frontend e backend sono consentite da CORS soltanto per
quell'indirizzo nel controller attuale.

## Verifica che Ollama funzioni

Controlla la versione:

```powershell
ollama --version
```

Controlla i modelli installati:

```powershell
ollama list
```

Testa direttamente Ollama:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:11434/v1/chat/completions" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"model":"llama3.2:3b","messages":[{"role":"user","content":"Ciao"}]}'
```

## Testare l'endpoint del backend

Con Ollama e Spring Boot avviati, esegui in PowerShell:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/chat" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"messages":[{"role":"user","content":"Ciao"}]}'
```

La risposta attesa ha questo formato:

```json
{
  "reply": "Testo generato dal modello"
}
```

Esempio di conversazione con cronologia:

```json
{
  "messages": [
    {
      "role": "user",
      "content": "Come si chiama la capitale d'Italia?"
    },
    {
      "role": "assistant",
      "content": "Roma."
    },
    {
      "role": "user",
      "content": "Quanti abitanti ha?"
    }
  ]
}
```

L'ultimo elemento deve avere sempre `"role": "user"`.

## Risposte ed errori

| Situazione | Stato HTTP | Significato |
|---|---:|---|
| Messaggio valido | `200 OK` | Il modello ha restituito una risposta |
| Ultimo messaggio non user | `400 Bad Request` | Deve essere inviato un nuovo messaggio dell'utente |
| JSON o messaggio non valido | `400 Bad Request` | I dati non rispettano le validazioni |
| Ollama non raggiungibile | `502 Bad Gateway` | Il servizio locale non è avviato o non è raggiungibile |
| Risposta Ollama non valida | `502 Bad Gateway` | Ollama non ha restituito una scelta valida |

## Eseguire i test automatici

PowerShell:

```powershell
.\mvnw.cmd test
```

Git Bash:

```bash
./mvnw test
```

I test verificano l'avvio del contesto Spring e il comportamento del controller.
Nel test del controller il servizio AI viene simulato, quindi non viene contattato
Ollama.

## Problemi comuni

### `ollama` non è riconosciuto

Installa Ollama e riapri PowerShell:

```powershell
irm https://ollama.com/install.ps1 | iex
```

Verifica:

```powershell
ollama --version
```

### Il modello non è stato trovato

Scaricalo:

```powershell
ollama pull llama3.2:3b
```

### Il backend restituisce `502`

Controlla che Ollama sia attivo e raggiungibile:

```powershell
Invoke-WebRequest http://localhost:11434
```

Controlla inoltre che `ai.base-url` e `ai.model` siano corretti in
`application.properties`.

### Java non è disponibile

Verifica l'installazione:

```powershell
java -version
```

Installa una distribuzione Java 21 o superiore e riavvia il terminale.
