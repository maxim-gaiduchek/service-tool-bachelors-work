import React, { ReactNode } from 'react';

import { SwapRightOutlined } from '@ant-design/icons';
import { Space, Typography } from 'antd';
import { HistoryChangeItem } from 'features/domain/history';
import { isJsonPrimitive, JsonValue } from 'features/json';
import { useTranslation } from 'react-i18next';

import { InfoCardProps, InfoList } from 'components/containers/card';

export interface HistoryChangeItemConfig<T> {
    fieldName: keyof T;
    renderValue: (value: JsonValue, old: boolean) => React.ReactNode;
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

    const renderTitle = (item: HistoryChangeItem) => {
        const key = `${ns}.field.${item.fieldName}.title`; // forklift.page.detail.history.table.field.model.title
        const translation = t(key);
        if (translation !== key) {
            return translation;
        }
        if (item.fieldName?.length) {
            return item.fieldName;
        }
        return '-';
    };

    const renderValue = (
        value: JsonValue | undefined,
        fieldName: string | undefined,
        old: boolean,
    ): ReactNode => {
        if (!value) {
            return '-';
        }
        const config = changeItemConfigs.find(
            (itemConfig) => itemConfig.fieldName === fieldName,
        );
        if (config) {
            return config.renderValue(value, old);
        }
        if (isJsonPrimitive(value)) {
            return String(value);
        }
        return '-';
    };

    const items: InfoCardProps['listItems'] = changeItems.map((item) => ({
        title: renderTitle(item),
        value: (
            <Space size="small">
                <Typography.Text type="secondary">
                    {renderValue(item.oldValue, item.fieldName, true)}
                </Typography.Text>
                <SwapRightOutlined />
                <Typography.Text>
                    {renderValue(item.newValue, item.fieldName, false)}
                </Typography.Text>
            </Space>
        ),
    }));

    return <InfoList items={items} />;
};
