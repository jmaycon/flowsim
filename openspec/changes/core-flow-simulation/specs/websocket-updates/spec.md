## ADDED Requirements

### Requirement: WebSocket State Propagation
The system SHALL propagate backend simulation events to the frontend via a WebSocket connection to enable real-time UI updates.

#### Scenario: Update node state in UI
- **WHEN** a `SystemActionStartedEvent` is published on the backend
- **THEN** the system MUST push a WebSocket message to the frontend indicating the node is now in a "processing" state

### Requirement: Edge Animation Trigger
The system SHALL notify the UI to animate edges when data or control flow transitions between nodes.

#### Scenario: Animate flow transition
- **WHEN** a transition event occurs
- **THEN** the system MUST push a WebSocket message containing the source and target node IDs to trigger edge animation
