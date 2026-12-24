package ust.servicetool.service.root.domain.unit;

public enum UnitType {

    TRUCK,
    ATTACHMENT,
    ;

    public static final String TRUCK_TYPE = "TRUCK";
    public static final String ATTACHMENT_TYPE = "ATTACHMENT";

    public String getDocumentFolderName() {
        return name().toLowerCase();
    }

    public String getDescriptionName() {
        return name().toLowerCase().replace('_', ' ');
    }
}
