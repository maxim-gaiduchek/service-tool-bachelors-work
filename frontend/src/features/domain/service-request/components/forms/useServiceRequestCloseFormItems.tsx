import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import {
    CLOSED_SERVICE_REQUEST_STATUS_GROUPS,
    ServiceRequestStatusSelect,
} from 'features/domain/service-request-status';

export const useServiceRequestCloseFormItems = <
    T,
>(): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();
    const ns = 'serviceRequest:modal.close';
    return {
        ns,
        rows: [
            {
                gutter: 16,
                cols: [
                    {
                        span: 24,
                        items: [
                            {
                                field: 'requestStatus',
                                name: ['requestStatus', 'id'],
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.requestStatus.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <ServiceRequestStatusSelect
                                        placeholder={t(
                                            `${ns}.fields.requestStatus.placeholder`,
                                        )}
                                        groups={
                                            CLOSED_SERVICE_REQUEST_STATUS_GROUPS
                                        }
                                    />
                                ),
                            },
                            {
                                field: 'resultComment',
                                rules: [
                                    {
                                        max: 1023,
                                        message: t(
                                            `${ns}.fields.resultComment.validation.max`,
                                            {
                                                max: 1023,
                                            },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input.TextArea
                                        rows={4}
                                        placeholder={t(
                                            `${ns}.fields.resultComment.placeholder`,
                                        )}
                                        showCount
                                        maxLength={1023}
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
