# AACorn - Visual AAC Communication Board

## Team Information

### Team Members

- Harleen Sidhu
- Ruoshui Deng
- Ruohan Tang
- Paul Zhao

## Project description

### Domain

AACorn is a Java Swing application for augmentative and alternative communication (AAC), designed for autistic children aged 5–12 with limited functional speech. Children build spoken requests from a six-tile starter board or use Help, Stop and Break shortcuts. Caregivers customize vocabulary and action–thing links, review history and suggestions, and manage PIN access.

<p align="center">
  <img src="docs/images/aacorn-mascot.png" width="420" alt="AACorn mascot">
</p>

<p align="center">
  <strong>Mascot designed by Ruoshui Deng for project branding.</strong>
</p>

## User stories

1. **US1:** As a child, I want to select, repeat and remove pictograms to build requests and access essential messages.
2. **US2:** As a caregiver, I want to search for, add and remove pictograms and manage links to personalize the board.
3. **US3:** As a child, I want to hear my message spoken aloud so others can understand me.
4. **US4:** As a caregiver, I want to review past messages to understand the child's communication over time.
5. **US5:** As a caregiver, I want to manage PIN-based access to prevent accidental access to caregiver controls.
6. **US6:** As a caregiver, I want vocabulary suggestions from history and common vocabulary to choose things to link to an action.

## Use cases

### UC1 – Build a Request (US1)

- **Primary actor:** Child
- **Preconditions:** The child is in communication mode.
- **Trigger:** The child starts building a request.
- **Success outcome:** A non-empty request is displayed and ready to speak.

**Main success scenario:**

1. The system displays the pictograms, current message and shortcuts.
2. The child selects a pictogram.
3. The system appends the selection and updates the preview (e.g., "I want water.").
4. The child repeats steps 2–3 as needed.

**Extensions:**

- **1a.** The board is empty. The system indicates that no pictograms are available. The child can still use the shortcuts (2b).
- **2a.** The child repeats a selection. The system appends another occurrence.
- **2b.** The child selects Help, Stop or Break.
  1. The system displays "I need HELP.", "Please STOP." or "I need a BREAK." and invokes UC3.
  2. The system preserves the unfinished draft and restores its preview after the speech attempt. If the draft is empty, the shortcut message remains displayed until the next request update.
- **3a.** The request begins with an action. The system inserts "to" after "I want".
- **3b.** The child removes the last selection. The system updates the preview.
- **3c.** The child clears the request or requests caregiver access. The system discards the draft without recording it.

### UC2 – Customize the Board (US2)

- **Primary actor:** Caregiver
- **Preconditions:** The caregiver is in caregiver mode.
- **Trigger:** The caregiver requests to customize the board.
- **Success outcome:** Vocabulary changes are saved and displayed. Main-board changes are available in communication mode.

**Main success scenario:**

1. The system displays the board and its capacity.
2. The caregiver searches for pictograms by keyword.
3. The system displays matching pictograms and their word types.
4. The caregiver selects a pictogram and its word type, then requests to add it to the board.
5. The system validates and saves the addition, then displays the updated board.

**Extensions:**

- **2a.** The caregiver requests to remove a pictogram.
  1. If the pictogram is an action with linked things, the system requests confirmation.
  2. The system removes the pictogram and its links, if any, saves the changes and displays the updated vocabulary.
  3. Cancellation leaves the vocabulary unchanged.
- **2b.** The caregiver requests to unlink a thing from an action. The system saves and displays the updated associations without removing any independent board tile.
- **3a.** The keyword is empty, no results are found or the search fails. The system displays feedback and leaves the board unchanged.
- **4a.** The caregiver requests to link a result as a thing to an existing action. The system validates, saves and displays the association without changing the main board. Accepted UC6 suggestions follow the same operation.
- **5a.** The pictogram is a duplicate or the board is full (six tiles by default). The system rejects the addition.
- **5b.** The association is invalid, duplicated or exceeds six things per action. The system rejects the link.
- **5c.** An edit cannot be saved. The system reports the failure and retains the previously saved vocabulary.

### UC3 – Speak a Message (US3)

- **Primary actor:** Child
- **Preconditions:** The child is in communication mode; no message is being spoken.
- **Trigger:** The child requests speech or selects a UC1 shortcut.
- **Success outcome:** The message is spoken and recorded with a timestamp.

**Main success scenario:**

1. The system obtains the non-empty request text.
2. The system speaks the message, preventing further editing and speech requests during playback.
3. The system records the message with its timestamp.
4. The system clears the draft, displays the empty request and restores the controls.

