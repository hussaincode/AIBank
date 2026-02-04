CREATE TABLE IF NOT EXISTS outbox_events (
  id bigserial primary key,
  aggregate_type varchar(50) not null,
  aggregate_id varchar(100) not null,
  event_type varchar(100) not null,
  payload text not null,
  status varchar(20) not null,
  attempts int not null default 0,
  created_at timestamp not null
);
