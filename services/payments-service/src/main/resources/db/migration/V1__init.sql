CREATE TABLE IF NOT EXISTS transfers (
  id bigserial primary key,
  from_account_id bigint not null,
  to_account_id bigint not null,
  amount numeric(19,2) not null,
  status varchar(50) not null,
  created_at timestamp not null
);
