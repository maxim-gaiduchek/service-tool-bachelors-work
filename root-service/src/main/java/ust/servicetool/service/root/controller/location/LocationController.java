package ust.servicetool.service.root.controller.location;

import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.dto.LocationSearchRequestDto;
import ust.servicetool.service.root.domain.location.dto.LocationSearchResultDto;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.location.service.LocationService;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Locations", description = "Location management API")
@RestController
@RequestMapping("/regions/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;
    private final LocationMapper locationMapper;

    @GetMapping("/{id}")
    @PreAuthorize("@accessService.hasAccessToLocation(#id)")
    public LocationDto get(@PathVariable Long id) {
        var location = locationService.getByIdOrThrow(id);
        return locationMapper.toDto(location);
    }

    @GetMapping
    public LocationSearchResultDto search(@ModelAttribute LocationSearchRequestDto searchRequestDto) {
        var filter = locationMapper.requestToFilter(searchRequestDto);
        return locationService.findAll(filter);
    }

    @PostMapping
    @RolesAllowed({"ADMIN"})
    public LocationDto create(@RequestBody @Validated(CreateGroup.class) LocationDto locationDto) {
        var location = locationService.create(locationDto);
        return locationMapper.toDto(location);
    }

    @PutMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    public LocationDto update(@PathVariable Long id,
                              @RequestBody @Validated(UpdateGroup.class) LocationDto locationDto) {
        var location = locationService.update(id, locationDto);
        return locationMapper.toDto(location);
    }

    @DeleteMapping("/{id}")
    @RolesAllowed({"ADMIN"})
    public void delete(@PathVariable Long id) {
        locationService.delete(id);
    }
}
