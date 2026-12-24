import {
    FileDoneOutlined,
    FileOutlined,
    FireOutlined,
    PlusOutlined,
    StopOutlined,
} from '@ant-design/icons';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';

import { AttachmentDto } from 'features/domain/attachment';
import { useCustomFieldsHistoryActionConfig } from 'features/domain/custom-field';
import {
    HistoryDto,
    HistoryLinkedEntityBadge,
    HistoryTableProps,
} from 'features/domain/history';
import { UnitDocumentHistoryDescription } from 'features/domain/unit/document';

interface UseAttachmentHistoryActionConfigProps {
    ns: string;
}

export const useAttachmentHistoryActionConfig = ({
    ns,
}: UseAttachmentHistoryActionConfigProps): HistoryTableProps<AttachmentDto>['actionConfigs'] => {
    const { t } = useTranslation();
    const customFieldsActionConfig = useCustomFieldsHistoryActionConfig();

    const renderTruck = (history: HistoryDto) => (
        <HistoryLinkedEntityBadge
            history={history}
            label={t(`${ns}.field.truck.description`)}
            buildPath={PATHS.TRUCKS.DETAIL}
        />
    );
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
            action: 'CREATE_ATTACHMENT',
        },
        {
            action: 'UPDATE_ATTACHMENT',
        },
        {
            action: 'DELETE_ATTACHMENT',
        },
        {
            action: 'ATTACH_ATTACHMENT_TO_TRUCK',
            renderDescription: renderTruck,
        },
        {
            action: 'DETACH_ATTACHMENT_FROM_TRUCK',
            renderDescription: renderTruck,
        },
        {
            action: 'CREATE_CONTRACT_FOR_ATTACHMENT',
            renderDescription: renderContract,
        },
        {
            action: 'UPDATE_CONTRACT_FOR_ATTACHMENT',
            renderDescription: renderContract,
        },
        {
            action: 'DELETE_CONTRACT_FOR_ATTACHMENT',
            renderDescription: renderContract,
        },
        {
            action: 'END_CONTRACT_FOR_ATTACHMENT',
            icon: <StopOutlined />,
            renderDescription: renderContract,
        },
        {
            action: 'ATTACH_ATTACHMENT_TO_CONTRACT',
            renderDescription: renderContract,
        },
        {
            action: 'DETACH_ATTACHMENT_FROM_CONTRACT',
            renderDescription: renderContract,
        },
        {
            action: 'CREATE_SERVICE_REQUEST_FOR_ATTACHMENT',
            renderDescription: renderServiceRequest,
        },
        {
            action: 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_ATTACHMENT',
            icon: (
                <>
                    <FireOutlined /> <PlusOutlined />
                </>
            ),
            renderDescription: renderServiceRequest,
        },
        {
            action: 'UPDATE_SERVICE_REQUEST_FOR_ATTACHMENT',
            renderDescription: renderServiceRequest,
        },
        {
            action: 'CLOSE_SERVICE_REQUEST_FOR_ATTACHMENT',
            icon: <FileDoneOutlined />,
            renderDescription: renderServiceRequest,
        },
        {
            action: 'CREATE_DOCUMENT_FOR_ATTACHMENT',
            icon: (
                <>
                    <FileOutlined /> <PlusOutlined />
                </>
            ),
            renderDescription: renderDocument,
        },
        {
            action: 'DELETE_DOCUMENT_FOR_ATTACHMENT',
            renderDescription: renderDocument,
        },
        customFieldsActionConfig,
    ];
};
