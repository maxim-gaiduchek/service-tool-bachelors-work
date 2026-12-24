package ust.servicetool.service.root.domain.unit.truck.service;

import org.springframework.data.domain.Page;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckFullInfoDto;
import ust.servicetool.service.root.domain.unit.truck.filter.TruckFilter;

import java.util.List;
import java.util.Optional;

public interface TruckService {

    Optional<Truck> findById(Long id);

    Truck getByIdOrThrow(Long id);

    Page<Truck> findAll(TruckFilter filter);

    List<Truck> findAllByIds(Iterable<Long> ids);

    List<Truck> getAllByIdsOrThrow(Iterable<Long> ids);

    Truck create(TruckDto truckDto);

    Truck update(Long id, TruckDto truckDto);

    Truck attachAttachments(Long id, TruckFullInfoDto truckDto);

    void delete(Long id);
}
