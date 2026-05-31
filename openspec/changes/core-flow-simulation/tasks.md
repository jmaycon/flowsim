## 1. Backend Infrastructure

- [x] 1.1 Add `springdoc-openapi` and `spring-boot-starter-websocket` dependencies to `pom.xml`
- [x] 1.2 Configure OpenAPI `GroupedOpenApi` and basic Swagger info
- [x] 1.3 Implement WebSocket configuration with STOMP message broker and endpoint `/ws`

## 2. Flow Topology & API

- [x] 2.1 Define `Node` and `Edge` models for the flow definition
- [x] 2.2 Create `FlowController` with GET `/flow` endpoint
- [x] 2.3 Implement `FlowService` to provide the static/initial flow definition

## 3. Event-Driven Simulation Logic

- [x] 3.1 Create `ManualActionResultEvent`, `SystemActionStartedEvent`, and `SystemActionCompletedEvent` classes
- [x] 3.2 Implement a simulation engine that processes events and determines next steps
- [x] 3.3 Create a sample controller with `@Operation(operationId)` to simulate a manual action

## 4. WebSocket Real-time Updates

- [x] 4.1 Implement `SimulationEventListener` that listens to Spring events
- [x] 4.2 Create `WebSocketService` to broadcast simulation events to `/topic/flow-updates`

## 5. Frontend Base Implementation

- [x] 5.1 Initialize React application (if not present) and add React Flow dependencies
- [x] 5.2 Create the main layout with a full-screen `ReactFlow` component
- [x] 5.3 Implement the `/flow` fetcher and initial graph rendering

## 6. Dynamic Interactions & Real-time UI

- [x] 6.1 Implement OpenAPI spec fetcher from `/v3/api-docs`
- [x] 6.2 Develop a dynamic form component that renders fields based on `operationId` resolved in OpenAPI
- [x] 6.3 Implement STOMP client to subscribe to `/topic/flow-updates`
- [x] 6.4 Add visual feedback for node states (e.g., color changes, spinners) and animated edges
