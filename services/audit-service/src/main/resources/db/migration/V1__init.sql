CREATE TABLE IF NOT EXISTS audit_events (
  id bigserial primary key,
  actor_id bigint not null,
  action varchar(100) not null,
  resource_type varchar(50) not null,
  resource_id varchar(100) not null,
  created_at timestamp not null
);
