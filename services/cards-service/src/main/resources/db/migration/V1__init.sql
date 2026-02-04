CREATE TABLE IF NOT EXISTS cards (
  id bigserial primary key,
  user_id bigint not null,
  card_number_masked varchar(30) not null,
  type varchar(20) not null,
  status varchar(50) not null,
  created_at timestamp not null
);