**Extensions:**

- **1a.** The draft is empty. Normal speech is unavailable; nothing is spoken or recorded.
- **1b.** The child selects Help, Stop or Break. The system uses the fixed shortcut text, follows steps 2–3, preserves the draft and restores the controls.
- **2a.** Speech fails. The system reports the failure, preserves the draft, restores the controls and records nothing.
- **3a.** Saving fails after speech succeeds.
  1. The system reports that the message was spoken but not saved.
  2. The system clears a normal draft to avoid repetition or preserves it for a shortcut.
  3. The system restores the controls.

### UC4 – View Communication History (US4)

- **Primary actor:** Caregiver
- **Preconditions:** The caregiver is in caregiver mode.
- **Trigger:** The caregiver requests to view communication history.
- **Success outcome:** Saved messages are displayed in chronological order.

**Main success scenario:**

1. The system retrieves the saved messages.
2. The system sorts them by timestamp, oldest first.
3. The system displays message text and times grouped by day.

**Extensions:**

- **1a.** The history is empty. The system displays "No messages yet."

### UC5 – Manage Caregiver Access (US5)

- **Primary actor:** Caregiver responsible for the local installation
- **Preconditions:** The application is in communication mode.
- **Trigger:** The caregiver requests access to caregiver mode.
- **Success outcome:** Caregiver mode opens after a valid PIN is established or verified. Subsequent entry requires the saved PIN.

**Main success scenario:**

1. No PIN is configured. The system prompts for a four-digit PIN.
2. The caregiver enters the PIN.
3. The system validates and saves it.
4. The system opens caregiver mode.

**Extensions:**

- **1a.** A PIN is already configured.
  1. The system requests the existing PIN.
  2. The caregiver enters the PIN.
  3. A matching PIN grants access without changing the saved PIN.
- **1b.** The caregiver requests to reset an existing PIN.
  1. The system requests the current PIN and a new four-digit PIN.
  2. The caregiver enters both PINs.
  3. If both are valid and the current PIN matches, the system saves the new PIN and opens caregiver mode.
  4. Invalid input leaves the saved PIN unchanged and produces an error. Cancellation returns to the login prompt.
- **2a.** The caregiver cancels authentication. The system returns to communication mode without changing the PIN.
- **3a.** The PIN format is invalid or the existing PIN is incorrect. The system reports the error, denies access and preserves the saved PIN.
- **3b.** The PIN cannot be saved. The system reports the failure, denies access and retains the previous state.

### UC6 – Review Vocabulary Suggestions (US6)

- **Primary actor:** Caregiver
- **Preconditions:** The caregiver is in caregiver mode; an action exists on the main board.
- **Trigger:** The caregiver selects an action while customizing the board.
- **Success outcome:** Suggestions are displayed for review without automatically changing the saved vocabulary.

**Main success scenario:**

1. The caregiver selects an action.
2. The system finds things in previous messages containing that action, ranks them by frequency and breaks ties by recency. It supplements them with starter vocabulary and excludes duplicates and existing links.
3. The system displays up to six suggestions, including usage information when available.
4. The caregiver reviews the suggestions and may accept one. The system invokes UC2 to link the selected thing.

**Extensions:**

- **2a.** No eligible suggestions exist. The system displays feedback and directs the caregiver to search.
- **2b.** Starter vocabulary cannot be retrieved. The system offers eligible history suggestions, if available.
- **4a.** The caregiver declines or exits. The saved vocabulary remains unchanged.
- **4b.** The proposed link is invalid or the action already has six linked things. UC2 rejects the edit without changing the saved vocabulary.


## Minimal Viable Product (MVP)

| Team Member | MVP Use Case(s) |
|---|---|
| Ruoshui Deng | UC1 - Build a Request; UC5 - Manage Caregiver Access |
| Ruohan Tang | UC4 - View Communication History; UC6 - Review Vocabulary Suggestions |
| Harleen Sidhu | UC3 - Speak a Message |
| Paul Zhao | UC2 - Customize the Board |

Each lead owns the interactor, boundaries, controller, presenter, UI integration and tests for their use cases, in coordination with the team.

## Entities

- `Pictogram`: immutable symbol; equality and hashing use its ID.
- `WordType`: `ACTION` (verb) or `THING` (noun).
- `CommunicationBoard`: ordered, duplicate-free vocabulary; configurable capacity (default six).
- `LinkedVocabulary`: separate action–thing links; up to six distinct things per action.
- `CommunicationDraft`: ordered, repeatable selections; formats action-first requests and rejects empty messages.
- `CommunicationMessage`: immutable, non-empty message with text and timestamp.
- `ChildProfile`: one child's board, links and append-only history.

