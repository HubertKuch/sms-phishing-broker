package pl.hubertkuch.smsphishingbroker.entities;

import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;

import java.time.Instant;

public class DomainEntity implements Persistable<String> {
    @Transient
    protected final boolean isNew;
    @Transient
    protected final String id;
    protected final Instant createdAt;

    protected DomainEntity(String id, boolean isNew) {
        this.isNew = isNew;
        this.id = id;
        this.createdAt = Instant.now();
    }

    protected DomainEntity(String id, boolean isNew, Instant createdAt) {
        this.isNew = isNew;
        this.id = id;
        this.createdAt = Instant.now();
    }


    @Override
    @Transient
    public String getId() {
        return id;
    }

    @Override
    @Transient
    public boolean isNew() {
        return isNew;
    }
}
