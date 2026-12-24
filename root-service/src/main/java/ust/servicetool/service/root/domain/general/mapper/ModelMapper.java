package ust.servicetool.service.root.domain.general.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.dto.ModelSearchRequestDto;
import ust.servicetool.service.root.domain.general.filter.ModelFilter;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class, uses = {ManufacturerMapper.class})
public interface ModelMapper {

    ModelDto toDto(Model model);

    List<ModelDto> toDtos(List<Model> models);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "manufacturer", ignore = true)
    Model toEntity(ModelDto modelDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    void update(@MappingTarget Model modelToUpdate, ModelDto modelUpdateFrom);

    ModelFilter requestToFilter(ModelSearchRequestDto requestDto);
}
