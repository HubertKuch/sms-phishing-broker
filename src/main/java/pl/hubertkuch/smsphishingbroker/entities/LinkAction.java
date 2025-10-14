package pl.hubertkuch.smsphishingbroker.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.relational.core.mapping.Table;
import pl.hubertkuch.smsphishingbroker.entities.vo.Link;
import pl.hubertkuch.smsphishingbroker.external.models.RiskConfidenceLevel;
import pl.hubertkuch.smsphishingbroker.utils.LinkEvaluation;

@Table(name = "link_action")
public final class LinkAction extends DomainEntity {
    @Id
    private final Link link;
    private final RiskConfidenceLevel riskConfidenceLevel;

    @PersistenceCreator
    public LinkAction(Link link, RiskConfidenceLevel riskConfidenceLevel) {
        super(link.value(), false);

        this.link = link;
        this.riskConfidenceLevel = riskConfidenceLevel;
    }

    public static LinkAction of(LinkEvaluation linkEvaluation) {
        return new LinkAction(linkEvaluation.link(), true, linkEvaluation.computeConfidence());
    }

    private LinkAction(Link link, boolean isNew, RiskConfidenceLevel riskConfidenceLevel) {
        super(link.value(), isNew);

        this.link = link;
        this.riskConfidenceLevel = riskConfidenceLevel;
    }

    public RiskConfidenceLevel getRiskConfidenceLevel() {
        return riskConfidenceLevel;
    }

    public Link getLink() {
        return new Link(link.value());
    }

    public Link getHost() {
        return new Link(link.getHost());
    }
}
