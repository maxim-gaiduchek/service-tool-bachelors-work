import React from 'react';

import { EntityFilter } from 'components/forms';

import {
    AttachmentFilteringConfig,
    AttachmentsSearchParams,
} from 'features/domain/attachment';

import { useAttachmentFilterFormItems } from './useAttachmentFilterFormItems';

interface AttachmentsFilterProps {
    filteringConfig?: AttachmentFilteringConfig;
}

interface AttachmentsFormParams extends Omit<
    AttachmentsSearchParams,
    'yearOfProductionMin' | 'yearOfProductionMax'
> {
    yearOfProductionRange: [
        AttachmentsSearchParams['yearOfProductionMin'],
        AttachmentsSearchParams['yearOfProductionMax'],
    ];
}

export const AttachmentsFilter: React.FC<AttachmentsFilterProps> = ({
    filteringConfig,
}) => {
    const ns = 'attachment:filter';
    const formItemsProps = useAttachmentFilterFormItems({ ns });

    const toFormParams = ({
        yearOfProductionMin,
        yearOfProductionMax,
        ...searchParams
    }: AttachmentsSearchParams): AttachmentsFormParams => ({
        ...searchParams,
        yearOfProductionRange: [yearOfProductionMin, yearOfProductionMax],
    });

    const toSearchParams = ({
        yearOfProductionRange: [yearOfProductionMin, yearOfProductionMax],
        ...formParams
    }: AttachmentsFormParams): AttachmentsSearchParams => ({
        ...formParams,
        yearOfProductionMin,
        yearOfProductionMax,
    });

    return (
        <EntityFilter
            ns={ns}
            filteringConfig={filteringConfig}
            formItemsProps={formItemsProps}
            paramsMapper={{ toFormParams, toSearchParams }}
        />
    );
};
