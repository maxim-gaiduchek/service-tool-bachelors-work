package ust.servicetool.service.root.domain.unit.truck.assembler;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import ust.servicetool.common.services.assembler.AbstractDtoAssemblerBuilder;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldService;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckSearchResultDto;
import ust.servicetool.service.root.domain.unit.truck.mapper.TruckMapper;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class TruckDtoAssembler {

    private final TruckMapper truckMapper;
    private final CustomFieldService customFieldService;

    public TruckSearchResultDto toSearchResultDto(Page<Truck> page) {
        return truckSearchResultAssembler(page)
                .withCustomFields()
                .assemble();
    }

    public TruckDtoAssemblerBuilder<TruckSearchResultDto> truckSearchResultAssembler(Page<Truck> page) {
        return new TruckDtoAssemblerBuilder<>(page.getContent(), truckDtos -> truckMapper.toSearchResultDto(
                truckDtos, page.getNumber() + 1, page.getTotalPages(), page.getTotalElements()));
    }

    public class TruckDtoAssemblerBuilder<R> extends AbstractDtoAssemblerBuilder<Truck, TruckDto, R> {

        private Map<Long, List<CustomFieldDto>> customFieldsByTruckId;

        private TruckDtoAssemblerBuilder(Collection<Truck> trucks, Function<List<TruckDto>, R> resultMapper) {
            super(trucks, resultMapper);
        }

        public TruckDtoAssemblerBuilder<R> withCustomFields() {
            var truckIds = entities.stream()
                    .map(BaseEntity::getId)
                    .toList();
            customFieldsByTruckId = customFieldService.findAllByEntityIds(CustomFieldEntityType.UNIT, truckIds);
            return this;
        }

        @Override
        protected TruckDto assembleDto(Truck truck) {
            var truckDto = truckMapper.toDto(truck);
            truckDto.setCustomFields(getIfLoaded(customFieldsByTruckId, truck.getId(), List.of()));
            return truckDto;
        }
    }
}
