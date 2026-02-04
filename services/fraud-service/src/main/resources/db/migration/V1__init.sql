CREATE TABLE IF NOT EXISTS fraud_cases (
  id bigserial primary key,
  transaction_id varchar(100) not null,
  status varchar(50) not null,
  score numeric(5,2) not null,
  created_at timestamp not null
);
