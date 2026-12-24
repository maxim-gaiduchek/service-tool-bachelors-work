import React, { ReactNode, useMemo } from 'react';

import {
    DeleteOutlined,
    EditOutlined,
    LinkOutlined,
    PlusOutlined,
} from '@ant-design/icons';
import { TableProps, Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import dayjs from 'features/dates';

import {
    HistoryAction,
    HistoryChangeItemConfig,
    HistoryChangeItemContainer,
    HistoryDto,
    HistoryOperationType,
} from 'features/domain/history';
import { UserBadge } from 'features/domain/user';

export interface HistoryTableActionConfig {
    action: HistoryAction;
    icon?: ReactNode;
    renderTitle?: (history: HistoryDto) => ReactNode;
    renderDescription?: (history: HistoryDto) => ReactNode;
}

interface UseHistoryTableColumnsHookProps<T> {
    actionConfigs?: HistoryTableActionConfig[];
    changeItemConfigs?: HistoryChangeItemConfig<T>[];
    ns: string;
}

const defaultOperationIcons: Record<HistoryOperationType, ReactNode> = {
    CREATE: <PlusOutlined />,
    UPDATE: <EditOutlined />,
    DELETE: <DeleteOutlined />,
    CREATE_LINKED_ENTITY: (
        <>
            <LinkOutlined /> <PlusOutlined />
        </>
    ),
    UPDATE_LINKED_ENTITY: (
        <>
            <LinkOutlined /> <EditOutlined />
        </>
    ),
    DELETE_LINKED_ENTITY: (
        <>
            <LinkOutlined /> <DeleteOutlined />
        </>
    ),
};

export const useHistoryTableColumns = <T,>({
    actionConfigs = [],
    changeItemConfigs = [],
    ns,
}: UseHistoryTableColumnsHookProps<T>): TableProps<HistoryDto>['columns'] => {
    const { t } = useTranslation('history');

    const actionConfigMap = useMemo(
        () =>
            new Map<HistoryAction, HistoryTableActionConfig>(
                actionConfigs.map((config) => [config.action, config]),
            ),
        [actionConfigs],
    );

    return useMemo(() => {
        const defaultRenderDescription = (history: HistoryDto) => {
            if (
                history.operationType !== 'UPDATE' &&
                history.operationType !== 'UPDATE_LINKED_ENTITY'
            ) {
                return null;
            }
            return (
                <HistoryChangeItemContainer
                    changeItems={history.changes}
                    changeItemConfigs={changeItemConfigs}
                    ns={ns}
                />
            );
        };

        return [
            {
                key: 'icon',
                width: 80,
                align: 'center',
                render: (_, history) =>
                    actionConfigMap.get(history.action)?.icon ??
                    defaultOperationIcons[history.operationType],
            },
            {
                key: 'title',
                title: t('table.columns.title'),
                dataIndex: 'action',
                render: (action: HistoryAction, history: HistoryDto) => (
                    <Typography.Text strong>
                        {actionConfigMap.get(action)?.renderTitle?.(history) ??
                            t(`historyAction.${action}`)}
                    </Typography.Text>
                ),
            },
            {
                key: 'description',
                title: t('table.columns.description'),
                width: '30%',
                render: (_, history) =>
                    actionConfigMap
                        .get(history.action)
                        ?.renderDescription?.(history) ??
                    defaultRenderDescription(history),
            },
            {
                key: 'createdAt',
                title: t('table.columns.createdAt'),
                dataIndex: 'createdAt',
                render: (createdAt) => dayjs(createdAt).format('L LT'),
            },
            {
                key: 'createdByUser',
                title: t('table.columns.createdByUser'),
                dataIndex: 'createdByUser',
                width: '20%',
                render: (user: HistoryDto['createdByUser']) =>
                    user ? (
                        <UserBadge user={user} />
                    ) : (
                        <Typography.Text type="secondary">
                            {t('system')}
                        </Typography.Text>
                    ),
            },
        ] satisfies TableProps<HistoryDto>['columns'];
    }, [actionConfigMap, changeItemConfigs, ns, t]);
};
