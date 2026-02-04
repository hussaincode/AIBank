CREATE TABLE IF NOT EXISTS aggregate_metrics (
  metric_key varchar(100) primary key,
  metric_value numeric(19,2) not null,
  updated_at timestamp not null
);
