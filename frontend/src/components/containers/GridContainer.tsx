import React from 'react';

import { Col, Row, Space } from 'antd';

export interface GridContainerColItem {
    key: string;
    children: React.ReactNode;
}

export interface GridContainerColInfo {
    key: string;
    items: GridContainerColItem[];
}

export interface GridContainerRowInfo {
    key: string;
    minCols?: number;
    maxCols?: number;
    cols: GridContainerColInfo[];
}

export interface GridContainerProps {
    rows: GridContainerRowInfo[];
    gutter?: [number, number];
}

export interface GridContainerRowProps {
    row: GridContainerRowInfo;
    gutter?: [number, number];
}

const clamp = (value: number, min: number, max: number) =>
    Math.min(Math.max(value, min), max);

const getSpanByCols = (cols: number) => Math.floor(24 / cols);

const getResponsiveCols = (minCols = 1, maxCols = 4) => {
    const min = Math.max(1, minCols);
    const max = Math.max(min, maxCols);

    return {
        xs: min,
        sm: min,
        md: clamp(min + 1, min, max),
        lg: clamp(min + 1, min, max),
        xl: max,
        xxl: max,
    };
};

const getResponsiveColProps = (minCols = 1, maxCols = 4) => {
    const cols = getResponsiveCols(minCols, maxCols);
    return {
        xs: { span: getSpanByCols(cols.xs) },
        sm: { span: getSpanByCols(cols.sm) },
        md: { span: getSpanByCols(cols.md) },
        lg: { span: getSpanByCols(cols.lg) },
        xl: { span: getSpanByCols(cols.xl) },
        xxl: { span: getSpanByCols(cols.xxl) },
    };
};

export const GridContainerRow: React.FC<GridContainerRowProps> = ({
    row,
    gutter = [16, 16],
}) => {
    const { cols, minCols = 1, maxCols = cols.length } = row;
    const responsiveFlex = getResponsiveColProps(
        minCols,
        Math.min(maxCols, cols.length),
    );
    return (
        <Row gutter={gutter} wrap>
            {cols.map((col) => (
                <Col key={col.key} {...responsiveFlex}>
                    <Space vertical size="middle" style={{ width: '100%' }}>
                        {col.items.map((item) => (
                            <React.Fragment key={item.key}>
                                {item.children}
                            </React.Fragment>
                        ))}
                    </Space>
                </Col>
            ))}
        </Row>
    );
};

export const GridContainer: React.FC<GridContainerProps> = ({
    rows,
    gutter = [16, 16],
}) => (
    <Space vertical size="middle" style={{ width: '100%' }}>
        {rows.map((row) => (
            <GridContainerRow key={row.key} row={row} gutter={gutter} />
        ))}
    </Space>
);
