# Diagrams of control-presencia

One of the whole system and one for each service. Each diagram has two files: `.drawio` is the source, which can be
edited with draw.io, and `.drawio.svg` is the picture shown here.

## Whole system

Each service has a single responsibility and its own data. A solid border is already built and a dashed one is planned.

![Architecture of the system](control-presencia.drawio.svg)

## schedule-service

Defines the schedules, with one class for each type, and remembers which person or team follows each of them.

![Architecture of schedule-service](schedule-service/schedule-service.drawio.svg)

## attendance-service

Records the entries and exits, and compares them with the expected workday to know the worked time, the delays and the
early departures. It asks `schedule-service` for the expected workday, and an incident can justify an absence.

![Architecture of attendance-service](attendance-service/attendance-service.drawio.svg)
