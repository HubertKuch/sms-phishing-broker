package pl.hubertkuch.smsphishingbroker.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;

import java.time.Instant;

@Table(name = "sms_gate_state")
public final class SmsGateState extends DomainEntity {

    @Id
    private final String phoneNumber;
    private final GateState state;

    // This constructor is for creating objects from EXISTING database data.
    @PersistenceCreator
    public SmsGateState(String phoneNumber, GateState state, Instant createdAt) {
        super(phoneNumber, false, createdAt);
        this.phoneNumber = phoneNumber;
        this.state = state;
    }

    // Private constructor for creating NEW entities remains the same
    private SmsGateState(String phoneNumber, GateState state, boolean isNew) {
        super(phoneNumber, isNew);
        this.phoneNumber = phoneNumber;
        this.state = state;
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
}