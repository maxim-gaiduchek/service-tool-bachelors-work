import React from 'react';

import { Col, Flex, FlexProps, Form, FormItemProps, Row, RowProps } from 'antd';
import { useTranslation } from 'react-i18next';

import { DividerCol } from 'components/grid';
import { useScreenBreakpoints } from 'components/layout';
import { SectionHeader, TitleWithIcon } from 'components/text';

interface FormItemConfig extends Omit<FormItemProps, 'label' | 'children'> {
    type?: 'formItem';
    field: string;
    label?: string | false;
    children: React.ReactNode;
}

interface RegularItemConfig {
    type: 'regularItem';
    key: string;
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
    containerProps?: FlexProps;
}

export const FormItems = ({
    ns,
    containerProps,
    rows = [],
}: FormItemsProps) => {
    const { t } = useTranslation();
    const { isPhone } = useScreenBreakpoints();
    return (
        <Flex vertical {...containerProps}>
            {rows.map((row, rowIndex) => (
                <Row key={row.section ?? rowIndex} gutter={row.gutter}>
                    {(row.title || row.section) && (
                        <SectionHeader
                            icon={row.icon}
                            title={
                                row.title
                                    ? row.title
                                    : t(`${ns}.sections.${row.section}`)
                            }
                        />
                    )}
                    {row.cols?.map((col, colIndex, cols) => {
                        const divide =
                            !isPhone &&
                            (row.withDividers ||
                                row.withDividers === undefined) &&
                            colIndex < cols.length - 1;
                        const span =
                            divide && col.span ? col.span - 1 : col.span;
                        return (
                            <React.Fragment key={col.section ?? colIndex}>
                                <Col span={isPhone ? 24 : span}>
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
                                            return (
                                                <React.Fragment key={item.key}>
                                                    {item.children}
                                                </React.Fragment>
                                            );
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
                            </React.Fragment>
                        );
                    })}
                </Row>
            ))}
        </Flex>
    );
};
