CREATE TABLE IF NOT EXISTS users (
  id bigserial primary key,
  email varchar(255) not null,
  password_hash varchar(255) not null,
  role varchar(50) not null,
  status varchar(50) not null,
  created_at timestamp not null
);
