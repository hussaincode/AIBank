CREATE TABLE IF NOT EXISTS limits (
  id bigserial primary key,
  account_id bigint not null,
  daily_limit numeric(19,2) not null,
  monthly_limit numeric(19,2) not null,
  currency varchar(10) not null,
  created_at timestamp not null
);
