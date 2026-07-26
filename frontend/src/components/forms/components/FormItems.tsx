import React from 'react';

import { Col, Form, FormItemProps, Row, RowProps } from 'antd';
import { useTranslation } from 'react-i18next';

import { DividerCol } from 'components/grid';
import { TitleWithIcon } from 'components/text';

interface FormItemConfig extends Omit<FormItemProps, 'label' | 'children'> {
    type?: 'formItem';
    field: string;
    label?: string | false;
    children: React.ReactNode;
}

interface RegularItemConfig {
    type: 'regularItem';
    children: React.ReactNode;
}

type ItemConfig = FormItemConfig | RegularItemConfig;

interface ItemsColConfig {
    section?: string;
    icon?: React.ReactNode;
    span?: number;
    items?: ItemConfig[];
}

interface ItemsRowConfig {
    title?: string | false;
    section?: string;
    icon?: React.ReactNode;
    gutter?: RowProps['gutter'];
    withDividers?: boolean;
    cols?: ItemsColConfig[];
}

export interface FormItemsProps {
    ns: string;
    rows?: ItemsRowConfig[];
}

export const FormItems = ({ ns, rows = [] }: FormItemsProps) => {
    const { t } = useTranslation();
    return (
        <>
            {rows.map((row, rowIndex) => (
                <Row key={row.section ?? rowIndex} gutter={row.gutter}>
                    {(row.title || row.section) && (
                        <TitleWithIcon icon={row.icon} level={4}>
                            {row.title
                                ? row.title
                                : t(`${ns}.sections.${row.section}`)}
                        </TitleWithIcon>
                    )}
                    {row.cols?.map((col, colIndex, cols) => {
                        const divide =
                            (row.withDividers ||
                                row.withDividers === undefined) &&
                            colIndex < cols.length - 1;
                        return (
                            <>
                                <Col
                                    key={col.section ?? colIndex}
                                    span={
                                        divide && col.span
                                            ? col.span - 1
                                            : col.span
                                    }
                                >
                                    {col.section && (
                                        <TitleWithIcon
                                            icon={col.icon}
                                            level={5}
                                        >
                                            {t(`${ns}.sections.${col.section}`)}
                                        </TitleWithIcon>
                                    )}
                                    {col.items?.map((item, itemIndex) => {
                                        if (item.type === 'regularItem') {
                                            return item.children;
                                        }
                                        const {
                                            field,
                                            children,
                                            label,
                                            ...formItemProps
                                        } = item;
                                        return (
                                            <Form.Item
                                                key={field ?? itemIndex}
                                                {...formItemProps}
                                                name={
                                                    formItemProps.name ?? field
                                                }
                                                label={
                                                    label === false
                                                        ? undefined
                                                        : (label ??
                                                          t(
                                                              `${ns}.fields.${field}.label`,
                                                          ))
                                                }
                                            >
                                                {children}
                                            </Form.Item>
                                        );
                                    })}
                                </Col>
                                {divide && <DividerCol span={1} />}
                            </>
                        );
                    })}
                </Row>
            ))}
        </>
    );
};
