package globus_lab_bank.client_service.model.entity;

import com.fasterxml.jackson.annotation.JsonValue;

public enum AddressType {
    REGISTRATION ("registration"),
    RESIDENCE ("residence");

    private final String value;

    AddressType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}