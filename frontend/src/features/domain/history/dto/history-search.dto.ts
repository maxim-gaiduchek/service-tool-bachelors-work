import {
    BasePageDto,
    BaseSearchParams,
    BaseSortVariant,
} from 'features/search';

import {
    HistoryAction,
    HistoryDto,
    HistoryEntityType,
    HistoryOperationType,
} from 'features/domain/history';

export type HistorySortVariant =
    'createdBy' | 'operationType' | 'action' | BaseSortVariant;

export interface HistorySearchParams extends BaseSearchParams<HistorySortVariant> {
    entityIds?: number[];
    entityTypes?: HistoryEntityType[];
    linkedEntityIds?: number[];
    linkedEntityTypes?: HistoryEntityType[];
    createdByUserIds?: number[];
    operationTypes?: HistoryOperationType[];
    actions?: HistoryAction[];
}

export interface HistoryPageDto extends BasePageDto {
    histories: HistoryDto[];
}
