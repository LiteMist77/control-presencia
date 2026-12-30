# control-presencia

An attendance control system: people clock in and out, and the system compares it with the schedule they should follow.

> Work in progress.

## Modules

Each service is an independent Maven module with a single responsibility.

| Module | Responsibility |
|---|---|
| `schedule-service` | Schedules, shifts, on-call duties and who follows each of them |
| `attendance-service` | Entries and exits, incidents, worked time, delays and early departures |

## System architecture

![System architecture](docs/diagrams/control-presencia.drawio.svg)

A solid border is already built and a dashed one is planned. The diagram of each service is in
[docs/diagrams](docs/diagrams/README.md).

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

It needs JDK 21 or later. Run `software.ulpgc.presence.Main` in `schedule-service` and in `attendance-service`, which
asks the first one for the schedules. For now everything is kept in memory.

| Variable | Service | Meaning | Without it |
|---|---|---|---|
| `PORT` | Both | Port of the service | `8091` for schedules, `8092` for attendance |
| `SCHEDULE_SERVICE_ADDRESS` | `attendance-service` | Where the schedules are | `http://localhost:8091` |
| `TIME_ZONE` | `attendance-service` | Time zone of the schedules | `Atlantic/Canary` |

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

## Contract of `attendance-service`

The time of a punch is always the one of the server, in UTC.

| Request | Body | Answer |
|---|---|---|
| `POST /api/people/{id}/punches` | `type` (`Entry` or `Exit`), `origin` (`Web` or `Manual`) | `201` with the punch |
| `GET /api/people/{id}/punches?firstDay=&lastDay=` | | `200` with the punches of the period |
| `GET /api/people/{id}/report?date=` | | `200` with the evaluation of the day |
| `GET /api/people/{id}/reports?firstDay=&lastDay=` | | `200` with the evaluation of each day with schedule |
| `POST /api/people/{id}/incidents` | `date`, `type`, `description` (optional) | `201` with the incident |
| `GET /api/people/{id}/incidents?firstDay=&lastDay=` | | `200` with the incidents of the period |

Every error is `{"error": "reason"}`: `400` malformed request, `404` person without schedule on that date, `409` entry
when already inside or exit when outside, and `503` when `schedule-service` does not answer. A period lasts a year at most.

## How a day is evaluated

`attendance-service` compares the entries and exits of a person with the slots expected on that date.

| Status | Meaning |
|---|---|
| `DayOff` | Nothing was expected |
| `NotStarted` | It is still early to arrive |
| `Absent` | More than 10 minutes late and nobody has seen the person |
| `Justified` | Absent, but an incident explains it. Nothing is owed |
| `Working` | Inside now |
| `Away` | Outside, but the schedule has not finished |
| `Finished` | Outside, and the schedule has finished |
| `MissingExit` | Still inside more than an hour after the end: the exit was forgotten |

- **Delay**: from the start of a slot to the arrival. Up to 10 minutes are forgiven; from there on, all of them count.
- **Early departure**: from the last exit to the end of the slot, once the slot has finished.
- **Worked time**: the sum of the stays. A forgotten exit counts until the end of the schedule.
- **Balance**: worked time minus expected time. Missing a whole slot of a split day appears here.
- An entry belongs to a day from three hours before its first slot until the end of the last one, so a night shift belongs
  to the day it starts.

## Incidents

An incident explains something of a day that the punches do not tell.

| `type` | Justifies an absence |
|---|---|
| `MedicalLeave`, `Vacation`, `PersonalLeave` | Yes |
| `ForgottenPunch`, `Other` | No, it only appears in the report |
