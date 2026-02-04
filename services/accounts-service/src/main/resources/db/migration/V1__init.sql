CREATE TABLE IF NOT EXISTS accounts (
  id bigserial primary key,
  user_id bigint not null,
  type varchar(50) not null,
  status varchar(50) not null,
  balance numeric(19,2) not null,
  created_at timestamp not null
);
