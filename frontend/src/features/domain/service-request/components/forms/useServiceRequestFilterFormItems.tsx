import {
    AppstoreOutlined,
    CalendarOutlined,
    ClockCircleOutlined,
    FlagOutlined,
} from '@ant-design/icons';
import { DatePicker, TimePicker } from 'antd';
import dayjs from 'features/dates';
import { CompanySelect } from 'features/domain/company';
import { ForkliftTableSelect } from 'features/domain/forklift';
import { ForkliftComponentTableSelect } from 'features/domain/forklift-component';
import { LocationTableSelect } from 'features/domain/location';
import { RegionSelect } from 'features/domain/region';
import { ServiceRequestsSearchParams } from 'features/domain/service-request';
import {
    ServiceRequestStatusGroupSelect,
    ServiceRequestStatusSelect,
} from 'features/domain/service-request-status';
import { ServiceRequestTypeSelect } from 'features/domain/service-request-type';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

interface UseServiceRequestFilterFormItemsProps {
    ns: string;
}

export const useServiceRequestFilterFormItems = ({
    ns,
}: UseServiceRequestFilterFormItemsProps): FormProps<ServiceRequestsSearchParams>['formItemsProps'] => {
    const { t } = useTranslation();
    const { antdPickerLocale } = useLanguageConfig();
    return {
        ns,
        rows: [
            {
                gutter: 16,
                cols: [
                    {
                        section: 'requestStatusAndType',
                        icon: <FlagOutlined />,
                        span: 8,
                        items: [
                            {
                                name: 'requestTypeIds',
                                field: 'requestTypes',
                                children: (
                                    <ServiceRequestTypeSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.requestTypes.placeholder`,
                                        )}
                                        allowClear
                                    />
                                ),
                            },
                            {
                                name: 'requestStatusIds',
                                field: 'requestStatuses',
                                children: (
                                    <ServiceRequestStatusSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.requestStatuses.placeholder`,
                                        )}
                                        allowClear
                                    />
                                ),
                            },
                            {
                                field: 'requestStatusGroups',
                                children: (
                                    <ServiceRequestStatusGroupSelect
                                        mode="multiple"
                                        placeholder={t(
                                            `${ns}.fields.requestStatusGroups.placeholder`,
                                        )}
                                        allowClear
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        section: 'unit',
                        icon: <AppstoreOutlined />,
                        span: 8,
                        items: [
                            {
                                name: 'forkliftIds',
                                field: 'forklifts',
                                children: (
                                    <ForkliftTableSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.forklifts.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                name: 'forkliftComponentIds',
                                field: 'forkliftComponents',
                                children: (
                                    <ForkliftComponentTableSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.forkliftComponents.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                name: 'locationIds',
                                field: 'locations',
                                children: (
                                    <LocationTableSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.locations.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                name: 'regionIds',
                                field: 'regions',
                                children: (
                                    <RegionSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.regions.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                name: 'companyIds',
                                field: 'companies',
                                children: (
                                    <CompanySelect
                                        mode="multiple"
                                        placeholder={t(
                                            `${ns}.fields.companies.placeholder`,
                                        )}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        section: 'preferredExecutionDateTime',
                        icon: <ClockCircleOutlined />,
                        span: 8,
                        items: [
                            {
                                name: 'preferredExecutionDateRange',
                                field: 'preferredExecutionDate',
                                getValueProps: (value) => ({
                                    value: value
                                        ? [
                                              value[0]
                                                  ? dayjs(
                                                        String(value[0]),
                                                        'YYYY-MM-DD',
                                                    )
                                                  : null,
                                              value[1]
                                                  ? dayjs(
                                                        String(value[1]),
                                                        'YYYY-MM-DD',
                                                    )
                                                  : null,
                                          ]
                                        : undefined,
                                }),
                                normalize: (value) =>
                                    value
                                        ? [
                                              value[0]
                                                  ? value[0].format(
                                                        'YYYY-MM-DD',
                                                    )
                                                  : undefined,
                                              value[1]
                                                  ? value[1].format(
                                                        'YYYY-MM-DD',
                                                    )
                                                  : undefined,
                                          ]
                                        : undefined,
                                children: (
                                    <DatePicker.RangePicker
                                        locale={antdPickerLocale}
                                        prefix={<CalendarOutlined />}
                                        placeholder={[
                                            t(
                                                `${ns}.fields.preferredExecutionDate.min.placeholder`,
                                            ),
                                            t(
                                                `${ns}.fields.preferredExecutionDate.max.placeholder`,
                                            ),
                                        ]}
                                        style={{
                                            width: '100%',
                                        }}
                                        allowEmpty
                                        allowClear
                                    />
                                ),
                            },
                            {
                                name: 'preferredExecutionTimeRange',
                                field: 'preferredExecutionTime',
                                getValueProps: (value) => ({
                                    value: value
                                        ? [
                                              value[0]
                                                  ? dayjs(
                                                        String(value[0]),
                                                        'HH:mm',
                                                    )
                                                  : null,
                                              value[1]
                                                  ? dayjs(
                                                        String(value[1]),
                                                        'HH:mm',
                                                    )
                                                  : null,
                                          ]
                                        : undefined,
                                }),
                                normalize: (value) =>
                                    value
                                        ? [
                                              value[0]
                                                  ? value[0].format('HH:mm')
                                                  : undefined,
                                              value[1]
                                                  ? value[1].format('HH:mm')
                                                  : undefined,
                                          ]
                                        : undefined,
                                children: (
                                    <TimePicker.RangePicker
                                        locale={antdPickerLocale}
                                        prefix={<ClockCircleOutlined />}
                                        format="HH:mm"
                                        showSecond={false}
                                        placeholder={[
                                            t(
                                                `${ns}.fields.preferredExecutionTime.min.placeholder`,
                                            ),
                                            t(
                                                `${ns}.fields.preferredExecutionTime.max.placeholder`,
                                            ),
                                        ]}
                                        style={{
                                            width: '100%',
                                        }}
                                        allowEmpty
                                        allowClear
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
