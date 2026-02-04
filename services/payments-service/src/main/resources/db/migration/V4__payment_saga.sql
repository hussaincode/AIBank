CREATE TABLE IF NOT EXISTS payment_sagas (
  id bigserial primary key,
  transfer_id bigint not null,
  state varchar(50) not null,
  attempts int not null default 0,
  updated_at timestamp not null
);
