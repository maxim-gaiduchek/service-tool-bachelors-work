import React from 'react';

import { ToolOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';
import { hasAccess } from 'components/buttons';
import { SectionHeader } from 'components/text';

import { useUser } from 'features/auth';
import { IdDto } from 'features/common';

import {
    AttachmentDto,
    AttachmentTableSelectButton,
} from 'features/domain/attachment';
import {
    ContractDto,
    isContractEnded,
    useContractUpdateUnitsMutation,
} from 'features/domain/contract';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

interface ContractAttachmentsTableHeaderProps {
    contract: ContractDto;
}

export const ContractAttachmentsTableHeader: React.FC<
    ContractAttachmentsTableHeaderProps
> = ({ contract }) => {
    const { id, units } = contract;
    const { notification } = useApp();
    const { user } = useUser();
    const canUpdateUnits =
        hasAccess(user, COMPANY_MANAGEMENT_ROLES) && !isContractEnded(contract);
    const { t } = useTranslation('contract', {
        keyPrefix: 'page.detail.attachment.table.header',
    });

    const { mutateAsync: updateContractUnits } = useContractUpdateUnitsMutation(
        { errorTitle: () => t('add.error') },
    );

    const { attachments, otherUnits } = units?.reduce(
        (acc, { id: unitId, type: unitType }) => {
            if (unitType === 'ATTACHMENT') {
                acc.attachments.push({ id: unitId });
            } else {
                acc.otherUnits.push({ id: unitId });
            }
            return acc;
        },
        {
            attachments: [] as IdDto[],
            otherUnits: [] as IdDto[],
        },
    ) ?? {
        trucks: [],
        otherUnits: [],
    };

    const handleOnEntitiesSelect = async (newAttachments: AttachmentDto[]) => {
        const resultDto = await updateContractUnits({
            id,
            entity: {
                units: [
                    ...newAttachments.map(({ id: attachmentId }) => ({
                        id: attachmentId,
                    })),
                    ...otherUnits,
                ],
            },
        });
        notification.success({
            description: t('add.success', {
                contractNumber: resultDto.contractNumber,
            }),
        });
    };

    return (
        <SectionHeader
            title={t('title')}
            icon={<ToolOutlined />}
            extra={
                canUpdateUnits && (
                    <AttachmentTableSelectButton
                        value={attachments}
                        onEntitiesSelect={handleOnEntitiesSelect}
                        type="primary"
                    >
                        {t('add.button')}
                    </AttachmentTableSelectButton>
                )
            }
        />
    );
};
