import React from 'react';

import { Typography } from 'antd';
import { IdDto } from 'features/common';
import {
    ContractDto,
    useContractUpdateUnitsMutation,
} from 'features/domain/contract';
import {
    ForkliftComponentDto,
    ForkliftComponentTableSelectButton,
} from 'features/domain/forklift-component';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';
import { StretchedFlex } from 'components/containers';

interface ContractAttachmentsTableHeaderProps {
    contract: ContractDto;
}

export const ContractAttachmentsTableHeader: React.FC<
    ContractAttachmentsTableHeaderProps
> = ({ contract: { id, units } }) => {
    const { notification } = useApp();
    const { t } = useTranslation('contract', {
        keyPrefix: 'page.detail.attachment.table.header',
    });

    const { mutateAsync: updateContractUnits } =
        useContractUpdateUnitsMutation();

    const { attachments, otherUnits } = units?.reduce(
        (acc, { id: unitId, type: unitType }) => {
            if (unitType === 'FORKLIFT_COMPONENT') {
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

    const handleOnEntitiesSelect = async (
        newAttachments: ForkliftComponentDto[],
    ) => {
        try {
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
                description: t('add.success', { id: resultDto.id }),
            });
        } catch (e) {
            notification.error({
                description: t('add.error'),
            });
            throw e;
        }
    };

    return (
        <StretchedFlex byWidth justify="space-between" align="center">
            <Typography.Title level={3}>{t('title')}</Typography.Title>
            <ForkliftComponentTableSelectButton
                value={attachments}
                onEntitiesSelect={handleOnEntitiesSelect}
                type="primary"
            >
                {t('add.button')}
            </ForkliftComponentTableSelectButton>
        </StretchedFlex>
    );
};
