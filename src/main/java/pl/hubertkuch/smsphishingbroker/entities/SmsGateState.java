package pl.hubertkuch.smsphishingbroker.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;

@Table(name = "sms_gate_state")
public final class SmsGateState implements Persistable<String> {

    @Id
    private final String phoneNumber;
    private final GateState state;

    @Transient
    private final boolean isNew;

    // This constructor is for creating objects from EXISTING database data.
    @PersistenceCreator
    public SmsGateState(String phoneNumber, GateState state) {
        this.phoneNumber = phoneNumber;
        this.state = state;
        this.isNew = false;
    }

    // Private constructor for creating NEW entities remains the same
    private SmsGateState(String phoneNumber, GateState state, boolean isNew) {
        this.phoneNumber = phoneNumber;
        this.state = state;
        this.isNew = isNew;
    }

    // Static factory method for creating a new, default instance
    public static SmsGateState defaultOfPhone(PhoneNumber phoneNumber) {
        return new SmsGateState(phoneNumber.value(), GateState.DISABLED, true);
    }

    // --- Business Logic ---
    public SmsGateState enable() {
        return new SmsGateState(this.phoneNumber, GateState.ENABLED, this.isNew);
    }

    public SmsGateState disable() {
        return new SmsGateState(this.phoneNumber, GateState.DISABLED, this.isNew);
    }

    // --- Accessors ---
    public String getPhoneNumber() { return phoneNumber; }
    public GateState getState() { return state; }

    // --- Persistable Implementation ---
    @Override
    public String getId() {
        return this.phoneNumber;
    }

    @Override
    @Transient
    public boolean isNew() {
        return this.isNew;
    }
}