CREATE TABLE link_action
(
    link                  text        NOT NULL,
    created_at            timestamp   not null,
    risk_confidence_level varchar(50) not null
);