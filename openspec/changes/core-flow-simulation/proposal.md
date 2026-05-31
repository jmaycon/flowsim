## Why

Developers currently spend significant time manually building and maintaining UIs to visualize and simulate backend architectures. This project aims to eliminate manual UI coding by creating a generic renderer that dynamically builds a React Flow UI and forms directly from Spring Boot OpenAPI specs and backend flow definitions.

## What Changes

- **Backend**: Implement OpenAPI generation using Swagger annotations to serve as the single source of truth for UI interactions.
- **Backend**: Create a `/flow` endpoint to expose the system topology (nodes and edges).
- **Backend**: Implement event-driven execution logic using Spring `ApplicationEventPublisher` to drive simulation state.
- **Backend**: Add a WebSocket publisher to push real-time node and edge updates to the UI.
- **Frontend**: Develop a generic React Flow renderer that visualizes the backend-defined topology.
- **Frontend**: Implement dynamic form generation based on OpenAPI `operationId` and request schemas.
- **Frontend**: Add WebSocket integration to react to backend events and update the graph state in real time.

## Capabilities

### New Capabilities
- `flow-topology-api`: Backend API to expose system nodes and edges to the UI.
- `event-driven-simulation`: Core logic for executing actions and managing state transitions via Spring events.
- `websocket-updates`: Real-time communication layer to push simulation updates from backend to frontend.
- `dynamic-ui-renderer`: Generic React application that renders the flow and generates forms dynamically from OpenAPI.

### Modified Capabilities
(None)

## Impact

- **Spring Boot Backend**: New controllers, event listeners, and WebSocket configuration.
- **React Frontend**: New application using React Flow and an OpenAPI-driven form engine.
- **Communication**: Introduction of WebSockets for real-time state synchronization.
- **API**: `/v3/api-docs` becomes a critical runtime dependency for the UI.
