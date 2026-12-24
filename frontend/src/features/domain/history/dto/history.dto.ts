import { JsonValue } from 'features/json';

import {
    HistoryAction,
    HistoryEntityType,
    HistoryOperationType,
} from 'features/domain/history';
import { UserDto } from 'features/domain/user';

export interface HistoryDto {
    id: number;
    entityId: number;
    entityType: HistoryEntityType;
    linkedEntityId?: number;
    linkedEntityType?: HistoryEntityType;
    linkedContractNumber?: string;
    createdByUser?: UserDto | null;
    operationType: HistoryOperationType;
    action: HistoryAction;
    changes?: HistoryChangeItem[];
    createdAt: string;
}

export interface HistoryChangeItem {
    fieldName?: string;
    oldValue?: JsonValue;
    newValue?: JsonValue;
    elementsAdded?: JsonValue;
    elementsRemoved?: JsonValue;
}
