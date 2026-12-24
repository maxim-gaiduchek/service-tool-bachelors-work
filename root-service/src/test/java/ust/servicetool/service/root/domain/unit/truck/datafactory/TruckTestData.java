package ust.servicetool.service.root.domain.unit.truck.datafactory;

import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.truck.Truck;

import java.util.Date;

public final class TruckTestData {

    private TruckTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Truck createTestTruck(int index, Model model, EquipmentType equipmentType,
                                        Location location, boolean deleted) {
        return Truck.builder()
                .serialNumber("TRUCK-SERIAL-%d-%d".formatted(new Date().getTime(), index))
                .yearOfProduction(2020 + index)
                .type(UnitType.TRUCK)
                .description("Test truck " + index)
                .deleted(deleted)
                .model(model)
                .equipmentType(equipmentType)
                .location(location)
                .operatingHours(index * 1000L)
                .build();
    }

    public static Truck createTestTruck(int index, String serialNumber, Model model,
                                        EquipmentType equipmentType, Location location, Contract contract,
                                        boolean deleted) {
        var truck = createTestTruck(index, model, equipmentType, location, deleted);
        truck.setSerialNumber(serialNumber);
        truck.setContract(contract);
        return truck;
    }
}
