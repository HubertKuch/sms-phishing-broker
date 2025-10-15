CREATE TABLE sms_gate_state
(
    phone_number VARCHAR(255) NOT NULL,
    state        VARCHAR(50)  NOT NULL,
    created_at   timestamp    not null
);

CREATE TABLE link_action
(
    link                  text        NOT NULL,
    created_at            timestamp   not null,
    risk_confidence_level varchar(50) not null
);