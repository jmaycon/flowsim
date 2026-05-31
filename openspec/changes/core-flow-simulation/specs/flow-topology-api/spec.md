## ADDED Requirements

### Requirement: Flow Topology Endpoint
The backend SHALL expose a GET `/flow` endpoint that returns the current system architecture as a JSON object containing nodes and edges.

#### Scenario: Fetch flow definition
- **WHEN** the frontend requests GET `/flow`
- **THEN** the system returns a 200 OK response with a JSON payload containing `nodes` (id, type, optional operationId) and `edges` (source, target)

### Requirement: OpenAPI Operation Association
Manual action nodes in the flow definition SHALL be associated with a unique `operationId` that corresponds to a documented endpoint in the OpenAPI specification.

#### Scenario: Identify manual action endpoint
- **WHEN** a node has `type: "manual"`
- **THEN** it MUST include an `operationId` field matching a Spring controller method annotated with `@Operation(operationId = "...")`
