import React, { useCallback, useState } from 'react';

import { useScreenBreakpoints } from 'components/layout';
import { joinClassNames } from 'utils/class-names';

import styles from './GridContainer.module.scss';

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
}

export interface GridContainerRowProps {
    row: GridContainerRowInfo;
}

const MAX_GRID_COLUMNS = 4;
const ESTIMATED_ITEM_HEIGHT = 200;

const COLUMNS_CLASS_NAMES = [
    styles.columns1,
    styles.columns2,
    styles.columns3,
    styles.columns4,
];

const clamp = (value: number, min: number, max: number) =>
    Math.min(Math.max(value, min), max);

const useVisibleColumns = (minCols: number, maxCols: number) => {
    const { screens } = useScreenBreakpoints();
    const min = clamp(minCols, 1, MAX_GRID_COLUMNS);
    const max = clamp(maxCols, min, MAX_GRID_COLUMNS);

    if (screens.xl) {
        return max;
    }
    if (screens.md) {
        return clamp(min + 1, min, max);
    }
    return min;
};

const distributeCols = (
    cols: GridContainerColInfo[],
    count: number,
    heights: Record<string, number>,
) => {
    const visualCols = Array.from({ length: count }, () => ({
        cols: [] as GridContainerColInfo[],
        height: 0,
    }));
    cols.forEach((col) => {
        const target = visualCols.reduce((shortest, visualCol) =>
            visualCol.height < shortest.height ? visualCol : shortest,
        );
        target.cols.push(col);
        target.height +=
            heights[col.key] ?? col.items.length * ESTIMATED_ITEM_HEIGHT;
    });
    return visualCols.map((visualCol) => visualCol.cols);
};

const useColHeights = () => {
    const [heights, setHeights] = useState<Record<string, number>>({});

    const observe = useCallback((element: HTMLDivElement) => {
        const key = element.dataset.colKey;
        if (!key || typeof ResizeObserver === 'undefined') {
            return undefined;
        }
        const observer = new ResizeObserver(([entry]) => {
            const { height } = entry.contentRect;
            setHeights((prev) =>
                Math.abs((prev[key] ?? 0) - height) > 1
                    ? { ...prev, [key]: height }
                    : prev,
            );
        });
        observer.observe(element);
        return () => observer.disconnect();
    }, []);

    return { heights, observe };
};

export const GridContainerRow: React.FC<GridContainerRowProps> = ({ row }) => {
    const { cols, minCols = 1, maxCols = cols.length } = row;
    const count = Math.min(
        useVisibleColumns(minCols, Math.min(maxCols, cols.length)),
        cols.length,
    );
    const { heights, observe } = useColHeights();
    const visualCols = distributeCols(cols, count, heights);

    return (
        <div
            className={joinClassNames(
                styles.row,
                COLUMNS_CLASS_NAMES[count - 1],
            )}
        >
            {visualCols.map((visualCol) => (
                <div
                    key={visualCol.map((col) => col.key).join('-')}
                    className={styles.column}
                >
                    {visualCol.map((col) => (
                        <div
                            key={col.key}
                            ref={observe}
                            data-col-key={col.key}
                            className={styles.column}
                        >
                            {col.items.map((item) => (
                                <React.Fragment key={item.key}>
                                    {item.children}
                                </React.Fragment>
                            ))}
                        </div>
                    ))}
                </div>
            ))}
        </div>
    );
};

export const GridContainer: React.FC<GridContainerProps> = ({ rows }) => (
    <div className={styles.container}>
        {rows.map((row) => (
            <GridContainerRow key={row.key} row={row} />
        ))}
    </div>
);
