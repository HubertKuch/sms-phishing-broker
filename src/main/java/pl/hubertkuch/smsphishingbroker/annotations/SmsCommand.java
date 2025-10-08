package pl.hubertkuch.smsphishingbroker.annotations;


import java.lang.annotation.*;

/**
 * Marks a class as a handler for a specific SMS command.
 * Example:
 * <pre>
 * {@code
 * @SmsCommand("START")
 * public class StartCommandHandler implements SmsCommandHandler {
 *     public Mono<GateState> execute(PhoneNumber sender) { ... }
 * }
 * }
 * </pre>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SmsCommand {
    /**
     * The identifier used to match this command against an SMS message.
     * Usually something like "START" or "STOP".
     */
    String identifier();
}