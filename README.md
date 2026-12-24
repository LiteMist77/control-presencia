# control-presencia

An attendance control system: people clock in and out, and the system compares it with the schedule they should follow.

> Work in progress.

## Modules

Each service is an independent Maven module with a single responsibility.

| Module | Responsibility |
|---|---|
| `schedule-service` | Schedules, shifts, on-call duties and who follows each of them |

## Inside each service

All the services have the same two layers, and dependencies always point inwards: `infrastructure` knows
`architecture`, never the other way round.

```
<service>/src/main/java/software/ulpgc/presence/
├── architecture/           What the service does. Plain Java, without frameworks
│   ├── model/              The concepts of the domain
│   ├── domain/             The decisions that involve several concepts, such as the working time rules
│   ├── ports/              What the service needs from the outside, as interfaces
│   └── operations/         What a user can ask the service to do
└── infrastructure/
    └── adapters/           How it is done with a specific technology: HTTP, JSON, MySQL
```
