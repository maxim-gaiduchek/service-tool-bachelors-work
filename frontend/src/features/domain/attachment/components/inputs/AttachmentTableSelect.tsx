import React from 'react';

import { ToolOutlined } from '@ant-design/icons';

import {
    EntityTableSelect,
    EntityTableSelectMultipleProps,
    EntityTableSelectProps,
    EntityTableSelectSingleProps,
} from 'components/inputs';
import { DeletedStatus } from 'components/text';

import {
    AttachmentDto,
    isAttachmentDto,
    useAttachmentsQueryByIds,
    useAttachmentTableSelectModal,
} from 'features/domain/attachment';
import { formatUnitTitle } from 'features/domain/unit';

export type AttachmentTableSelectProps = Omit<
    EntityTableSelectProps<AttachmentDto>,
    | 'isEntity'
    | 'getEntityLabel'
    | 'useEntityTableSelectModal'
    | 'useEntitiesQueryByIds'
    | 'prefix'
>;

export const AttachmentTableSelect: React.FC<AttachmentTableSelectProps> = ({
    multiple,
    value,
    onChange,
    ...props
}) => {
    const selectProps = multiple
        ? ({
              ...props,
              multiple: true,
              value: value as EntityTableSelectMultipleProps<AttachmentDto>['value'],
              onChange:
                  onChange as EntityTableSelectMultipleProps<AttachmentDto>['onChange'],
          } as EntityTableSelectMultipleProps<AttachmentDto>)
        : ({
              ...props,
              multiple: false,
              value: value as EntityTableSelectSingleProps<AttachmentDto>['value'],
              onChange:
                  onChange as EntityTableSelectSingleProps<AttachmentDto>['onChange'],
          } as EntityTableSelectSingleProps<AttachmentDto>);

    const renderLabel = (attachment: AttachmentDto) => (
        <DeletedStatus deleted={attachment.deleted}>
            {formatUnitTitle(attachment)}
        </DeletedStatus>
    );

    return (
        <EntityTableSelect<AttachmentDto>
            {...selectProps}
            isEntity={isAttachmentDto}
            getEntityLabel={renderLabel}
            useEntityTableSelectModal={useAttachmentTableSelectModal}
            useEntitiesQueryByIds={useAttachmentsQueryByIds}
            prefix={<ToolOutlined />}
        />
    );
};
