CREATE TABLE IF NOT EXISTS loans (
  id bigserial primary key,
  user_id bigint not null,
  principal numeric(19,2) not null,
  rate numeric(5,2) not null,
  term_months int not null,
  status varchar(50) not null,
  created_at timestamp not null
);
