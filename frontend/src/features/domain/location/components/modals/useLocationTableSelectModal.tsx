import React, { useEffect, useMemo, useState } from 'react';

import { EnvironmentOutlined, SearchOutlined } from '@ant-design/icons';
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
    LocationDto,
    LocationsFilter,
    LocationsFixedSearchParams,
    LocationsSortVariant,
    LocationsTable,
    useLocationFiltering,
    useLocationsQuery,
} from 'features/domain/location';

export const useLocationTableSelectModal = ({
    values = [],
    onSelect,
    multiple = true,
    searchParams,
}: UseEntityTableSelectModalProps<
    LocationDto,
    LocationsFixedSearchParams
>): UseEntityTableSelectModalResult => {
    const [selectedLocations, setSelectedLocations] =
        useState<LocationDto[]>(values);
    const [syncedValues, setSyncedValues] = useState(values);

    if (!areEntitiesEqual(syncedValues, values)) {
        setSyncedValues(values);
        setSelectedLocations(values);
    }

    const filteringConfig = useLocationFiltering({ initParams: {} });
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<LocationsSortVariant>();

    const { data: locationsPage, isLoading: locationsLoading } =
        useLocationsQuery({
            ...filteringConfig?.filterParams,
            ...searchParams,
            page: paginationConfig?.page,
            pageSize: paginationConfig?.pageSize,
            sortBy: sortingConfig?.sortBy,
            sortDirection: sortingConfig?.sortDirection,
        });

    useEffect(() => {
        paginationConfig?.setTotalMatches(locationsPage?.totalMatches);
    }, [locationsPage?.totalMatches, paginationConfig]);

    const { t } = useTranslation('location', { keyPrefix: 'modal.select' });

    const visibleSearchLocations = useMemo(
        () => locationsPage?.locations ?? [],
        [locationsPage?.locations],
    );

    const visibleSearchLocationIds = useMemo(
        () => new Set(visibleSearchLocations.map((location) => location.id)),
        [visibleSearchLocations],
    );

    const visibleSearchLocationsMap = useMemo(
        () =>
            new Map(
                visibleSearchLocations.map(
                    (location) => [location.id, location] as const,
                ),
            ),
        [visibleSearchLocations],
    );

    const handleSelect = (record: LocationDto, selected: boolean) => {
        setSelectedLocations((prev) => {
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
        selectedRows: LocationDto[],
    ) => {
        setSelectedLocations((prev) => {
            if (!multiple) {
                const validSelectedRows = selectedRows.filter(
                    (item): item is LocationDto => Boolean(item),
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

            visibleSearchLocationIds.forEach((id) => {
                if (!selectedKeysSet.has(id)) {
                    prevMap.delete(id);
                }
            });

            visibleSearchLocationIds.forEach((id) => {
                if (selectedKeysSet.has(id)) {
                    const location = visibleSearchLocationsMap.get(id);
                    if (location) {
                        prevMap.set(id, location);
                    }
                }
            });

            return Array.from(prevMap.values());
        });
    };

    const rowSelection: TableProps<LocationDto>['rowSelection'] = {
        type: multiple ? 'checkbox' : 'radio',
        selectedRowKeys: selectedLocations.map((location) => location.id),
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
                icon={<EnvironmentOutlined />}
            />
            <LocationsTable
                data={selectedLocations}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
            />
            <SectionHeader
                title={t('searchTableTitle')}
                icon={<SearchOutlined />}
            />
            <LocationsFilter filteringConfig={filteringConfig} />
            <LocationsTable
                data={locationsPage?.locations}
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
                loading={locationsLoading}
            />
        </StretchedFlex>
    );

    return useModal({
        title: t('title'),
        style: {
            minWidth: '80vw',
        },
        destroyOnHidden: true,
        onOk: async () => onSelect(selectedLocations),
        onCancel: () => {
            setSelectedLocations(values);
        },
        children,
    });
};
