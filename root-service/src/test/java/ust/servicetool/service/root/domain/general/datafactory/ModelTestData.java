package ust.servicetool.service.root.domain.general.datafactory;

import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;

public final class ModelTestData {

    private ModelTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Model createTestModel(int index, Manufacturer manufacturer, boolean deleted) {
        return Model.builder()
                .name("TEST MODEL " + index)
                .description("Test model " + index)
                .deleted(deleted)
                .manufacturer(manufacturer)
                .build();
    }
}
