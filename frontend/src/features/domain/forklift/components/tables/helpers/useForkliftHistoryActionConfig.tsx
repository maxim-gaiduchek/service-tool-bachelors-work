import {
    FileDoneOutlined,
    FireOutlined,
    PlusOutlined,
    StopOutlined,
} from '@ant-design/icons';
import { PATHS } from 'app/router';
import { ForkliftDto } from 'features/domain/forklift';
import { HistoryTableProps } from 'features/domain/history';
import { useTranslation } from 'react-i18next';

import { LinkText } from 'components/text';

interface UseForkliftHistoryActionConfigProps {
    ns: string;
}

export const useForkliftHistoryActionConfig = ({
    ns,
}: UseForkliftHistoryActionConfigProps): HistoryTableProps<ForkliftDto>['actionConfigs'] => {
    const { t } = useTranslation();
    return [
        {
            action: 'CREATE_FORKLIFT',
        },
        {
            action: 'UPDATE_FORKLIFT',
        },
        /* {
            action: 'ATTACH_COMPONENTS_TO_FORKLIFT',
            // TODO
        }, */
        {
            action: 'CREATE_CONTRACT_FOR_FORKLIFT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText
                    to={PATHS.COMPANIES.CONTRACTS.DETAIL(linkedEntityId!)}
                >
                    {t(`${ns}.field.contract.description`)} #{linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'UPDATE_CONTRACT_FOR_FORKLIFT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText
                    to={PATHS.COMPANIES.CONTRACTS.DETAIL(linkedEntityId!)}
                >
                    {t(`${ns}.field.contract.description`)} #{linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'END_CONTRACT_FOR_FORKLIFT',
            icon: <StopOutlined />,
            renderDescription: ({ linkedEntityId }) => (
                <LinkText
                    to={PATHS.COMPANIES.CONTRACTS.DETAIL(linkedEntityId!)}
                >
                    {t(`${ns}.field.contract.description`)} #{linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'ATTACH_FORKLIFT_TO_CONTRACT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText
                    to={PATHS.COMPANIES.CONTRACTS.DETAIL(linkedEntityId!)}
                >
                    {t(`${ns}.field.contract.description`)} #{linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'DETACH_FORKLIFT_FROM_CONTRACT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText
                    to={PATHS.COMPANIES.CONTRACTS.DETAIL(linkedEntityId!)}
                >
                    {t(`${ns}.field.contract.description`)} #{linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'CREATE_SERVICE_REQUEST_FOR_FORKLIFT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText to={PATHS.SERVICE.REQUESTS.DETAIL(linkedEntityId!)}>
                    {t(`${ns}.field.serviceRequest.description`)} #
                    {linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_FORKLIFT',
            icon: (
                <>
                    <FireOutlined /> <PlusOutlined />
                </>
            ),
            renderDescription: ({ linkedEntityId }) => (
                <LinkText to={PATHS.SERVICE.REQUESTS.DETAIL(linkedEntityId!)}>
                    {t(`${ns}.field.serviceRequest.description`)} #
                    {linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'UPDATE_SERVICE_REQUEST_FOR_FORKLIFT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText to={PATHS.SERVICE.REQUESTS.DETAIL(linkedEntityId!)}>
                    {t(`${ns}.field.serviceRequest.description`)} #
                    {linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'CLOSE_SERVICE_REQUEST_FOR_FORKLIFT',
            icon: <FileDoneOutlined />,
            renderDescription: ({ linkedEntityId }) => (
                <LinkText to={PATHS.SERVICE.REQUESTS.DETAIL(linkedEntityId!)}>
                    {t(`${ns}.field.serviceRequest.description`)} #
                    {linkedEntityId}
                </LinkText>
            ),
        },
    ];
};
