## ADDED Requirements

### Requirement: Generic React Flow Visualization
The UI SHALL use React Flow to render the topology fetched from the backend `/flow` endpoint without hardcoded node positions or types.

#### Scenario: Render backend flow
- **WHEN** the React application starts
- **THEN** it MUST fetch `/flow` and render the nodes and edges as a graph

### Requirement: Dynamic Form Generation from OpenAPI
The UI SHALL dynamically generate interaction forms for manual actions by resolving the `operationId` against the OpenAPI spec fetched from `/v3/api-docs`.

#### Scenario: Open manual action form
- **WHEN** a user clicks a "manual" type node
- **THEN** the system MUST resolve its `operationId` in the OpenAPI spec, extract the `requestBody` schema, and render a corresponding form

### Requirement: Real-time State Synchronization
The UI SHALL subscribe to the backend WebSocket and update graph state (node colors, edge animations) based on received events.

#### Scenario: Reflect system processing
- **WHEN** a WebSocket message with `status: "STARTED"` is received for a node
- **THEN** the corresponding node in the graph MUST visually indicate it is processing
