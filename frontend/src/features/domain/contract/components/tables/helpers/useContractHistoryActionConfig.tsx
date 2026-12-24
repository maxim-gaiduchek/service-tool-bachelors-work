import { StopOutlined } from '@ant-design/icons';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';

import { ContractDto } from 'features/domain/contract';
import { useCustomFieldsHistoryActionConfig } from 'features/domain/custom-field';
import {
    HistoryDto,
    HistoryLinkedEntityBadge,
    HistoryTableProps,
} from 'features/domain/history';

export const useContractHistoryActionConfig =
    (): HistoryTableProps<ContractDto>['actionConfigs'] => {
        const { t } = useTranslation('contract', {
            keyPrefix: 'page.detail.history.table.field',
        });
        const customFieldsActionConfig = useCustomFieldsHistoryActionConfig();

        const renderTruck = (history: HistoryDto) => (
            <HistoryLinkedEntityBadge
                history={history}
                label={t('truck.description')}
                buildPath={PATHS.TRUCKS.DETAIL}
            />
        );
        const renderAttachment = (history: HistoryDto) => (
            <HistoryLinkedEntityBadge
                history={history}
                label={t('attachment.description')}
                buildPath={PATHS.TRUCKS.ATTACHMENTS.DETAIL}
            />
        );

        return [
            {
                action: 'CREATE_CONTRACT',
            },
            {
                action: 'UPDATE_CONTRACT',
            },
            {
                action: 'DELETE_CONTRACT',
            },
            {
                action: 'END_CONTRACT',
                icon: <StopOutlined />,
            },
            {
                action: 'ATTACH_UNITS_TO_CONTRACT',
            },
            {
                action: 'ATTACH_TRUCK_TO_CONTRACT',
                renderDescription: renderTruck,
            },
            {
                action: 'DETACH_TRUCK_FROM_CONTRACT',
                renderDescription: renderTruck,
            },
            {
                action: 'ATTACH_ATTACHMENT_TO_CONTRACT',
                renderDescription: renderAttachment,
            },
            {
                action: 'DETACH_ATTACHMENT_FROM_CONTRACT',
                renderDescription: renderAttachment,
            },
            customFieldsActionConfig,
        ];
    };
