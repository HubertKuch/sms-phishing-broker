package pl.hubertkuch.smsphishingbroker.commands;

public record SmsCommandResult(Boolean valid, String result) {
    public static  SmsCommandResult ok() {
        return new SmsCommandResult(true, "ok");
    }

    public static  SmsCommandResult bad() {
        return new SmsCommandResult(false, "bad");
    }

    public static  SmsCommandResult bad(String cause) {
        return new SmsCommandResult(false, cause);
    }
}
