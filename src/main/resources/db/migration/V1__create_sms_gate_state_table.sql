CREATE TABLE sms_gate_state
(
    phone_number VARCHAR(255) NOT NULL,
    state        VARCHAR(50)  NOT NULL,
    created_at   timestamp    not null
);