## API Usage

**API Name:** ARASAAC Data API  
**Documentation:** [ARASAAC Data API](https://arasaac.org/developers/api)  
**How it is used in the program:** `ArasaacDataAccessObject` implements `PictogramSearchDataAccessInterface`, converting JSON results into pictogram IDs, labels, image URLs and types. Use the matching keyword entry (or first non-blank entry) for both label and type. Type 3 maps to `ACTION`; all others, including missing types, map to `THING`. The API supplies starter tiles, UC2 searches and UC6 starter suggestions. Images load asynchronously with caching. Failed starter lookups use text-only tiles; failed searches leave the board unchanged. Tests use simulated HTTP responses. A live search for `water` returned HTTP 200 and a JSON array on November 29, 2026 ([PR #26](https://github.com/TropicalFish041/AACorn-Visual-AAC-Communication-Board/pull/26)):

```bash
curl --fail --silent --show-error \
  --output /tmp/aacorn-water.json \
  --write-out 'HTTP %{http_code}\n' \
  'https://api.arasaac.org/api/pictograms/en/search/water'
```

Pictograms by Sergio Palao for [ARASAAC](https://arasaac.org), owned by the Government of Aragón, licensed CC BY-NC-SA. See [terms of use](https://arasaac.org/terms-of-use).

## Design Diagrams

### Clean Architecture Diagram

![AACorn Clean Architecture diagram](docs/images/clean-architecture.png)

The diagram illustrates how AACorn's classes and interfaces are organized across the four layers of Clean Architecture. The arrows represent key source-code dependencies, demonstrating the Dependency Rule and dependency inversion through use-case boundaries and data-access interfaces.

### UML Class Diagram

```mermaid
classDiagram
    class WordType {
        <<enumeration>>
        ACTION
        THING
    }
    class Pictogram {
        -int id
        -String label
        -String imageLocation
        -WordType type
        +getId() int
        +getLabel() String
        +getImageLocation() String
        +getType() WordType
        +isAction() boolean
        +isThing() boolean
        +equals(Object) boolean
        +hashCode() int
        +toString() String
    }
    class CommunicationBoard {
        +int DEFAULT_CAPACITY$
        -int capacity
        -List~Pictogram~ pictograms
        +addPictogram(Pictogram) void
        +removePictogram(Pictogram) void
        +contains(Pictogram) boolean
        +isFull() boolean
        +isEmpty() boolean
        +size() int
        +getCapacity() int
        +getPictograms() List~Pictogram~
    }
    class LinkedVocabulary {
        +int MAX_THINGS_PER_ACTION$
        -Map links
        +link(Pictogram action, Pictogram thing) void
        +unlink(Pictogram action, Pictogram thing) void
        +removeAllLinks(Pictogram action) void
        +removeLinksNotOn(CommunicationBoard) void
        +getThings(Pictogram action) List~Pictogram~
        +hasThings(Pictogram action) boolean
        +getLinkedActions() List~Pictogram~
    }
    class CommunicationDraft {
        -String sentenceStarter
        -List~Pictogram~ selectedPictograms
        +addPictogram(Pictogram) void
        +removeLastPictogram() Pictogram
        +removePictogramAt(int) Pictogram
        +repeatPictogramAt(int) void
        +clear() void
        +isEmpty() boolean
        +size() int
        +getSelectedPictograms() List~Pictogram~
        +previewText() String
        +buildMessage(LocalDateTime) CommunicationMessage
    }
    class CommunicationMessage {
        -List~Pictogram~ selectedPictograms
        -String text
        -LocalDateTime timestamp
        +getSelectedPictograms() List~Pictogram~
        +getText() String
        +getTimestamp() LocalDateTime
    }
    class ChildProfile {
        -CommunicationBoard board
        -LinkedVocabulary links
        -List~CommunicationMessage~ history
        +getBoard() CommunicationBoard
        +getLinks() LinkedVocabulary
        +addMessage(CommunicationMessage) void
        +getHistory() List~CommunicationMessage~
        +hasHistory() boolean
    }
    ChildProfile --> "1" CommunicationBoard : board
    ChildProfile --> "1" LinkedVocabulary : links
    ChildProfile --> "0..*" CommunicationMessage : history
    CommunicationBoard --> "0..*" Pictogram : vocabulary
    LinkedVocabulary --> "0..*" Pictogram : action to things
    Pictogram --> "1" WordType : type
    CommunicationDraft --> "0..*" Pictogram : selections
    CommunicationMessage --> "1..*" Pictogram : selections
    CommunicationDraft ..> CommunicationMessage : builds
```

### Sequence Diagrams

**UC4 – View History**

```mermaid
sequenceDiagram
    actor Caregiver
    participant V as HistoryPanel
    participant C as ViewHistoryController
    participant I as ViewHistoryInteractor
    participant D as ViewHistoryDataAccessInterface
    participant P as ViewHistoryPresenter
    participant M as ViewHistoryViewModel
    Caregiver->>V: Open history
    V->>C: execute()
    C->>I: execute()
    I->>D: getHistory()
    D-->>I: messages
    I->>I: Sort by timestamp
    I->>P: prepareSuccessView(outputData)
    P->>M: Update state and firePropertyChange()
    M-->>V: Property change
    V-->>Caregiver: Display history or empty state
```

**UC1 and UC3 – Speak a built request or an essential message (successful path)**

```mermaid
sequenceDiagram
    actor Child
    participant V as MainBoardPanel
    participant C as SpeakMessageController
    participant W as Worker executor
    participant I as SpeakMessageInteractor
    participant T as TextToSpeechInterface
    participant D as SpeakMessageDataAccessInterface
    participant P as SpeakMessagePresenter
    participant M as SpeakMessageViewModel
    Child->>V: Speak or select Help, Stop or Break
    V->>V: Display shortcut if selected and disable controls
    V->>C: speak() or speakCore(action)
    C->>W: execute(Runnable)
    W->>I: Execute speech request
    I->>T: speak(message text)
    T-->>I: Playback completes
    opt Normal request
        I->>I: Clear draft
    end
    I->>D: saveMessage(message)
    I->>P: prepareSuccessView(outputData)
    P->>M: Update state on Swing EDT
    M-->>V: Property change
    V->>V: Refresh request and re-enable controls
```

## How to run

Requires JDK 11+, Maven, a desktop GUI and internet access for live ARASAAC requests. Open the cloned repository as a Maven project in IntelliJ IDEA and run `app.Main` from the repository root.

Speech uses PowerShell/System.Speech (Windows), `say` (macOS), or `espeak-ng`/`espeak` (Linux; install if needed). Enable audio output.

The caregiver PIN is stored as a separate field in the same local JSON profile. A fresh profile starts with water, mom, food, play, toilet and sleep, and empty history. Select the acorn to set a PIN and access Customize and History. Subsequent launches load the saved profile.

```bash
mvn clean test
mvn checkstyle:check
```

## Notes

### Clean Architecture

UC4 – View Communication History is a representative example of AACorn's Clean Architecture structure.

```mermaid
flowchart TD
    subgraph FD["Frameworks and Drivers"]
        V[HistoryPanel]
        J[JsonProfileDataAccessObject]
    end

    subgraph IA["Interface Adapters"]
        C[ViewHistoryController]
        P[ViewHistoryPresenter]
        VM[ViewHistoryViewModel]
        VS[ViewHistoryState]
    end

    subgraph U["Application Business Rules"]
        IB[ViewHistoryInputBoundary]
        I[ViewHistoryInteractor]
        OB[ViewHistoryOutputBoundary]
        DB[ViewHistoryDataAccessInterface]
        OD[ViewHistoryOutputData]
    end

    subgraph E["Entities"]
        CM[CommunicationMessage]
    end

    V --> C
    V --> VM
    V --> VS

    C --> IB
    I -. implements .-> IB
    I --> OB
    I --> DB
    I --> OD
    I --> CM

    P -. implements .-> OB
    P --> OD
    P --> VM
    P --> VS
    VM --> VS

    J -. implements .-> DB
    J --> CM
    DB --> CM
    OB --> OD
```

Arrows indicate source-code dependencies instead of runtime call order.

- **Entities:** `CommunicationMessage` encapsulates the completed message, selected pictograms and timestamp independently of presentation and storage technologies.
- **Application Business Rules:** `ViewHistoryInteractor` retrieves saved messages through `ViewHistoryDataAccessInterface`, sorts them chronologically and constructs `ViewHistoryOutputData`. It contains no Swing or JSON-specific logic.
- **Interface Adapters:** `ViewHistoryController` delegates requests through the input boundary. `ViewHistoryPresenter` converts timestamps into readable day and time labels, updates `ViewHistoryViewModel`, and notifies the view of state changes.
- **Frameworks and Drivers:** `HistoryPanel` displays the formatted history, while `JsonProfileDataAccessObject` provides access to persisted communication messages.

**Dependency Rule:** The interactor depends only on entities and use-case boundaries. The presenter and DAO implement boundaries defined in the use-case layer.

**Dependency Injection:** `app.Main` constructs and connects the concrete components through constructor injection. Consequently, the storage implementation or user interface can be replaced without modifying the core history-retrieval and chronological-ordering logic.

### Persistence and scope

`JsonProfileDataAccessObject` saves the board (capacity, IDs, labels, image locations and types), links, history and PIN to `data/profile.json`. Edits use copies; writes use a temporary file and atomic replacement before updating in-memory state. Unreadable or unparseable saved profiles produce an error. Images are fetched separately.

AACorn supports one child per installation and functional communication only. General grammar generation, clinical features and production authentication are outside the MVP. The PIN is stored as a string without encryption. Links are managed in caregiver mode; child-side follow-up boards were deferred ([PR #27](https://github.com/TropicalFish041/AACorn-Visual-AAC-Communication-Board/pull/27)). Stop communicates a request to another person; it does not interrupt playback.

### Design principles and patterns

- **DIP:** `SpeakMessageInteractor` depends on `TextToSpeechInterface`, `SpeakMessageDataAccessInterface` and `SpeakMessageOutputBoundary`; `Main` injects implementations.
- **ISP:** `PinDataAccessInterface` exposes only `getPin` and `savePin`; history has a separate read-only boundary.
- **[Adapter](https://refactoring.guru/design-patterns/adapter):** [`ArasaacDataAccessObject`](src/main/java/dataaccess/ArasaacDataAccessObject.java) maps HTTP/JSON responses to pictograms; [`SystemTextToSpeech`](src/main/java/dataaccess/SystemTextToSpeech.java) maps `speak` to OS commands.
- **[Command](https://refactoring.guru/design-patterns/command)(beyond the patterns introduced in Chapter 12):** [`SpeakMessageController`](src/main/java/interfaceadapter/speakmessage/SpeakMessageController.java) encapsulates speech requests as `Runnable` commands (`interactor::speak` or `() -> interactor.speakCore(action)`) and submits them to an injected `Executor`. This separates requesting an operation from executing it, allowing speech to run outside the Swing EDT. [`SpeakMessageControllerTest`](src/test/java/interfaceadapter/speakmessage/SpeakMessageControllerTest.java) verifies that commands can be stored and executed later with their captured parameters.
- **OCP:** A new speech adapter can implement `TextToSpeechInterface` without changing the interactor, as demonstrated by `FakeSpeech` in [`SpeakMessageInteractorTest`](src/test/java/usecase/speakmessage/SpeakMessageInteractorTest.java). New shortcuts use `CoreAction.values()` and the existing speech/recording path, with tests and layout changes as needed.

### Development and testing

Features are reviewed in pull requests before merging into `main`. JUnit covers entities, interactors, adapters and JSON integration.

- [PR #11](https://github.com/TropicalFish041/AACorn-Visual-AAC-Communication-Board/pull/11): review caught a missing ID-based `hashCode()` despite ID-based `equals()` ([discussion](https://github.com/TropicalFish041/AACorn-Visual-AAC-Communication-Board/pull/11#discussion_r4702114940)). [`PictogramTest`](src/test/java/entity/PictogramTest.java) covers distinct objects sharing an ID. A second [review](https://github.com/TropicalFish041/AACorn-Visual-AAC-Communication-Board/pull/11#discussion_r4703869653) fixed inconsistent ARASAAC keyword labels/types; [`ArasaacDataAccessObjectTest`](src/test/java/dataaccess/ArasaacDataAccessObjectTest.java) covers missing types.
- [PR #29](https://github.com/TropicalFish041/AACorn-Visual-AAC-Communication-Board/pull/29): applied Spotless/Google Java Format, renamed packages and fixed Checkstyle findings. The PR reports **144 passing tests and zero Checkstyle violations**. [`pom.xml`](pom.xml) uses Google Checks 10.26.1 at warning level for `src/main/java` only.
- Reports: `target/surefire-reports/` and `target/checkstyle-result.xml`. Verify live API requests, Swing interactions and audio manually.

#### Extensibility

To support a new speech engine, a developer can implement `TextToSpeechInterface` and inject the new implementation in `app.Main`. Request construction, speech coordination, history recording and the existing user interface can remain unchanged, provided the new engine satisfies the same interface contract. This substitutability is already demonstrated by `FakeSpeech` in `SpeakMessageInteractorTest`.