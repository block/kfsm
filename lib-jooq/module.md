# Module lib-jooq

jOOQ-backed persistence for the kFSM transactional outbox and pending requests.

## Key Components

- **JooqOutbox** - An `Outbox` that claims messages with `SELECT ... FOR UPDATE SKIP LOCKED`, preserving per-entity ordering while processing different entities in parallel
- **PollingEffectProcessor** - Polls the outbox in the background and executes effects, backing off exponentially when idle
- **JooqPendingRequestStore** - A database-backed `PendingRequestStore`, so any instance can complete a request and any instance can poll for its result
- **MoshiOutboxSerializer** - Serializes sealed-class effects and value IDs for outbox storage
- **OutboxSchema** and **PendingRequestSchema** - DDL for the outbox and pending request tables
