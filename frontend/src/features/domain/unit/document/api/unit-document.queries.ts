import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import { UnitDocumentDto } from 'features/domain/unit/document';
import { CustomAxiosError } from 'features/errors';

import { unitDocumentApi } from './unit-document.api';
import { unitDocumentKeysFactory } from './unit-document.keys';

export const useUnitDocumentQuery = (
    unitId: number | undefined,
): UseQueryResult<UnitDocumentDto[], CustomAxiosError> =>
    useQuery({
        queryKey: unitDocumentKeysFactory.unitDocuments(unitId),
        queryFn: () => unitDocumentApi.getAll(unitId!),
        enabled: !!unitId,
    });
