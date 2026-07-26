package ust.servicetool.service.root.domain.unit;

public enum UnitType {

    FORKLIFT,
    FORKLIFT_COMPONENT,
    ;

    public static final String FORKLIFT_TYPE = "FORKLIFT";
    public static final String FORKLIFT_COMPONENT_TYPE = "FORKLIFT_COMPONENT";

    public String getDocumentFolderName() {
        return name().toLowerCase();
    }

    public String getDescriptionName() {
        return name().toLowerCase().replace('_', ' ');
    }
}
