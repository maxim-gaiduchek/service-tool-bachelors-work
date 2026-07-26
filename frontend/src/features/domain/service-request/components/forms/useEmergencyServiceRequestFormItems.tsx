import { FireOutlined } from '@ant-design/icons';
import { Input, theme } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

export const useEmergencyServiceRequestFormItems = <
    T,
>(): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();
    const { token } = theme.useToken();
    const ns = 'serviceRequest.modal.emergency.form';
    return {
        ns,
        rows: [
            {
                gutter: 16,
                withDividers: false,
                cols: [
                    {
                        // section: 'form',
                        icon: (
                            <FireOutlined style={{ color: token.colorError }} />
                        ),
                        span: 24,
                        items: [
                            {
                                field: 'issueDescription',
                                rules: [
                                    {
                                        max: 1023,
                                        message: t(
                                            `${ns}.form.fields.issueDescription.validation.max`,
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
                                            `${ns}.form.fields.issueDescription.placeholder`,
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
