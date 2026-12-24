package ust.servicetool.service.root.domain.unit.attachment.datafactory;

import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;

import java.util.Date;

public final class AttachmentTestData {

    private AttachmentTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Attachment createTestAttachment(int index, Model model,
                                                  EquipmentType equipmentType, Location location,
                                                  boolean deleted) {
        return Attachment.builder()
                .serialNumber("ATTACHMENT-SERIAL-%d-%d".formatted(new Date().getTime(), index))
                .yearOfProduction(2020 + index)
                .type(UnitType.ATTACHMENT)
                .description("Test truck attachment " + index)
                .deleted(deleted)
                .model(model)
                .equipmentType(equipmentType)
                .location(location)
                .build();
    }

    public static Attachment createTestAttachment(int index, String serialNumber, Model model,
                                                  EquipmentType equipmentType, Location location,
                                                  Contract contract, boolean deleted) {
        var attachment = createTestAttachment(index, model, equipmentType, location, deleted);
        attachment.setSerialNumber(serialNumber);
        attachment.setContract(contract);
        return attachment;
    }
}
