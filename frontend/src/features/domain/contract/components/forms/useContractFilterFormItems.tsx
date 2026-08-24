import { EnvironmentOutlined, InfoCircleOutlined } from '@ant-design/icons';
import { CompanySelect } from 'features/domain/company';
import {
    ContractsSearchParams,
    UnitOwnershipTypeSelect,
} from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

interface UseContractFilterFormItemsProps {
    ns: string;
}

export const useContractFilterFormItems = ({
    ns,
}: UseContractFilterFormItemsProps): FormProps<ContractsSearchParams>['formItemsProps'] => {
    const { t } = useTranslation(undefined, { keyPrefix: ns });

    return {
        ns,
        rows: [
            {
                gutter: 16,
                withDividers: false,
                cols: [
                    {
                        span: 12,
                        section: 'contact',
                        icon: <EnvironmentOutlined />,
                        items: [
                            {
                                field: 'company',
                                name: 'companyIds',
                                children: (
                                    <CompanySelect
                                        mode="multiple"
                                        placeholder={t(
                                            'fields.company.placeholder',
                                        )}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 12,
                        section: 'contract',
                        icon: <InfoCircleOutlined />,
                        items: [
                            {
                                field: 'ownershipType',
                                name: 'ownershipTypes',
                                children: (
                                    <UnitOwnershipTypeSelect
                                        mode="multiple"
                                        placeholder={t(
                                            'fields.ownershipType.placeholder',
                                        )}
                                    />
                                ),
                            },
                        ],
                    },
                ],
            },
        ],
    };
};
