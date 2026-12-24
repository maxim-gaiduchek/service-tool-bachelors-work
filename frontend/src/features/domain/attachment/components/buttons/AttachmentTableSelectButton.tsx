import React from 'react';

import {
    EntityTableSelectButton,
    EntityTableSelectButtonProps,
} from 'components/inputs';

import {
    AttachmentDto,
    isAttachmentDto,
    useAttachmentsQueryByIds,
    useAttachmentTableSelectModal,
} from 'features/domain/attachment';

export type AttachmentTableSelectButtonProps = Omit<
    EntityTableSelectButtonProps<AttachmentDto>,
    'isEntity' | 'useEntityTableSelectModal' | 'useEntitiesQueryByIds'
>;

export const AttachmentTableSelectButton: React.FC<
    AttachmentTableSelectButtonProps
> = (props) => (
    <EntityTableSelectButton<AttachmentDto>
        {...props}
        isEntity={isAttachmentDto}
        useEntityTableSelectModal={useAttachmentTableSelectModal}
        useEntitiesQueryByIds={useAttachmentsQueryByIds}
    />
);
