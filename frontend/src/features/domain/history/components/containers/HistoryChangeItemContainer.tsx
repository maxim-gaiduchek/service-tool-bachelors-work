import React, { ReactNode } from 'react';

import { SwapRightOutlined } from '@ant-design/icons';
import { Flex, Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { InfoCardProps, InfoList } from 'components/containers/card';

import { isJsonPrimitive, JsonValue } from 'features/json';

import { HistoryChangeItem } from 'features/domain/history';

import { HistoryTextValue } from './HistoryTextValue';

export interface HistoryChangeItemConfig<T> {
    fieldName: keyof T;
    renderValue: (
        value: JsonValue | undefined,
        old: boolean,
    ) => React.ReactNode;
}

interface HistoryChangeItemContainerProps<T> {
    ns: string;
    changeItems?: HistoryChangeItem[];
    changeItemConfigs?: HistoryChangeItemConfig<T>[];
}

export const HistoryChangeItemContainer = <T,>({
    ns,
    changeItems = [],
    changeItemConfigs = [],
}: HistoryChangeItemContainerProps<T>) => {
    const { t } = useTranslation();
    const { t: tHistory } = useTranslation('history', { keyPrefix: 'change' });

    const renderTitle = (item: HistoryChangeItem) => {
        const key = `${ns}.field.${item.fieldName}.title`; // truck:page.detail.history.table.field.model.title
        const translation = t(key);
        if (translation !== key) {
            return translation;
        }
        if (item.fieldName?.length) {
            return item.fieldName;
        }
        return '-';
    };

    const renderDefaultValue = (
        value: JsonValue | undefined,
        old: boolean,
    ): ReactNode => {
        if (value === undefined || value === null || value === '') {
            return '-';
        }
        if (typeof value === 'boolean') {
            return tHistory(value ? 'yes' : 'no');
        }
        if (typeof value === 'string') {
            return <HistoryTextValue value={value} old={old} />;
        }
        if (isJsonPrimitive(value)) {
            return String(value);
        }
        if (Array.isArray(value) && value.every(isJsonPrimitive)) {
            return value.length ? value.map(String).join(', ') : '-';
        }
        return '-';
    };

    const renderValue = (
        value: JsonValue | undefined,
        fieldName: string | undefined,
        old: boolean,
    ): ReactNode => {
        const config = changeItemConfigs.find(
            (itemConfig) => itemConfig.fieldName === fieldName,
        );
        if (config) {
            return config.renderValue(value, old);
        }
        return renderDefaultValue(value, old);
    };

    const renderElements = (item: HistoryChangeItem) => (
        <Flex vertical gap="small">
            {item.elementsAdded !== undefined &&
                item.elementsAdded !== null && (
                    <span>
                        {tHistory('added')}:{' '}
                        {renderValue(item.elementsAdded, item.fieldName, false)}
                    </span>
                )}
            {item.elementsRemoved !== undefined &&
                item.elementsRemoved !== null && (
                    <Typography.Text type="secondary">
                        {tHistory('removed')}:{' '}
                        {renderValue(
                            item.elementsRemoved,
                            item.fieldName,
                            true,
                        )}
                    </Typography.Text>
                )}
        </Flex>
    );

    const hasElements = (item: HistoryChangeItem) =>
        (item.elementsAdded !== undefined && item.elementsAdded !== null) ||
        (item.elementsRemoved !== undefined && item.elementsRemoved !== null);

    const items: InfoCardProps['listItems'] = changeItems.map((item) => ({
        title: renderTitle(item),
        value: hasElements(item) ? (
            renderElements(item)
        ) : (
            <Flex gap="small" align="center" wrap>
                <Typography.Text type="secondary">
                    {renderValue(item.oldValue, item.fieldName, true)}
                </Typography.Text>
                <SwapRightOutlined />
                <Typography.Text>
                    {renderValue(item.newValue, item.fieldName, false)}
                </Typography.Text>
            </Flex>
        ),
    }));

    return <InfoList items={items} layout="horizontal" />;
};
