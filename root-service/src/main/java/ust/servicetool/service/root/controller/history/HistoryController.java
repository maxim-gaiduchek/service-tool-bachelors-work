package ust.servicetool.service.root.controller.history;

import ust.servicetool.service.root.domain.history.dto.HistorySearchRequestDto;
import ust.servicetool.service.root.domain.history.dto.HistorySearchResultDto;
import ust.servicetool.service.root.domain.history.mapper.HistoryMapper;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;
    private final HistoryMapper historyMapper;

    @GetMapping
    @PreAuthorize("@historyAccessService.canRead(#requestDto)")
    public HistorySearchResultDto find(@ModelAttribute HistorySearchRequestDto requestDto) {
        var filter = historyMapper.requestToFilter(requestDto);
        return historyService.findAll(filter);
    }
}
