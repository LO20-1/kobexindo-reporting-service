package io.lacak.kobexindoreportingservice.enums;

public enum TripStatus {
    LOAD,
    HAUL,
    DUMP,
    RETURN,
    NO_STATUS,
    HAUL_RETURN;

    public static TripStatus of(String status) {

        for (TripStatus t : TripStatus.values()) {
            if (t.toString().equalsIgnoreCase(status)) return t;
        }
        
        return NO_STATUS;
    }
}

