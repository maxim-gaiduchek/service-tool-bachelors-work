import React, { useEffect, useMemo, useState } from 'react';

import { SearchOutlined, TruckOutlined } from '@ant-design/icons';
import { Table, TableProps } from 'antd';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';
import {
    areEntitiesEqual,
    UseEntityTableSelectModalProps,
    UseEntityTableSelectModalResult,
} from 'components/inputs';
import { useModal } from 'components/modal';
import { SectionHeader } from 'components/text';

import { usePagination, useSorting } from 'features/search';

import {
    TruckDto,
    TrucksFilter,
    TrucksSortVariant,
    TrucksTable,
    useTruckFiltering,
    useTrucksQuery,
} from 'features/domain/truck';

export const useTruckTableSelectModal = ({
    values = [],
    onSelect,
    multiple = true,
}: UseEntityTableSelectModalProps<TruckDto>): UseEntityTableSelectModalResult => {
    const [selectedTrucks, setSelectedTrucks] = useState<TruckDto[]>(values);
    const [syncedValues, setSyncedValues] = useState(values);

    if (!areEntitiesEqual(syncedValues, values)) {
        setSyncedValues(values);
        setSelectedTrucks(values);
    }

    const filteringConfig = useTruckFiltering({ initParams: {} });
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<TrucksSortVariant>();

    const { data: trucksPage, isLoading: trucksLoading } = useTrucksQuery({
        ...filteringConfig?.filterParams,
        page: paginationConfig?.page,
        pageSize: paginationConfig?.pageSize,
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        paginationConfig?.setTotalMatches(trucksPage?.totalMatches);
    }, [trucksPage?.totalMatches, paginationConfig]);

    const { t } = useTranslation('truck', { keyPrefix: 'modal.select' });

    const visibleSearchTrucks = useMemo(
        () => trucksPage?.trucks ?? [],
        [trucksPage?.trucks],
    );

    const visibleSearchTruckIds = useMemo(
        () => new Set(visibleSearchTrucks.map((truck) => truck.id)),
        [visibleSearchTrucks],
    );

    const visibleSearchTrucksMap = useMemo(
        () =>
            new Map(
                visibleSearchTrucks.map((truck) => [truck.id, truck] as const),
            ),
        [visibleSearchTrucks],
    );

    const handleSelect = (record: TruckDto, selected: boolean) => {
        setSelectedTrucks((prev) => {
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
        selectedRows: TruckDto[],
    ) => {
        setSelectedTrucks((prev) => {
            if (!multiple) {
                const validSelectedRows = selectedRows.filter(
                    (item): item is TruckDto => Boolean(item),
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

            visibleSearchTruckIds.forEach((id) => {
                if (!selectedKeysSet.has(id)) {
                    prevMap.delete(id);
                }
            });

            visibleSearchTruckIds.forEach((id) => {
                if (selectedKeysSet.has(id)) {
                    const truck = visibleSearchTrucksMap.get(id);
                    if (truck) {
                        prevMap.set(id, truck);
                    }
                }
            });

            return Array.from(prevMap.values());
        });
    };

    const rowSelection: TableProps<TruckDto>['rowSelection'] = {
        type: multiple ? 'checkbox' : 'radio',
        selectedRowKeys: selectedTrucks.map((truck) => truck.id),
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
            <SectionHeader
                title={t('selectedTableTitle')}
                icon={<TruckOutlined />}
            />
            <TrucksTable
                data={selectedTrucks}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
            />
            <SectionHeader
                title={t('searchTableTitle')}
                icon={<SearchOutlined />}
            />
            <TrucksFilter filteringConfig={filteringConfig} />
            <TrucksTable
                data={trucksPage?.trucks}
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
                loading={trucksLoading}
            />
        </StretchedFlex>
    );

    return useModal({
        title: t('title'),
        style: {
            minWidth: '80vw',
        },
        destroyOnHidden: true,
        onOk: async () => onSelect(selectedTrucks),
        onCancel: () => {
            setSelectedTrucks(values);
        },
        children,
    });
};
