import { TableProps } from 'antd';

import { ColumnConfig, useTableColumns } from 'components/tables';

import { getDocumentSize, getDocumentType } from 'features/domain/document';
import { UnitDto } from 'features/domain/unit';
import {
    UnitDocumentDeleteButton,
    UnitDocumentDto,
    UnitDocumentLinkButton,
} from 'features/domain/unit/document';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface UseUnitDocumentsTableColumnsHook {
    unit: UnitDto;
    showActions?: boolean;
}

export const useUnitDocumentsTableColumns = ({
    unit,
    showActions = true,
}: UseUnitDocumentsTableColumnsHook): TableProps<UnitDocumentDto>['columns'] => {
    const ns = 'unit:page.detail.document.table';

    const actionsColumn: ColumnConfig<UnitDocumentDto> = {
        key: 'actions',
        roles: UNIT_MANAGEMENT_ROLES,
        title: false,
        width: 80,
        align: 'center',
        fixed: 'end',
        render: (unitDocument) => (
            <UnitDocumentDeleteButton unit={unit} unitDocument={unitDocument} />
        ),
    };

    return useTableColumns<UnitDocumentDto>({
        ns,
        columns: [
            {
                key: 'icon',
                title: false,
                width: 50,
                align: 'center',
                render: (unitDocument) => (
                    <UnitDocumentLinkButton unitDocument={unitDocument} />
                ),
            },
            {
                key: 'name',
                dataIndex: 'name',
                width: 250,
            },
            {
                key: 'description',
                dataIndex: 'description',
                width: 300,
            },
            {
                key: 'type',
                render: (unitDocument) =>
                    unitDocument.type === 'DOCUMENT'
                        ? getDocumentType(unitDocument.document)
                        : null,
            },
            {
                key: 'size',
                render: (unitDocument) =>
                    unitDocument.type === 'DOCUMENT'
                        ? getDocumentSize(unitDocument.document)
                        : null,
            },
            ...(showActions ? [actionsColumn] : []),
        ],
    });
};
