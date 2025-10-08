package pl.hubertkuch.smsphishingbroker.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import org.springframework.data.annotation.Id;
import pl.hubertkuch.smsphishingbroker.entities.vo.GateState;
import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;

@Entity
@Table(name = "sms_gate_state")
public class SmsGateState {

    @Id
    private String phoneNumber;
    @Enumerated(EnumType.STRING)
    private GateState state;

    protected SmsGateState() { }

    public SmsGateState(String phoneNumber, GateState enabled) {
        this.phoneNumber = phoneNumber;
        this.state = enabled;
    }

    // accessors

    public String getPhoneNumberValue() {
        return phoneNumber;
    }

    public GateState getState() {
        return state;
    }

    public void setState(GateState state) {
        this.state = state;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    //  convenience methods
    public PhoneNumber getPhoneNumber() {
        return new PhoneNumber(this.phoneNumber);
    }

    public SmsGateState enable() {
        this.state = GateState.ENABLED;

        return this;
    }

    public SmsGateState disable() {
        this.state = GateState.DISABLED;

        return this;
    }

}
