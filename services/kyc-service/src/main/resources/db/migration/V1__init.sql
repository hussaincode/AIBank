CREATE TABLE IF NOT EXISTS kyc_profiles (
  id bigserial primary key,
  user_id bigint not null,
  status varchar(50) not null,
  document_type varchar(50) not null,
  document_id varchar(100) not null,
  created_at timestamp not null
);
