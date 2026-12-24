import React, { useEffect, useMemo, useState } from 'react';

import { SearchOutlined, ToolOutlined } from '@ant-design/icons';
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
    AttachmentDto,
    AttachmentsFilter,
    AttachmentsSortVariant,
    AttachmentsTable,
    useAttachmentFiltering,
    useAttachmentsQuery,
} from 'features/domain/attachment';

export const useAttachmentTableSelectModal = ({
    values = [],
    onSelect,
    multiple = true,
}: UseEntityTableSelectModalProps<AttachmentDto>): UseEntityTableSelectModalResult => {
    const [selectedAttachments, setSelectedAttachments] =
        useState<AttachmentDto[]>(values);
    const [syncedValues, setSyncedValues] = useState(values);

    if (!areEntitiesEqual(syncedValues, values)) {
        setSyncedValues(values);
        setSelectedAttachments(values);
    }

    const filteringConfig = useAttachmentFiltering({ initParams: {} });
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<AttachmentsSortVariant>();

    const { data: attachmentsPage, isLoading: attachmentsLoading } =
        useAttachmentsQuery({
            ...filteringConfig?.filterParams,
            page: paginationConfig?.page,
            pageSize: paginationConfig?.pageSize,
            sortBy: sortingConfig?.sortBy,
            sortDirection: sortingConfig?.sortDirection,
        });

    useEffect(() => {
        paginationConfig?.setTotalMatches(attachmentsPage?.totalMatches);
    }, [attachmentsPage?.totalMatches, paginationConfig]);

    const { t } = useTranslation('attachment', { keyPrefix: 'modal.select' });

    const visibleSearchAttachments = useMemo(
        () => attachmentsPage?.attachments ?? [],
        [attachmentsPage?.attachments],
    );

    const visibleSearchAttachmentIds = useMemo(
        () =>
            new Set(
                visibleSearchAttachments.map((attachment) => attachment.id),
            ),
        [visibleSearchAttachments],
    );

    const visibleSearchAttachmentsMap = useMemo(
        () =>
            new Map(
                visibleSearchAttachments.map(
                    (attachment) => [attachment.id, attachment] as const,
                ),
            ),
        [visibleSearchAttachments],
    );

    const handleSelect = (record: AttachmentDto, selected: boolean) => {
        setSelectedAttachments((prev) => {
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
        selectedRows: AttachmentDto[],
    ) => {
        setSelectedAttachments((prev) => {
            if (!multiple) {
                const validSelectedRows = selectedRows.filter(
                    (item): item is AttachmentDto => Boolean(item),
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

            visibleSearchAttachmentIds.forEach((id) => {
                if (!selectedKeysSet.has(id)) {
                    prevMap.delete(id);
                }
            });

            visibleSearchAttachmentIds.forEach((id) => {
                if (selectedKeysSet.has(id)) {
                    const attachment = visibleSearchAttachmentsMap.get(id);
                    if (attachment) {
                        prevMap.set(id, attachment);
                    }
                }
            });

            return Array.from(prevMap.values());
        });
    };

    const rowSelection: TableProps<AttachmentDto>['rowSelection'] = {
        type: multiple ? 'checkbox' : 'radio',
        selectedRowKeys: selectedAttachments.map((attachment) => attachment.id),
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
                icon={<ToolOutlined />}
            />
            <AttachmentsTable
                data={selectedAttachments}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
            />
            <SectionHeader
                title={t('searchTableTitle')}
                icon={<SearchOutlined />}
            />
            <AttachmentsFilter filteringConfig={filteringConfig} />
            <AttachmentsTable
                data={attachmentsPage?.attachments}
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
                loading={attachmentsLoading}
            />
        </StretchedFlex>
    );

    return useModal({
        title: t('title'),
        style: {
            minWidth: '80vw',
        },
        destroyOnHidden: true,
        onOk: async () => onSelect(selectedAttachments),
        onCancel: () => {
            setSelectedAttachments(values);
        },
        children,
    });
};
