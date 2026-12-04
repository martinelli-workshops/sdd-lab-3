package ch.martinelli.edu.hrs.core.domain;

import java.util.List;

/**
 * A request that is well-formed but not allowed by a business rule. Carries a message key and its arguments, so the
 * UI shows the message in the language of the actor.
 */
public abstract class BusinessRuleException extends RuntimeException {

    private final String messageKey;
    private final transient List<Object> messageArguments;

    protected BusinessRuleException(String messageKey, String message, Object... messageArguments) {
        super(message);
        this.messageKey = messageKey;
        this.messageArguments = List.of(messageArguments);
    }

    public String getMessageKey() {
        return messageKey;
    }

    public Object[] getMessageArguments() {
        return messageArguments.toArray();
    }
}
