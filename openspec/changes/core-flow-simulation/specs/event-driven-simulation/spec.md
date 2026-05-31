## ADDED Requirements

### Requirement: Event-Driven State Transitions
The backend SHALL use Spring's `ApplicationEventPublisher` to broadcast simulation state changes, including manual action results and system action lifecycle events.

#### Scenario: Publish manual action result
- **WHEN** a manual action endpoint is successfully executed
- **THEN** the system MUST publish a `ManualActionResultEvent` containing the source node ID and the next node to activate

### Requirement: System Action Lifecycle
The backend SHALL manage the execution of system actions by publishing start and completion events.

#### Scenario: Execute system process
- **WHEN** a system action is triggered
- **THEN** the system MUST publish a `SystemActionStartedEvent` followed by a `SystemActionCompletedEvent` upon finishing the process
