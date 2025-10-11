package pl.hubertkuch.smsphishingbroker.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;

@Table(name = "sms_gate_state")
public final class SmsGateState {

    @Id
    private final String phoneNumber;
    private final GateState state;

    public SmsGateState(String phoneNumber, GateState state) {
        this.phoneNumber = phoneNumber;
        this.state = state;
    }

    // --- Accessors ---
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public GateState getState() {
        return state;
    }

    // --- Business Logic (returns a new instance) ---

    public SmsGateState withState(GateState newState) {
        return new SmsGateState(this.phoneNumber, newState);
    }

    public SmsGateState enable() {
        return withState(GateState.ENABLED);
    }

    public SmsGateState disable() {
        return withState(GateState.DISABLED);
    }
}