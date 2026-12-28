# Diagrams of control-presencia

Each diagram has two files with the same name: `.drawio` is the source and `.drawio.svg` is the picture shown here. Both
can be edited with [app.diagrams.net](https://app.diagrams.net), draw.io Desktop or the *Diagrams.net Integration* plugin
of IntelliJ IDEA.

## System architecture

The parts of the system and how they talk to each other. A solid border is already built and a dashed one is planned.

![System architecture](diagrams/control-presencia.drawio.svg)

[Source](diagrams/control-presencia.drawio)

## Services

How to read the class diagrams:

- **Dashed line with a triangle**: implements.
- **Arrow with a name**: has an attribute of that type. `*` means several.
- **Dashed arrow**: calls.
- **Underlined**: static.
- **Colours**: blue receives the requests, yellow is a port, green is an operation, purple is an output adapter, orange
  is the domain and red are its exceptions.

### schedule-service

Schedules with one class for each type (continuous, split, rotating shifts and on call), special days, teams and
assignments.

![Class diagram of schedule-service](diagrams/schedule-service/schedule-service.drawio.svg)

[Source](diagrams/schedule-service/schedule-service.drawio)

The attributes of an operation are the ports it needs, so they are not drawn as arrows. The records that only carry JSON,
`RequiredField`, `Main`, `Settings` and `Assembly` are left out.
