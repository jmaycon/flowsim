## Context

The current project is a fresh Spring Boot application. The goal is to build a flow simulation engine where the UI is purely a reflection of the backend's state and capabilities, driven by OpenAPI and WebSockets.

## Goals / Non-Goals

**Goals:**
- Establish a single source of truth for flow topology and interactions.
- Enable real-time visualization of backend-driven processes.
- Automate UI form generation using OpenAPI schemas.

**Non-Goals:**
- Building a drag-and-drop flow editor (UI is read-only/interactive, not an authoring tool).
- Complex user authentication or multi-tenant support for the initial phase.
- Persistence of simulation history (in-memory state is sufficient for now).

## Decisions

### 1. OpenAPI as the UI Contract
- **Decision**: Use `springdoc-openapi` to generate `/v3/api-docs` from controller annotations.
- **Rationale**: This ensures the UI always has an up-to-date schema for manual actions without manual duplication.
- **Alternative**: Manually writing JSON schemas. Rejected because it's error-prone and adds maintenance overhead.

### 2. Spring Events for Simulation Logic
- **Decision**: Use `ApplicationEventPublisher` to decouple simulation steps.
- **Rationale**: Allows the core simulation logic to be independent of the delivery mechanism (WebSocket). New listeners can be added (e.g., logging, metrics) without changing the simulation code.
- **Alternative**: Direct calls to a WebSocket service from simulation methods. Rejected due to tight coupling.

### 3. WebSocket with STOMP
- **Decision**: Use Spring WebSocket with STOMP sub-protocol.
- **Rationale**: STOMP provides a standard messaging pattern (pub/sub) that simplifies routing events to the UI.
- **Alternative**: Plain WebSockets. Rejected as it would require implementing a custom messaging protocol.

### 4. Generic React Flow Renderer
- **Decision**: React frontend using React Flow and dynamic component resolution.
- **Rationale**: React Flow is the industry standard for node-based UIs in React.
- **Alternative**: Custom SVG/Canvas implementation. Rejected due to complexity and lack of built-in interactivity.

## Risks / Trade-offs

- **[Risk]** OpenAPI schema complexity might exceed the dynamic form generator's capabilities.
  - **Mitigation**: Start with simple flat objects for `@RequestBody` and gradually increase complexity as needed.
- **[Risk]** WebSocket messages might arrive out of order or be missed.
  - **Mitigation**: Include timestamps or sequence numbers in events if necessary, though Spring's event ordering is usually sufficient for single-threaded simulations.
- **[Risk]** Large flow definitions could impact React Flow performance.
  - **Mitigation**: Use React Flow's built-in optimizations (e.g., hidden nodes, zoom levels) if the graph grows significantly.
