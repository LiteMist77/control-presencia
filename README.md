# control-presencia

An attendance control system: people clock in and out, and the system compares it with the schedule they should follow.

> Work in progress.

## Modules

Each service is an independent Maven module with a single responsibility.

| Module | Responsibility |
|---|---|
| `schedule-service` | Schedules, shifts, on-call duties and who follows each of them |

## System architecture

![System architecture](docs/diagrams/control-presencia.drawio.svg)

A solid border is already built and a dashed one is planned. The class diagram of each service is in
[docs/README.md](docs/README.md).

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
├── infrastructure/
│   └── adapters/           How it is done with a specific technology: HTTP, JSON, MySQL
├── Main                    Starts the service
├── Settings                What changes between machines, read from environment variables
└── Assembly                Creates the adapters and connects them with the operations
```

## Running the backend

It needs JDK 21 or later. Run `software.ulpgc.presence.Main` in `schedule-service`. It listens on port 8091, or on the
one in the `PORT` environment variable. For now everything is kept in memory.

## Contract of `schedule-service`

Requests and answers are JSON. Dates are written as `2027-01-31` and times as `08:00`.

| Request | Body | Answer |
|---|---|---|
| `POST /api/schedules` | `name`, `pattern` | `201` with the schedule |
| `GET /api/schedules` | | `200` with every schedule |
| `POST /api/teams` | `name`, `members` (identifiers of people) | `201` with the team |
| `GET /api/teams` | | `200` with every team |
| `POST /api/people/{id}/assignments` | `schedule`, `firstDay`, `lastDay` | `204` |
| `POST /api/teams/{name}/assignments` | `schedule`, `firstDay`, `lastDay` | `204` |
| `GET /api/people/{id}/workday?date=` | | `200` with the expected slots and minutes |

The `type` of a pattern decides the rest of its fields:

| `type` | Fields | Example |
|---|---|---|
| `Continuous` | `workingDays`, one of `slots` | An office |
| `Split` | `workingDays`, two `slots` | A restaurant |
| `RotatingShift` | `firstDay`, `cycle` (the slots of each day, none for a day off) | Hospital shifts |
| `OnCall` | `dates`, one of `slots` | A doctor on call |

Any of them accepts `specialDays`, a list of `date` and `slots` that replace the usual ones. Without slots it is a holiday.

Every error is `{"error": "reason"}`: `400` malformed request, `404` unknown schedule or team, or person without schedule,
and `409` repeated name or overlapping assignment.
