import React, { useEffect, useMemo, useState } from 'react';

import { SearchOutlined, TruckOutlined } from '@ant-design/icons';
import { Table, TableProps } from 'antd';
import {
    ForkliftDto,
    ForkliftsFilter,
    ForkliftsSortVariant,
    ForkliftsTable,
    useForkliftFiltering,
    useForkliftsQuery,
} from 'features/domain/forklift';
import { usePagination, useSorting } from 'features/search';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';
import {
    areEntitiesEqual,
    UseEntityTableSelectModalProps,
    UseEntityTableSelectModalResult,
} from 'components/inputs';
import { useModal } from 'components/modal';
import { TitleWithIcon } from 'components/text';

export const useForkliftTableSelectModal = ({
    values = [],
    onSelect,
    multiple = true,
}: UseEntityTableSelectModalProps<ForkliftDto>): UseEntityTableSelectModalResult => {
    const [selectedForklifts, setSelectedForklifts] =
        useState<ForkliftDto[]>(values);

    const filteringConfig = useForkliftFiltering();
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<ForkliftsSortVariant>();

    const { data: forkliftsPage, isLoading: forkliftsLoading } =
        useForkliftsQuery({
            ...filteringConfig?.filterParams,
            page: paginationConfig?.page,
            pageSize: paginationConfig?.pageSize,
            sortBy: sortingConfig?.sortBy,
            sortDirection: sortingConfig?.sortDirection,
        });

    useEffect(() => {
        setSelectedForklifts((prev) =>
            areEntitiesEqual(prev, values) ? prev : values,
        );
    }, [values]);

    useEffect(() => {
        paginationConfig?.setTotalMatches(forkliftsPage?.totalMatches);
    }, [forkliftsPage?.totalMatches, paginationConfig]);

    const { t } = useTranslation();
    const ns = 'forklift.modal.select';

    const visibleSearchForklifts = useMemo(
        () => forkliftsPage?.forklifts ?? [],
        [forkliftsPage?.forklifts],
    );

    const visibleSearchForkliftIds = useMemo(
        () => new Set(visibleSearchForklifts.map((forklift) => forklift.id)),
        [visibleSearchForklifts],
    );

    const visibleSearchForkliftsMap = useMemo(
        () =>
            new Map(
                visibleSearchForklifts.map(
                    (forklift) => [forklift.id, forklift] as const,
                ),
            ),
        [visibleSearchForklifts],
    );

    const handleSelect = (record: ForkliftDto, selected: boolean) => {
        setSelectedForklifts((prev) => {
            if (!multiple) {
                return selected ? [record] : [];
            }

            if (selected) {
                const exists = prev.some((item) => item.id === record.id);
                return exists ? prev : [...prev, record];
            }

            return prev.filter((item) => item.id !== record.id);
        });
    };

    const handleChange = (
        selectedRowKeys: React.Key[],
        selectedRows: ForkliftDto[],
    ) => {
        setSelectedForklifts((prev) => {
            if (!multiple) {
                const validSelectedRows = selectedRows.filter(
                    (item): item is ForkliftDto => Boolean(item),
                );

                return validSelectedRows.length > 0
                    ? [validSelectedRows[validSelectedRows.length - 1]]
                    : [];
            }

            const selectedKeysSet = new Set(
                selectedRowKeys.map(Number).filter((key) => !Number.isNaN(key)),
            );

            const prevMap = new Map(
                prev.map((item) => [item.id, item] as const),
            );

            visibleSearchForkliftIds.forEach((id) => {
                if (!selectedKeysSet.has(id)) {
                    prevMap.delete(id);
                }
            });

            visibleSearchForkliftIds.forEach((id) => {
                if (selectedKeysSet.has(id)) {
                    const forklift = visibleSearchForkliftsMap.get(id);
                    if (forklift) {
                        prevMap.set(id, forklift);
                    }
                }
            });

            return Array.from(prevMap.values());
        });
    };

    const rowSelection: TableProps<ForkliftDto>['rowSelection'] = {
        type: multiple ? 'checkbox' : 'radio',
        selectedRowKeys: selectedForklifts.map((forklift) => forklift.id),
        onSelect: handleSelect,
        onChange: handleChange,
        selections: multiple
            ? [
                  Table.SELECTION_ALL,
                  Table.SELECTION_INVERT,
                  Table.SELECTION_NONE,
              ]
            : undefined,
        preserveSelectedRowKeys: true,
    };

    const children = (
        <StretchedFlex byWidth vertical gap="large">
            <TitleWithIcon icon={<TruckOutlined />} level={4}>
                {t(`${ns}.selectedTableTitle`)}
            </TitleWithIcon>
            <ForkliftsTable
                data={selectedForklifts}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
            />
            <TitleWithIcon icon={<SearchOutlined />} level={4}>
                {t(`${ns}.searchTableTitle`)}
            </TitleWithIcon>
            <ForkliftsFilter filteringConfig={filteringConfig} />
            <ForkliftsTable
                data={forkliftsPage?.forklifts}
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
                loading={forkliftsLoading}
            />
        </StretchedFlex>
    );

    return useModal({
        title: t(`${ns}.title`),
        style: {
            minWidth: '80vw',
        },
        destroyOnHidden: true,
        onOk: async () => onSelect(selectedForklifts),
        onCancel: () => {
            setSelectedForklifts(values);
        },
        children,
    });
};
