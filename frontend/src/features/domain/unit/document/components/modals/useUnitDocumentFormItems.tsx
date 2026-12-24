import {
    EditOutlined,
    FileOutlined,
    InfoCircleOutlined,
} from '@ant-design/icons';
import { Divider, FormInstance, Input, UploadFile } from 'antd';
import { useTranslation } from 'react-i18next';

import { Form, FormProps, NamePath } from 'components/forms';
import { CustomFileUploadDragger, LinkInput } from 'components/inputs';

interface UseUnitDocumentFormItemsProps<T> {
    form: FormInstance<T>;
    ns: string;
}

export const useUnitDocumentFormItems = <T,>({
    form,
    ns,
}: UseUnitDocumentFormItemsProps<T>): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();

    const linkWatch = Form.useWatch<unknown>('link', form);
    const filesWatch = Form.useWatch<UploadFile[] | undefined>('files', form);

    const requireLinkOrFile = async () => {
        const { link, files } = form.getFieldsValue([
            'link',
            'files',
        ] as NamePath<T>[]);
        if (!link && !files?.length) {
            throw new Error(t(`${ns}.validation.linkOrFileRequired`));
        }
    };

    return {
        ns,
        rows: [
            {
                gutter: 16,
                cols: [
                    {
                        span: 12,
                        section: 'general',
                        icon: <InfoCircleOutlined />,
                        items: [
                            {
                                field: 'name',
                                label: t(`${ns}.fields.name.label`),
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.name.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.name.validation.max`,
                                            {
                                                max: 255,
                                            },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<EditOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.name.placeholder`,
                                        )}
                                        showCount
                                        maxLength={255}
                                    />
                                ),
                            },
                            {
                                field: 'description',
                                label: t(`${ns}.fields.description.label`),
                                rules: [
                                    {
                                        max: 1023,
                                        message: t(
                                            `${ns}.fields.description.validation.max`,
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
                                            `${ns}.fields.description.placeholder`,
                                        )}
                                        showCount
                                        maxLength={1023}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 12,
                        section: 'document',
                        icon: <FileOutlined />,
                        items: [
                            {
                                field: 'link',
                                label: t(`${ns}.fields.link.label`),
                                dependencies: ['files'],
                                rules: [
                                    {
                                        max: 1023,
                                        message: t(
                                            `${ns}.fields.link.validation.max`,
                                            {
                                                max: 1023,
                                            },
                                        ),
                                    },
                                    {
                                        validator: requireLinkOrFile,
                                    },
                                ],
                                children: (
                                    <LinkInput
                                        placeholder={t(
                                            `${ns}.fields.link.placeholder`,
                                        )}
                                        showCount
                                        maxLength={1023}
                                        disabled={!!filesWatch?.length}
                                    />
                                ),
                            },
                            {
                                type: 'regularItem',
                                key: 'or-divider',
                                children: <Divider>{t(`${ns}.or`)}</Divider>,
                            },
                            {
                                field: 'files',
                                label: false,
                                dependencies: ['link'],
                                valuePropName: 'fileList',
                                getValueFromEvent: (e) => e?.fileList,
                                rules: [
                                    {
                                        validator: requireLinkOrFile,
                                    },
                                ],
                                children: (
                                    <CustomFileUploadDragger
                                        disabled={!!linkWatch}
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
