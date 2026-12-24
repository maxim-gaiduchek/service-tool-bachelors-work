import {
    EnvironmentOutlined,
    InfoCircleOutlined,
    NumberOutlined,
} from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import { CompanySelect } from 'features/domain/company';
import {
    ContractsSearchParams,
    UnitOwnershipTypeSelect,
} from 'features/domain/contract';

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
                        section: 'contract',
                        icon: <InfoCircleOutlined />,
                        items: [
                            {
                                field: 'contractNumber',
                                name: 'contractNumber',
                                children: (
                                    <Input
                                        prefix={<NumberOutlined />}
                                        placeholder={t(
                                            'fields.contractNumber.placeholder',
                                        )}
                                        type="text"
                                    />
                                ),
                            },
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
                ],
            },
        ],
    };
};
