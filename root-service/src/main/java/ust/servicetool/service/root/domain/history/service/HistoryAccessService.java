package ust.servicetool.service.root.domain.history.service;

import ust.servicetool.service.root.domain.history.dto.HistorySearchRequestDto;

public interface HistoryAccessService {

    boolean canRead(HistorySearchRequestDto requestDto);
}
