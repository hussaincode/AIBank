CREATE TABLE IF NOT EXISTS ledger_entries (
  id bigserial primary key,
  account_id bigint not null,
  amount numeric(19,2) not null,
  direction varchar(10) not null,
  type varchar(50) not null,
  reference_id varchar(100) not null,
  created_at timestamp not null
);
