import React from 'react';

import {
    FileDoneOutlined,
    FireOutlined,
    PlusOutlined,
    StopOutlined,
} from '@ant-design/icons';
import { PATHS } from 'app/router';
import { HistoryTableProps } from 'features/domain/history';
import { useTranslation } from 'react-i18next';

import { LinkText } from 'components/text';
import { ForkliftComponentDto } from 'features/domain/forklift-component/dto';

interface UseForkliftComponentHistoryActionConfigProps {
    ns: string;
}

export const useForkliftComponentHistoryActionConfig = ({
    ns,
}: UseForkliftComponentHistoryActionConfigProps): HistoryTableProps<ForkliftComponentDto>['actionConfigs'] => {
    const { t } = useTranslation();
    return [
        {
            action: 'CREATE_FORKLIFT_COMPONENT',
        },
        {
            action: 'UPDATE_FORKLIFT_COMPONENT',
        },
        /* {
            action: 'ATTACH_COMPONENT_TO_FORKLIFT',
            // TODO
        },
        {
            action: 'DETACH_COMPONENT_FROM_FORKLIFT',
            // TODO
        }, */
        {
            action: 'CREATE_CONTRACT_FOR_FORKLIFT_COMPONENT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText
                    to={PATHS.COMPANIES.CONTRACTS.DETAIL(linkedEntityId!)}
                >
                    {t(`${ns}.field.contract.description`)} #{linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'UPDATE_CONTRACT_FOR_FORKLIFT_COMPONENT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText
                    to={PATHS.COMPANIES.CONTRACTS.DETAIL(linkedEntityId!)}
                >
                    {t(`${ns}.field.contract.description`)} #{linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'END_CONTRACT_FOR_FORKLIFT_COMPONENT',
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
            action: 'ATTACH_FORKLIFT_COMPONENT_TO_CONTRACT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText
                    to={PATHS.COMPANIES.CONTRACTS.DETAIL(linkedEntityId!)}
                >
                    {t(`${ns}.field.contract.description`)} #{linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'DETACH_FORKLIFT_COMPONENT_FROM_CONTRACT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText
                    to={PATHS.COMPANIES.CONTRACTS.DETAIL(linkedEntityId!)}
                >
                    {t(`${ns}.field.contract.description`)} #{linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'CREATE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText to={PATHS.SERVICE.REQUESTS.DETAIL(linkedEntityId!)}>
                    {t(`${ns}.field.serviceRequest.description`)} #
                    {linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT',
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
            action: 'UPDATE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT',
            renderDescription: ({ linkedEntityId }) => (
                <LinkText to={PATHS.SERVICE.REQUESTS.DETAIL(linkedEntityId!)}>
                    {t(`${ns}.field.serviceRequest.description`)} #
                    {linkedEntityId}
                </LinkText>
            ),
        },
        {
            action: 'CLOSE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT',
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
