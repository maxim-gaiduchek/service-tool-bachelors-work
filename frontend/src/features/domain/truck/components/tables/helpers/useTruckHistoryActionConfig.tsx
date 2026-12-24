import {
    FileDoneOutlined,
    FileOutlined,
    FireOutlined,
    PlusOutlined,
    StopOutlined,
} from '@ant-design/icons';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';

import { useCustomFieldsHistoryActionConfig } from 'features/domain/custom-field';
import {
    HistoryDto,
    HistoryLinkedEntityBadge,
    HistoryTableProps,
} from 'features/domain/history';
import { TruckDto } from 'features/domain/truck';
import { UnitDocumentHistoryDescription } from 'features/domain/unit/document';

interface UseTruckHistoryActionConfigProps {
    ns: string;
}

export const useTruckHistoryActionConfig = ({
    ns,
}: UseTruckHistoryActionConfigProps): HistoryTableProps<TruckDto>['actionConfigs'] => {
    const { t } = useTranslation();
    const customFieldsActionConfig = useCustomFieldsHistoryActionConfig();

    const renderContract = (history: HistoryDto) => (
        <HistoryLinkedEntityBadge
            history={history}
            label={t(`${ns}.field.contract.description`)}
            buildPath={PATHS.COMPANIES.CONTRACTS.DETAIL}
        />
    );
    const renderServiceRequest = (history: HistoryDto) => (
        <HistoryLinkedEntityBadge
            history={history}
            label={t(`${ns}.field.serviceRequest.description`)}
            buildPath={PATHS.SERVICE.REQUESTS.DETAIL}
        />
    );
    const renderDocument = (history: HistoryDto) => (
        <UnitDocumentHistoryDescription history={history} />
    );

    return [
        {
            action: 'CREATE_TRUCK',
        },
        {
            action: 'UPDATE_TRUCK',
        },
        {
            action: 'DELETE_TRUCK',
        },
        {
            action: 'ATTACH_ATTACHMENTS_TO_TRUCK',
        },
        {
            action: 'CREATE_CONTRACT_FOR_TRUCK',
            renderDescription: renderContract,
        },
        {
            action: 'UPDATE_CONTRACT_FOR_TRUCK',
            renderDescription: renderContract,
        },
        {
            action: 'DELETE_CONTRACT_FOR_TRUCK',
            renderDescription: renderContract,
        },
        {
            action: 'END_CONTRACT_FOR_TRUCK',
            icon: <StopOutlined />,
            renderDescription: renderContract,
        },
        {
            action: 'ATTACH_TRUCK_TO_CONTRACT',
            renderDescription: renderContract,
        },
        {
            action: 'DETACH_TRUCK_FROM_CONTRACT',
            renderDescription: renderContract,
        },
        {
            action: 'CREATE_SERVICE_REQUEST_FOR_TRUCK',
            renderDescription: renderServiceRequest,
        },
        {
            action: 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_TRUCK',
            icon: (
                <>
                    <FireOutlined /> <PlusOutlined />
                </>
            ),
            renderDescription: renderServiceRequest,
        },
        {
            action: 'UPDATE_SERVICE_REQUEST_FOR_TRUCK',
            renderDescription: renderServiceRequest,
        },
        {
            action: 'CLOSE_SERVICE_REQUEST_FOR_TRUCK',
            icon: <FileDoneOutlined />,
            renderDescription: renderServiceRequest,
        },
        {
            action: 'CREATE_DOCUMENT_FOR_TRUCK',
            icon: (
                <>
                    <FileOutlined /> <PlusOutlined />
                </>
            ),
            renderDescription: renderDocument,
        },
        {
            action: 'DELETE_DOCUMENT_FOR_TRUCK',
            renderDescription: renderDocument,
        },
        customFieldsActionConfig,
    ];
};
