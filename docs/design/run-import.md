Use case: "The user uploads a GPX file → a run with its laps is saved → the API returns 201 + Location."
```mermaid 
sequenceDiagram
    Client->>RunImportController: POST api/runs/import (file)
    RunImportController->>RunImportService: @Transactional importFile(name, stream)
    RunImportService->>ActivityParser: supports(filename)
    ActivityParser-->>RunImportService: true / false
    RunImportService->>ActivityParser: parse(stream)
    ActivityParser-->>RunImportService: ParsedActivity
    RunImportService->>RunImportService: toRun(parsedActivity) -> Run (source FILE) + laps
    RunImportService->>RunRepository: save(run)
    RunImportService-->>RunImportController: RunResponse
    RunImportController-->>Client: 201 Created, Location: /api/runs/{id}
```

Errors:
- unsupported type ->  UnsupportedFileTypeException → 415
- broken GPX file, missing datas -> InvalidActivityFileException -> 400
- file > 10mb -> MaxUploadSizeExceededException -> 413
- empty file -> 400
All mapped in GlobalExceptionHandler -> ProblemDetail

    