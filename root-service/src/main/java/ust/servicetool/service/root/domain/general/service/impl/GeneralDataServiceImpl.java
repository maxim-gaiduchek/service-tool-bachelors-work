package ust.servicetool.service.root.domain.general.service.impl;

import ust.servicetool.service.root.domain.general.GeneralDataType;
import ust.servicetool.service.root.domain.general.dto.GeneralDataDto;
import ust.servicetool.service.root.domain.general.mapper.EquipmentTypeMapper;
import ust.servicetool.service.root.domain.general.mapper.ManufacturerMapper;
import ust.servicetool.service.root.domain.general.mapper.ModelMapper;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestStatusMapper;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestTypeMapper;
import ust.servicetool.service.root.domain.general.service.EquipmentTypeService;
import ust.servicetool.service.root.domain.general.service.GeneralDataService;
import ust.servicetool.service.root.domain.general.service.ManufacturerService;
import ust.servicetool.service.root.domain.general.service.ModelService;
import ust.servicetool.service.root.domain.general.service.ServiceRequestStatusService;
import ust.servicetool.service.root.domain.general.service.ServiceRequestTypeService;
import ust.servicetool.service.root.domain.location.mapper.RegionMapper;
import ust.servicetool.service.root.domain.location.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class GeneralDataServiceImpl implements GeneralDataService {

    private final RegionService regionService;
    private final RegionMapper regionMapper;
    private final ManufacturerService manufacturerService;
    private final ManufacturerMapper manufacturerMapper;
    private final ModelService modelService;
    private final ModelMapper modelMapper;
    private final EquipmentTypeService equipmentTypeService;
    private final EquipmentTypeMapper equipmentTypeMapper;
    private final ServiceRequestTypeService serviceRequestTypeService;
    private final ServiceRequestTypeMapper serviceRequestTypeMapper;
    private final ServiceRequestStatusService serviceRequestStatusService;
    private final ServiceRequestStatusMapper serviceRequestStatusMapper;

    @Override
    public GeneralDataDto buildGeneralData(Set<GeneralDataType> dataTypes) {
        var allData = CollectionUtils.isEmpty(dataTypes);
        var generalDataDto = new GeneralDataDto();
        if (allData || dataTypes.contains(GeneralDataType.REGION)) {
            var regions = regionService.findAll();
            var regionDtos = regionMapper.toDtos(regions);
            generalDataDto.setRegions(regionDtos);
        }
        if (allData || dataTypes.contains(GeneralDataType.MANUFACTURER)) {
            var manufacturers = manufacturerService.findAll();
            var manufacturerDtos = manufacturerMapper.toDtos(manufacturers);
            generalDataDto.setManufacturers(manufacturerDtos);
        }
        if (allData || dataTypes.contains(GeneralDataType.MODEL)) {
            var models = modelService.findAll();
            var modelDtos = modelMapper.toDtos(models);
            generalDataDto.setModels(modelDtos);
        }
        if (allData || dataTypes.contains(GeneralDataType.EQUIPMENT_TYPE)) {
            var equipmentTypes = equipmentTypeService.findAll();
            var equipmentTypeDtos = equipmentTypeMapper.toDtos(equipmentTypes);
            generalDataDto.setEquipmentTypes(equipmentTypeDtos);
        }
        if (allData || dataTypes.contains(GeneralDataType.SERVICE_REQUEST_TYPE)) {
            var serviceRequestTypes = serviceRequestTypeService.findAll();
            var serviceRequestTypeDtos = serviceRequestTypeMapper.toDtos(serviceRequestTypes);
            generalDataDto.setServiceRequestTypes(serviceRequestTypeDtos);
        }
        if (allData || dataTypes.contains(GeneralDataType.SERVICE_REQUEST_STATUS)) {
            var serviceRequestStatuses = serviceRequestStatusService.findAll();
            var serviceRequestStatusDtos = serviceRequestStatusMapper.toDtos(serviceRequestStatuses);
            generalDataDto.setServiceRequestStatuses(serviceRequestStatusDtos);
        }
        return generalDataDto;
    }
}
