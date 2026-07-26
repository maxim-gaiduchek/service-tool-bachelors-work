import React from 'react';

import { Typography } from 'antd';
import { ForkliftComponentDto } from 'features/domain/forklift-component';
import {
    useForkliftComponentChangeItemConfig,
    useForkliftComponentHistoryActionConfig,
} from 'features/domain/forklift-component/components/tables/helpers';
import { HistoryTable } from 'features/domain/history';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';

interface ForkliftComponentHistoryTableProps {
    forkliftComponent: ForkliftComponentDto;
}

export const ForkliftComponentHistoryTable: React.FC<
    ForkliftComponentHistoryTableProps
> = ({ forkliftComponent }) => {
    const { t } = useTranslation();
    const ns = 'forkliftComponent.page.detail.history.table';

    const forkliftComponentActionConfigs =
        useForkliftComponentHistoryActionConfig({ ns });
    const forkliftComponentChangeItemConfigs =
        useForkliftComponentChangeItemConfig();

    return (
        <StretchedFlex vertical byWidth>
            <Typography.Title level={3}>
                {t(`${ns}.header.title`)}
            </Typography.Title>
            <HistoryTable
                entityId={forkliftComponent.id}
                entityType="FORKLIFT_COMPONENT"
                actionConfigs={forkliftComponentActionConfigs}
                changeItemConfigs={forkliftComponentChangeItemConfigs}
                ns={ns}
            />
        </StretchedFlex>
    );
};
