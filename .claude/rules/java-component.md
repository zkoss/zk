---
paths: "*/src/main/java/**/*.java"
description: ZK Java component conventions
---

# Java Component Rules

- `smartUpdate("propName", value)` in setters pushes changes to client widget
- Override `renderProperties(ContentRenderer)` for initial property rendering
- Override `service(AuRequest, boolean)` only for a client event that updates server state or has a typed class; without a branch `AbstractComponent.service` posts a plain `Event` (`Button` registers `onFocus`/`onBlur` and has none)
- Register client events in static block: `addClientEvent(Class, eventName, flags)`
- Optional properties use inner `AuxInfo` class (lazy-init) to save memory
- Public API changes in `zk/`, `zul/`, `zkbind/` MUST be checked against `../zkcml/`
- New/changed ZUL attributes require updating `zul/src/main/resources/metainfo/xml/zul.xsd`
